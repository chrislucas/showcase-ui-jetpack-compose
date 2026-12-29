package com.br.showcasejetpackcompose.feature.labs.lifecycleaware.data.sensor

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import android.os.Build
import android.os.Looper
import androidx.core.content.ContextCompat
import androidx.core.location.LocationListenerCompat
import androidx.core.location.LocationManagerCompat
import androidx.core.location.LocationRequestCompat
import com.br.showcasejetpackcompose.feature.labs.lifecycleaware.domain.model.GeoPoint
import com.br.showcasejetpackcompose.feature.labs.lifecycleaware.domain.model.LocationUpdate
import com.br.showcasejetpackcompose.feature.labs.lifecycleaware.domain.repository.LocationRepository
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

/**
 * Transforma o par `requestLocationUpdates`/`removeUpdates` num fluxo frio.
 *
 * Esta classe não conhece `Lifecycle`. Quem decide quando ligar é quem coleta; o `awaitClose` garante
 * que cancelar a coleta desliga o provedor.
 */
class LocationManagerRepository(private val context: Context) : LocationRepository {

    private val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager

    // bestProvider() só devolve provedor coberto pela permissão concedida.
    @SuppressLint("MissingPermission")
    override fun updates(): Flow<LocationUpdate> = callbackFlow {
        val listener = object : LocationListenerCompat {
            override fun onLocationChanged(location: Location) {
                trySend(location.toFix())
            }

            override fun onProviderDisabled(provider: String) {
                trySend(LocationUpdate.Unavailable)
            }
        }

        val provider = bestProvider()
        if (provider == null) {
            trySend(LocationUpdate.Unavailable)
        } else {
            locationManager.getLastKnownLocation(provider)?.let { trySend(it.toFix()) }
            LocationManagerCompat.requestLocationUpdates(
                locationManager,
                provider,
                locationRequest(),
                listener,
                Looper.getMainLooper(),
            )
        }
        awaitClose { LocationManagerCompat.removeUpdates(locationManager, listener) }
    }

    // A qualidade padrão é BALANCED: com ela, o provedor "fused" pode nem ligar o GPS.
    private fun locationRequest() = LocationRequestCompat.Builder(INTERVAL_MS)
        .setQuality(LocationRequestCompat.QUALITY_HIGH_ACCURACY)
        .build()

    private fun bestProvider(): String? {
        val fine = isGranted(Manifest.permission.ACCESS_FINE_LOCATION)
        val coarse = fine || isGranted(Manifest.permission.ACCESS_COARSE_LOCATION)
        val candidates = buildList {
            if (coarse && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) add(LocationManager.FUSED_PROVIDER)
            // Só com a localização aproximada, pedir GPS lança SecurityException.
            if (fine) add(LocationManager.GPS_PROVIDER)
            if (coarse) add(LocationManager.NETWORK_PROVIDER)
        }
        return candidates.firstOrNull { it in locationManager.allProviders }
    }

    private fun isGranted(permission: String) =
        ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED

    private fun Location.toFix() = LocationUpdate.Fix(GeoPoint(latitude, longitude))

    private companion object {
        const val INTERVAL_MS = 1_000L
    }
}
