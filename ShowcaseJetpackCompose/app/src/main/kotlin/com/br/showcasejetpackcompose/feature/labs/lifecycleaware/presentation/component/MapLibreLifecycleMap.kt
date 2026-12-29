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
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.MapView
import org.maplibre.android.maps.Style
import org.maplibre.android.style.layers.CircleLayer
import org.maplibre.android.style.layers.PropertyFactory.circleColor
import org.maplibre.android.style.layers.PropertyFactory.circleRadius
import org.maplibre.android.style.sources.GeoJsonSource
import org.maplibre.geojson.Point

private const val STYLE_URL = "https://demotiles.maplibre.org/style.json"
private const val LOCATION_ID = "lab-location"
private const val FOLLOW_ZOOM = 5.0

/** Um `MapView` do MapLibre que segue o `LocalLifecycleOwner` mais próximo, do CREATED ao DESTROYED. */
@Composable
internal fun MapLibreLifecycleMap(
    point: GeoPoint?,
    onStage: (Lifecycle.State, String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    // Ciclo de vida novo, mapa novo: o anterior já foi destruído.
    key(lifecycle) {
        val context = LocalContext.current
        val mapView = remember { MapView(context) }
        var map by remember { mutableStateOf<MapLibreMap?>(null) }
        var style by remember { mutableStateOf<Style?>(null) }

        ForwardLifecycleEffect(target = mapView) { event ->
            mapView.forward(event)
            onStage(event.targetState, "MapLibre recebeu $event")
        }

        LaunchedEffect(mapView) {
            mapView.getMapAsync { readyMap ->
                map = readyMap
                readyMap.setStyle(Style.Builder().fromUri(STYLE_URL)) { readyStyle ->
                    readyStyle.addSource(GeoJsonSource(LOCATION_ID))
                    readyStyle.addLayer(
                        CircleLayer(LOCATION_ID, LOCATION_ID).withProperties(circleRadius(8f), circleColor("#D32F2F")),
                    )
                    style = readyStyle
                }
            }
        }

        // STARTED: a tela está visível, então o ponto precisa estar certo.
        LifecycleAwareEffect(key = style to point) {
            if (point != null) {
                style?.getSourceAs<GeoJsonSource>(LOCATION_ID)
                    ?.setGeoJson(Point.fromLngLat(point.longitude, point.latitude))
            }
        }

        // RESUMED: animar a câmera só interessa com a tela em primeiro plano.
        LifecycleAwareEffect(key = map to point, minActiveState = Lifecycle.State.RESUMED) {
            if (point != null) {
                map?.animateCamera(
                    CameraUpdateFactory.newLatLngZoom(LatLng(point.latitude, point.longitude), FOLLOW_ZOOM),
                )
            }
        }

        AndroidView(factory = { mapView }, modifier = modifier)
    }
}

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
