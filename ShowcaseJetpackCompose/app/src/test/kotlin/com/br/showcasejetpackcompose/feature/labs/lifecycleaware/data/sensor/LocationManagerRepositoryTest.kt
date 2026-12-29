package com.br.showcasejetpackcompose.feature.labs.lifecycleaware.data.sensor

import android.Manifest
import android.app.Application
import android.content.Context
import android.location.Location
import android.location.LocationManager
import androidx.test.core.app.ApplicationProvider
import com.br.showcasejetpackcompose.feature.labs.lifecycleaware.domain.model.GeoPoint
import com.br.showcasejetpackcompose.feature.labs.lifecycleaware.domain.model.LocationUpdate
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [30])
class LocationManagerRepositoryTest {

    private val app: Application = ApplicationProvider.getApplicationContext()
    private val shadow = shadowOf(app.getSystemService(Context.LOCATION_SERVICE) as LocationManager)
    private val received = mutableListOf<LocationUpdate>()

    private fun TestScope.collectUpdates() = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
        LocationManagerRepository(app).updates().collect { received += it }
    }

    private fun requests(provider: String) = shadow.getLegacyLocationRequests(provider).size

    @Test
    fun collectingTurnsTheProviderOn_cancellingTurnsItOff() = runTest {
        shadowOf(app).grantPermissions(Manifest.permission.ACCESS_FINE_LOCATION)
        shadow.setProviderEnabled(LocationManager.GPS_PROVIDER, true)

        val job = collectUpdates()
        assertEquals(1, requests(LocationManager.GPS_PROVIDER))
        shadow.simulateLocation(
            Location(LocationManager.GPS_PROVIDER).apply {
                latitude = -23.5
                longitude = -46.6
                time = 1
                elapsedRealtimeNanos = 1
                accuracy = 1f
            },
        )
        shadowOf(app.mainLooper).idle()
        assertTrue(LocationUpdate.Fix(GeoPoint(-23.5, -46.6)) in received)

        job.cancel()
        assertEquals(0, requests(LocationManager.GPS_PROVIDER))
    }

    @Test
    fun approximatePermission_usesTheNetworkProvider() = runTest {
        shadowOf(app).grantPermissions(Manifest.permission.ACCESS_COARSE_LOCATION)
        shadow.setProviderEnabled(LocationManager.NETWORK_PROVIDER, true)

        collectUpdates()

        assertEquals(0, requests(LocationManager.GPS_PROVIDER))
        assertEquals(1, requests(LocationManager.NETWORK_PROVIDER))
    }

    @Test
    fun withoutPermission_reportsUnavailable() = runTest {
        collectUpdates()

        assertEquals(listOf(LocationUpdate.Unavailable), received)
    }
}
