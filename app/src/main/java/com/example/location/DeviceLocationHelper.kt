package com.example.location

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import android.os.Build
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Locale
import kotlin.coroutines.resume

data class RealGpsFix(
    val latitude: Double,
    val longitude: Double,
    val cityAr: String,
    val cityEn: String,
    val accuracyMeters: Float? = null,
    val timestampMillis: Long = System.currentTimeMillis()
)

sealed interface RealLocationResult {
    data class Success(val fix: RealGpsFix) : RealLocationResult
    data object PermissionMissing : RealLocationResult
    data object LocationDisabled : RealLocationResult
    data class Unavailable(val reason: String) : RealLocationResult
}

object DeviceLocationHelper {

    fun hasLocationPermission(context: Context): Boolean {
        val fine = ContextCompat.checkSelfPermission(
            context, Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val coarse = ContextCompat.checkSelfPermission(
            context, Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        return fine || coarse
    }

    fun isLocationEnabled(context: Context): Boolean {
        val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return false
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            lm.isLocationEnabled
        } else {
            @Suppress("DEPRECATION")
            lm.isProviderEnabled(LocationManager.GPS_PROVIDER) ||
                lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER)
        }
    }

    @SuppressLint("MissingPermission")
    suspend fun fetchRealCurrentLocation(context: Context): RealLocationResult {
        if (!hasLocationPermission(context)) {
            return RealLocationResult.PermissionMissing
        }
        if (!isLocationEnabled(context)) {
            return RealLocationResult.LocationDisabled
        }

        val fused = LocationServices.getFusedLocationProviderClient(context)

        // 1. Try fresh high-accuracy GPS fix first
        var location: Location? = withTimeoutOrNull(10_000L) {
            requestCurrentLocation(fused, Priority.PRIORITY_HIGH_ACCURACY)
        }

        // 2. Fallback to balanced power current fix
        if (location == null) {
            location = withTimeoutOrNull(6_000L) {
                requestCurrentLocation(fused, Priority.PRIORITY_BALANCED_POWER_ACCURACY)
            }
        }

        // 3. Fallback to Fused lastLocation
        if (location == null) {
            location = withTimeoutOrNull(3_000L) {
                suspendCancellableCoroutine { cont ->
                    fused.lastLocation
                        .addOnSuccessListener { loc -> if (cont.isActive) cont.resume(loc) }
                        .addOnFailureListener { if (cont.isActive) cont.resume(null) }
                }
            }
        }

        // 4. Fallback to Android LocationManager (GPS / Network / Passive)
        if (location == null) {
            location = getBestPlatformLastKnown(context)
        }

        if (location == null) {
            return RealLocationResult.Unavailable("NO_FIX")
        }

        val (cityAr, cityEn) = reverseGeocodeCity(context, location.latitude, location.longitude)
        return RealLocationResult.Success(
            RealGpsFix(
                latitude = location.latitude,
                longitude = location.longitude,
                cityAr = cityAr,
                cityEn = cityEn,
                accuracyMeters = if (location.hasAccuracy()) location.accuracy else null,
                timestampMillis = System.currentTimeMillis()
            )
        )
    }

    @SuppressLint("MissingPermission")
    private suspend fun requestCurrentLocation(
        fused: com.google.android.gms.location.FusedLocationProviderClient,
        priority: Int
    ): Location? = suspendCancellableCoroutine { cont ->
        val cts = CancellationTokenSource()
        cont.invokeOnCancellation { cts.cancel() }
        try {
            fused.getCurrentLocation(priority, cts.token)
                .addOnSuccessListener { loc ->
                    if (cont.isActive) cont.resume(loc)
                }
                .addOnFailureListener {
                    if (cont.isActive) cont.resume(null)
                }
        } catch (_: Exception) {
            if (cont.isActive) cont.resume(null)
        }
    }

    @SuppressLint("MissingPermission")
    private fun getBestPlatformLastKnown(context: Context): Location? {
        val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return null
        val providers = listOf(
            LocationManager.GPS_PROVIDER,
            LocationManager.NETWORK_PROVIDER,
            LocationManager.PASSIVE_PROVIDER
        )
        var best: Location? = null
        for (p in providers) {
            val loc = try {
                lm.getLastKnownLocation(p)
            } catch (_: Exception) {
                null
            }
            if (loc != null && (best == null || loc.time > best.time)) {
                best = loc
            }
        }
        return best
    }

    private suspend fun reverseGeocodeCity(
        context: Context,
        lat: Double,
        lon: Double
    ): Pair<String, String> = withContext(Dispatchers.IO) {
        val fallbackAr = "موقعي الحالي"
        val fallbackEn = "My Location"
        try {
            @Suppress("DEPRECATION")
            val arList = Geocoder(context, Locale("ar")).getFromLocation(lat, lon, 1)
            @Suppress("DEPRECATION")
            val enList = Geocoder(context, Locale.ENGLISH).getFromLocation(lat, lon, 1)
            val arAddr = arList?.firstOrNull()
            val enAddr = enList?.firstOrNull()
            val arName = listOfNotNull(arAddr?.subLocality, arAddr?.locality, arAddr?.adminArea)
                .firstOrNull { it.isNotBlank() } ?: fallbackAr
            val enName = listOfNotNull(enAddr?.subLocality, enAddr?.locality, enAddr?.adminArea)
                .firstOrNull { it.isNotBlank() } ?: arName.ifBlank { fallbackEn }
            arName to enName
        } catch (_: Exception) {
            fallbackAr to fallbackEn
        }
    }
}
