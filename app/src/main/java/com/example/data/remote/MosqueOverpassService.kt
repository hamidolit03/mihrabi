package com.example.data.remote

import com.example.domain.PrayerTimeCalculator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

data class MosquePlace(
    val id: String,
    val name: String,
    val address: String,
    val city: String,
    val latitude: Double,
    val longitude: Double,
    val distanceKm: Double
)

class MosqueOverpassService {
    private val client = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    private val mirrors = listOf(
        "https://overpass-api.de/api/interpreter",
        "https://overpass.kumi.systems/api/interpreter"
    )

    suspend fun fetchNearbyMosques(
        latitude: Double,
        longitude: Double,
        cityFallback: String,
        radiusMeters: Int = 5000,
        unnamedLabel: String = "مسجد قريب"
    ): Result<List<MosquePlace>> = withContext(Dispatchers.IO) {
        val query = """
            [out:json][timeout:12];
            (
              node["amenity"="place_of_worship"]["religion"="muslim"](around:$radiusMeters,$latitude,$longitude);
              way["amenity"="place_of_worship"]["religion"="muslim"](around:$radiusMeters,$latitude,$longitude);
              relation["amenity"="place_of_worship"]["religion"="muslim"](around:$radiusMeters,$latitude,$longitude);
              node["building"="mosque"](around:$radiusMeters,$latitude,$longitude);
              way["building"="mosque"](around:$radiusMeters,$latitude,$longitude);
            );
            out center 40;
        """.trimIndent()
        val encoded = URLEncoder.encode(query, "UTF-8")

        var lastError: Exception? = null
        for (baseUrl in mirrors) {
            try {
                val request = Request.Builder()
                    .url("$baseUrl?data=$encoded")
                    .header("User-Agent", "MihrabIslamicApp/2.0")
                    .get()
                    .build()

                client.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) {
                        lastError = IllegalStateException("Overpass HTTP ${response.code}")
                        return@use
                    }
                    val body = response.body?.string().orEmpty()
                    val elements = JSONObject(body).optJSONArray("elements")
                        ?: return@withContext Result.success(emptyList())

                    val seenIds = HashSet<String>()
                    val list = mutableListOf<MosquePlace>()
                    for (i in 0 until elements.length()) {
                        val el = elements.getJSONObject(i)
                        val elType = el.optString("type", "node")
                        val osmId = "osm_${elType}_${el.optLong("id", i.toLong())}"
                        if (!seenIds.add(osmId)) continue

                        val tags = el.optJSONObject("tags")
                        val name = tags?.optString("name:ar").orEmpty().ifBlank {
                            tags?.optString("name").orEmpty().ifBlank {
                                tags?.optString("name:en").orEmpty().ifBlank {
                                    tags?.optString("name:fr").orEmpty()
                                }
                            }
                        }.ifBlank { unnamedLabel }

                        val center = el.optJSONObject("center")
                        val lat = center?.optDouble("lat") ?: el.optDouble("lat", Double.NaN)
                        val lon = center?.optDouble("lon") ?: el.optDouble("lon", Double.NaN)
                        if (lat.isNaN() || lon.isNaN()) continue

                        val street = tags?.optString("addr:street").orEmpty()
                        val suburb = tags?.optString("addr:suburb").orEmpty()
                        val city = tags?.optString("addr:city").orEmpty().ifBlank { cityFallback }
                        val address = listOf(street, suburb, city)
                            .filter { it.isNotBlank() }
                            .distinct()
                            .joinToString("، ")
                            .ifBlank { cityFallback }

                        val dist = PrayerTimeCalculator.haversineKm(latitude, longitude, lat, lon)
                        list.add(
                            MosquePlace(
                                id = osmId,
                                name = name,
                                address = address,
                                city = city,
                                latitude = lat,
                                longitude = lon,
                                distanceKm = dist
                            )
                        )
                    }
                    return@withContext Result.success(list.sortedBy { it.distanceKm }.take(30))
                }
            } catch (e: Exception) {
                lastError = e
            }
        }
        Result.failure(lastError ?: IllegalStateException("Overpass query failed"))
    }
}
