package com.example.data.remote

import android.content.Context
import android.location.Geocoder
import com.example.domain.CityLocation
import com.example.i18n.AppLanguage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.net.URLEncoder
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.TimeUnit
import kotlin.math.roundToInt

class CitySearchService {
    private val client = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(12, TimeUnit.SECONDS)
        .build()

    /**
     * Searches cities worldwide using:
     * 1. Open-Meteo Geocoding API (returns accurate IANA timezone IDs, Arabic/English/French names, coordinates)
     * 2. OpenStreetMap Nominatim fallback
     * 3. Android platform Geocoder fallback
     */
    suspend fun searchCities(
        context: Context,
        query: String,
        language: AppLanguage
    ): Result<List<CityLocation>> = withContext(Dispatchers.IO) {
        val clean = query.trim()
        if (clean.length < 2) return@withContext Result.success(emptyList())

        val langCode = when (language) {
            AppLanguage.AR -> "ar"
            AppLanguage.EN -> "en"
            AppLanguage.FR -> "fr"
        }

        // 1. Primary: Open-Meteo Geocoding API (fast, free, includes exact IANA timezone!)
        val openMeteoResult = searchOpenMeteo(clean, langCode)
        if (openMeteoResult.isSuccess) {
            val cities = openMeteoResult.getOrNull().orEmpty()
            if (cities.isNotEmpty()) {
                return@withContext Result.success(cities)
            }
        }

        // 2. Fallback: OpenStreetMap Nominatim
        val nominatimResult = searchNominatim(clean, langCode)
        if (nominatimResult.isSuccess) {
            val cities = nominatimResult.getOrNull().orEmpty()
            if (cities.isNotEmpty()) {
                return@withContext Result.success(cities)
            }
        }

        // 3. Fallback: Android Geocoder
        val platformCities = searchAndroidGeocoder(context, clean, language)
        if (platformCities.isNotEmpty()) {
            return@withContext Result.success(platformCities)
        }

        if (openMeteoResult.isFailure && nominatimResult.isFailure) {
            Result.failure(
                openMeteoResult.exceptionOrNull()
                    ?: nominatimResult.exceptionOrNull()
                    ?: IllegalStateException("City search failed")
            )
        } else {
            Result.success(emptyList())
        }
    }

    private fun searchOpenMeteo(query: String, langCode: String): Result<List<CityLocation>> {
        return try {
            val encoded = URLEncoder.encode(query, "UTF-8")
            val url = "https://geocoding-api.open-meteo.com/v1/search?name=$encoded&count=15&language=$langCode&format=json"
            val req = Request.Builder()
                .url(url)
                .header("User-Agent", "MihrabIslamicApp/2.0")
                .get()
                .build()

            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) {
                    return Result.failure(IllegalStateException("Open-Meteo HTTP ${resp.code}"))
                }
                val body = resp.body?.string().orEmpty()
                val results = JSONObject(body).optJSONArray("results") ?: return Result.success(emptyList())
                val seen = HashSet<String>()
                val list = mutableListOf<CityLocation>()
                for (i in 0 until results.length()) {
                    val obj = results.getJSONObject(i)
                    val name = obj.optString("name").trim()
                    if (name.isBlank()) continue
                    val lat = obj.optDouble("latitude", Double.NaN)
                    val lon = obj.optDouble("longitude", Double.NaN)
                    if (lat.isNaN() || lon.isNaN()) continue
                    val admin1 = obj.optString("admin1").trim()
                    val country = obj.optString("country").trim()
                    val countryDisplay = listOf(admin1, country)
                        .filter { it.isNotBlank() && !it.equals(name, ignoreCase = true) }
                        .distinct()
                        .joinToString("، ")
                        .ifBlank { country.ifBlank { obj.optString("country_code") } }
                    val tz = obj.optString("timezone").trim().ifBlank { estimateTimeZoneId(lon) }

                    val dedupeKey = "${name.lowercase(Locale.ROOT)}_${country.lowercase(Locale.ROOT)}_${(lat * 10).roundToInt()}_${(lon * 10).roundToInt()}"
                    if (!seen.add(dedupeKey)) continue

                    list.add(
                        CityLocation(
                            nameAr = name,
                            nameEn = name,
                            countryAr = countryDisplay,
                            countryEn = countryDisplay,
                            latitude = lat,
                            longitude = lon,
                            timeZoneId = tz
                        )
                    )
                }
                Result.success(list)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun searchNominatim(query: String, langCode: String): Result<List<CityLocation>> {
        return try {
            val encoded = URLEncoder.encode(query, "UTF-8")
            val url = "https://nominatim.openstreetmap.org/search?q=$encoded&format=json&limit=10&addressdetails=1"
            val req = Request.Builder()
                .url(url)
                .header("User-Agent", "MihrabIslamicApp/2.0")
                .header("Accept-Language", "$langCode,en")
                .get()
                .build()

            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) {
                    return Result.failure(IllegalStateException("Nominatim HTTP ${resp.code}"))
                }
                val body = resp.body?.string().orEmpty()
                val arr = JSONArray(body)
                val list = mutableListOf<CityLocation>()
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    val lat = obj.optString("lat").toDoubleOrNull() ?: continue
                    val lon = obj.optString("lon").toDoubleOrNull() ?: continue
                    val addr = obj.optJSONObject("address")
                    val cityName = listOf(
                        addr?.optString("city"),
                        addr?.optString("town"),
                        addr?.optString("village"),
                        addr?.optString("municipality"),
                        addr?.optString("state"),
                        obj.optString("name")
                    ).firstOrNull { !it.isNullOrBlank() }?.trim() ?: continue
                    val state = addr?.optString("state").orEmpty().trim()
                    val country = addr?.optString("country").orEmpty().trim()
                    val regionLabel = listOf(state, country)
                        .filter { it.isNotBlank() && !it.equals(cityName, ignoreCase = true) }
                        .distinct()
                        .joinToString("، ")
                        .ifBlank { country }

                    list.add(
                        CityLocation(
                            nameAr = cityName,
                            nameEn = cityName,
                            countryAr = regionLabel,
                            countryEn = regionLabel,
                            latitude = lat,
                            longitude = lon,
                            timeZoneId = estimateTimeZoneId(lon)
                        )
                    )
                }
                Result.success(list)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun searchAndroidGeocoder(
        context: Context,
        query: String,
        language: AppLanguage
    ): List<CityLocation> {
        return try {
            val locale = when (language) {
                AppLanguage.AR -> Locale("ar")
                AppLanguage.EN -> Locale.ENGLISH
                AppLanguage.FR -> Locale.FRENCH
            }
            @Suppress("DEPRECATION")
            val results = Geocoder(context, locale).getFromLocationName(query, 8).orEmpty()
            results.mapNotNull { addr ->
                val name = listOfNotNull(addr.locality, addr.subAdminArea, addr.adminArea, addr.featureName)
                    .firstOrNull { it.isNotBlank() } ?: return@mapNotNull null
                val region = listOfNotNull(addr.adminArea, addr.countryName)
                    .filter { it.isNotBlank() && !it.equals(name, ignoreCase = true) }
                    .distinct()
                    .joinToString("، ")
                CityLocation(
                    nameAr = name,
                    nameEn = name,
                    countryAr = region,
                    countryEn = region,
                    latitude = addr.latitude,
                    longitude = addr.longitude,
                    timeZoneId = estimateTimeZoneId(addr.longitude)
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun estimateTimeZoneId(longitude: Double): String {
        val offsetHours = (longitude / 15.0).roundToInt().coerceIn(-12, 14)
        val deviceOffsetHours = TimeZone.getDefault().rawOffset / 3_600_000
        if (offsetHours == deviceOffsetHours) {
            return TimeZone.getDefault().id
        }
        return if (offsetHours >= 0) "GMT+$offsetHours" else "GMT$offsetHours"
    }
}
