package com.example.location

import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import android.os.Looper
import androidx.core.content.ContextCompat
import com.example.data.LibraryDefaults
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.coroutines.resume
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

sealed interface LocationCheckResult {
    data class Verified(
        val distanceMeters: Int,
        val isInsideLibrary: Boolean
    ) : LocationCheckResult

    data class Unavailable(val reason: String) : LocationCheckResult
}

object LocationHelper {

    fun calculateHaversineDistance(
        lat1: Double,
        lon1: Double,
        lat2: Double,
        lon2: Double
    ): Int {
        val earthRadiusMeters = 6_371_000.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val rawA = sin(dLat / 2) * sin(dLat / 2) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
            sin(dLon / 2) * sin(dLon / 2)
        val a = rawA.coerceIn(0.0, 1.0)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return (earthRadiusMeters * c).roundToInt()
    }

    fun hasLocationPermission(context: Context): Boolean {
        val fine = ContextCompat.checkSelfPermission(
            context,
            android.Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val coarse = ContextCompat.checkSelfPermission(
            context,
            android.Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        return fine || coarse
    }

    @SuppressLint("MissingPermission")
    suspend fun checkLibraryDistance(context: Context): LocationCheckResult {
        if (!hasLocationPermission(context)) {
            return LocationCheckResult.Unavailable(
                "Location permission not granted. Allow GPS access and tap Refresh."
            )
        }

        val manager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
            ?: return LocationCheckResult.Unavailable("Location service unavailable on this device.")

        val gpsEnabled = runCatching { manager.isProviderEnabled(LocationManager.GPS_PROVIDER) }.getOrDefault(false)
        val netEnabled = runCatching { manager.isProviderEnabled(LocationManager.NETWORK_PROVIDER) }.getOrDefault(false)
        if (!gpsEnabled && !netEnabled) {
            return LocationCheckResult.Unavailable(
                "Device GPS is turned off. Enable Location services and tap Refresh."
            )
        }

        // Fast path: check recent cached location (< 2 min)
        val providers = buildList {
            if (gpsEnabled) add(LocationManager.GPS_PROVIDER)
            if (netEnabled) add(LocationManager.NETWORK_PROVIDER)
        }
        val recent = providers.mapNotNull { provider ->
            runCatching { manager.getLastKnownLocation(provider) }.getOrNull()
        }.maxByOrNull { it.time }

        val isRecentAndAccurate = recent != null &&
            (System.currentTimeMillis() - recent.time) < 120_000L &&
            (!recent.hasAccuracy() || recent.accuracy <= 100f)

        val fresh = if (isRecentAndAccurate) {
            recent
        } else {
            requestFreshLocation(manager, providers) ?: recent
        }

        if (fresh == null) {
            return LocationCheckResult.Unavailable(
                "GPS timed out. Move near an open window and tap Refresh."
            )
        }

        val distance = calculateHaversineDistance(
            fresh.latitude,
            fresh.longitude,
            LibraryDefaults.LIBRARY_LAT,
            LibraryDefaults.LIBRARY_LON
        )
        return LocationCheckResult.Verified(
            distanceMeters = distance,
            isInsideLibrary = distance <= LibraryDefaults.ALLOWED_DISTANCE_METERS
        )
    }

    @SuppressLint("MissingPermission")
    private suspend fun requestFreshLocation(
        manager: LocationManager,
        providers: List<String>
    ): Location? = withTimeoutOrNull(10_000L) {
        suspendCancellableCoroutine { cont ->
            val listener = object : LocationListener {
                override fun onLocationChanged(location: Location) {
                    runCatching { manager.removeUpdates(this) }
                    if (cont.isActive) cont.resume(location)
                }

                override fun onProviderEnabled(provider: String) = Unit
                override fun onProviderDisabled(provider: String) = Unit
                @Deprecated("Deprecated in Android API 29")
                override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) = Unit
            }

            providers.forEach { provider ->
                runCatching {
                    manager.requestLocationUpdates(
                        provider,
                        0L,
                        0f,
                        listener,
                        Looper.getMainLooper()
                    )
                }
            }

            cont.invokeOnCancellation {
                runCatching { manager.removeUpdates(listener) }
            }
        }
    }
}
