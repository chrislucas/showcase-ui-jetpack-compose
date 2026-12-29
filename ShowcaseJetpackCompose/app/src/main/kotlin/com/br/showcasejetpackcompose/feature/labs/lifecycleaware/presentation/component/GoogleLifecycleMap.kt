package com.br.showcasejetpackcompose.feature.labs.lifecycleaware.presentation.component

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.br.showcasejetpackcompose.feature.labs.lifecycleaware.domain.model.GeoPoint
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.MapView
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions

private const val FOLLOW_ZOOM = 15f

/**
 * O `MapView` do Google Maps com o mesmo repasse de ciclo de vida do MapLibre.
 *
 * Aqui o ON_CREATE é obrigatório: sem `onCreate`, o SDK do Google não cria o mapa.
 */
@Composable
internal fun GoogleLifecycleMap(
    point: GeoPoint?,
    onStage: (Lifecycle.State, String) -> Unit,
    modifier: Modifier = Modifier,
) {
    key(LocalLifecycleOwner.current.lifecycle) {
        val context = LocalContext.current
        val mapView = remember { MapView(context) }
        var map by remember { mutableStateOf<GoogleMap?>(null) }

        ForwardLifecycleEffect(target = mapView) { event ->
            mapView.forward(event)
            onStage(event.targetState, "Google Maps recebeu $event")
        }

        LaunchedEffect(mapView) { mapView.getMapAsync { map = it } }

        // STARTED: a tela está visível, então o marcador precisa estar certo.
        LifecycleAwareEffect(key = map to point) {
            map?.let { readyMap ->
                readyMap.clear()
                point?.let { readyMap.addMarker(MarkerOptions().position(it.toLatLng())) }
            }
        }

        // RESUMED: animar a câmera só interessa com a tela em primeiro plano.
        LifecycleAwareEffect(key = map to point, minActiveState = Lifecycle.State.RESUMED) {
            point?.let { map?.animateCamera(CameraUpdateFactory.newLatLngZoom(it.toLatLng(), FOLLOW_ZOOM)) }
        }

        AndroidView(factory = { mapView }, modifier = modifier)
    }
}

private fun GeoPoint.toLatLng() = LatLng(latitude, longitude)

private fun MapView.forward(event: Lifecycle.Event) {
    when (event) {
        Lifecycle.Event.ON_CREATE -> onCreate(null)
        Lifecycle.Event.ON_START -> onStart()
        Lifecycle.Event.ON_RESUME -> onResume()
        Lifecycle.Event.ON_PAUSE -> onPause()
        Lifecycle.Event.ON_STOP -> onStop()
        Lifecycle.Event.ON_DESTROY -> onDestroy()
        Lifecycle.Event.ON_ANY -> Unit
    }
}
