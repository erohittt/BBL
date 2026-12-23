package com.example

import android.Manifest
import android.app.Application
import android.content.Context
import android.location.Location
import android.location.LocationManager
import androidx.test.core.app.ApplicationProvider
import com.example.data.LibraryDefaults
import com.example.location.LocationCheckResult
import com.example.location.LocationHelper
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class LibraryLocationTest {

    private lateinit var app: Application
    private lateinit var locationManager: LocationManager

    @Before
    fun setup() {
        app = ApplicationProvider.getApplicationContext()
        locationManager = app.getSystemService(Context.LOCATION_SERVICE) as LocationManager
    }

    private fun makeLocation(lat: Double, lon: Double, accuracy: Float = 8f): Location =
        Location(LocationManager.GPS_PROVIDER).apply {
            latitude = lat
            longitude = lon
            this.accuracy = accuracy
            time = System.currentTimeMillis()
        }

    @Test
    fun check1_exactLibraryConstantsMatchUserAddressAndCoordinates() {
        assertEquals(
            "HR73+3V6, Ambedkar Nagar, Bhind, Madhya Pradesh 477001",
            LibraryDefaults.DEFAULT_ADDRESS
        )
        assertEquals(26.563462, LibraryDefaults.LIBRARY_LAT, 0.000001)
        assertEquals(78.807245, LibraryDefaults.LIBRARY_LON, 0.000001)
        assertEquals(100, LibraryDefaults.ALLOWED_DISTANCE_METERS)
    }

    @Test
    fun check2_haversineDistance_insideBoundaryOutsideAndOldLocation() {
        // Exact library spot -> 0m
        val exact = LocationHelper.calculateHaversineDistance(
            26.563462, 78.807245,
            LibraryDefaults.LIBRARY_LAT, LibraryDefaults.LIBRARY_LON
        )
        assertEquals(0, exact)

        // ~50m north -> inside 100m
        val inside50m = LocationHelper.calculateHaversineDistance(
            26.563912, 78.807245,
            LibraryDefaults.LIBRARY_LAT, LibraryDefaults.LIBRARY_LON
        )
        assertTrue("Expected ~50m, got $inside50m", inside50m in 45..55)
        assertTrue(inside50m <= LibraryDefaults.ALLOWED_DISTANCE_METERS)

        // ~95m east -> inside 100m boundary
        val inside95m = LocationHelper.calculateHaversineDistance(
            26.563462, 78.808200,
            LibraryDefaults.LIBRARY_LAT, LibraryDefaults.LIBRARY_LON
        )
        assertTrue("Expected ~95m, got $inside95m", inside95m in 85..100)
        assertTrue(inside95m <= LibraryDefaults.ALLOWED_DISTANCE_METERS)

        // ~150m north -> outside 100m
        val outside150m = LocationHelper.calculateHaversineDistance(
            26.564812, 78.807245,
            LibraryDefaults.LIBRARY_LAT, LibraryDefaults.LIBRARY_LON
        )
        assertTrue("Expected ~150m, got $outside150m", outside150m in 140..160)
        assertFalse(outside150m <= LibraryDefaults.ALLOWED_DISTANCE_METERS)

        // Old New Tahsil address (26.5587, 78.7873) -> ~2,050m away -> definitely outside
        val oldLocation = LocationHelper.calculateHaversineDistance(
            26.5587, 78.7873,
            LibraryDefaults.LIBRARY_LAT, LibraryDefaults.LIBRARY_LON
        )
        assertTrue("Old location should be >1900m away, got $oldLocation", oldLocation > 1900)
        assertFalse(oldLocation <= LibraryDefaults.ALLOWED_DISTANCE_METERS)
    }

    @Test
    fun check3_checkLibraryDistance_endToEndWithShadowLocationManager() = runTest {
        // Without permission -> Unavailable
        val noPerm = LocationHelper.checkLibraryDistance(app)
        assertTrue(noPerm is LocationCheckResult.Unavailable)

        // Grant permission
        val shadowApp = shadowOf(app)
        shadowApp.grantPermissions(Manifest.permission.ACCESS_FINE_LOCATION)

        // GPS disabled -> Unavailable
        val shadowLm = shadowOf(locationManager)
        shadowLm.setProviderEnabled(LocationManager.GPS_PROVIDER, false)
        shadowLm.setProviderEnabled(LocationManager.NETWORK_PROVIDER, false)
        val gpsOff = LocationHelper.checkLibraryDistance(app)
        assertTrue(gpsOff is LocationCheckResult.Unavailable)

        // Enable GPS and verify exact library spot -> Active / Inside (0m)
        shadowLm.setProviderEnabled(LocationManager.GPS_PROVIDER, true)
        shadowLm.setLastKnownLocation(
            LocationManager.GPS_PROVIDER,
            makeLocation(26.563462, 78.807245)
        )
        val atLibrary = LocationHelper.checkLibraryDistance(app) as LocationCheckResult.Verified
        assertTrue(atLibrary.isInsideLibrary)
        assertEquals(0, atLibrary.distanceMeters)

        // 40m away -> Active / Inside
        shadowLm.setLastKnownLocation(
            LocationManager.GPS_PROVIDER,
            makeLocation(26.563822, 78.807245)
        )
        val nearby = LocationHelper.checkLibraryDistance(app) as LocationCheckResult.Verified
        assertTrue(nearby.isInsideLibrary)
        assertTrue(nearby.distanceMeters in 35..45)

        // Old New Tahsil spot -> Inactive / Outside (~2km)
        shadowLm.setLastKnownLocation(
            LocationManager.GPS_PROVIDER,
            makeLocation(26.5587, 78.7873)
        )
        val atOldSpot = LocationHelper.checkLibraryDistance(app) as LocationCheckResult.Verified
        assertFalse(atOldSpot.isInsideLibrary)
        assertTrue(atOldSpot.distanceMeters > 1900)
    }
}
