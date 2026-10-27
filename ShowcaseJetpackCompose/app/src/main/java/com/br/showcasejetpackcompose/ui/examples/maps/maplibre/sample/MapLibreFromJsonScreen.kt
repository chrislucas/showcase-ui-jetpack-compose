package com.br.showcasejetpackcompose.ui.examples.maps.maplibre.sample

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.br.showcasejetpackcompose.R
import com.br.showcasejetpackcompose.ui.examples.foundation.menu.floatmenu.ExpandableFabMenu
import com.br.showcasejetpackcompose.ui.examples.foundation.menu.floatmenu.FabMenuItem
import com.br.showcasejetpackcompose.ui.examples.maps.maplibre.MapCameraState
import com.br.showcasejetpackcompose.ui.examples.maps.maplibre.MapCameraStateSaver
import com.br.showcasejetpackcompose.ui.examples.maps.maplibre.sample.core.TestStyles
import com.br.showcasejetpackcompose.ui.examples.maps.maplibre.sample.core.readMapLibreStyle
import org.maplibre.android.camera.CameraPosition
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.MapView
import org.maplibre.android.maps.Style


private val STYLE_URL = TestStyles.getPredefinedStyleWithFallback("Streets")
@Composable
fun MapLibreLoadFromJsonScreen(
    modifier: Modifier,
    mapView: MapView,
) {
    val lifecycleOwner = LocalLifecycleOwner.current

    var cameraState: MapCameraState by rememberSaveable(stateSaver = MapCameraStateSaver) {
        mutableStateOf(
            MapCameraState(
                latitude = -40.749851,
                longitude = -73.967966,
                zoom = 4.0,
            ),
        )
    }

    var mapLibreMap by remember { mutableStateOf<MapLibreMap?>(null) }
    var isMenuExpanded by rememberSaveable { mutableStateOf(false) }

    val saveCurrentCamera = {
        mapLibreMap?.cameraPosition?.let { pos ->
            pos.target?.let { target ->
                cameraState = MapCameraState(
                    latitude = target.latitude,
                    longitude = target.longitude,
                    zoom = pos.zoom,
                )
            }
        }
        Unit
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> mapView.onStart()
                Lifecycle.Event.ON_RESUME -> mapView.onResume()
                Lifecycle.Event.ON_PAUSE -> {
                    // ON_PAUSE dispara cedo; cobre saídas rápidas e perda de foco.
                    saveCurrentCamera()
                    mapView.onPause()
                }
                Lifecycle.Event.ON_STOP -> {
                    // ON_STOP é o último ponto garantido antes de onSaveInstanceState/
                    // onDestroy na rotação — ponto canônico para persistir estado.
                    saveCurrentCamera()
                    mapView.onStop()
                }
                Lifecycle.Event.ON_DESTROY -> mapView.onDestroy()
                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            mapView.onDestroy()
        }
    }

    val errorOnLoadMap = remember { mutableStateOf(false) }

    DisposableEffect(mapView) {
        mapView.getMapAsync { map ->
            mapLibreMap = map

            // Restaura a posição salva (ou aplica o default na primeira execução).
            val current = cameraState
            map.cameraPosition = CameraPosition.Builder()
                .target(LatLng(current.latitude, current.longitude))
                .zoom(current.zoom)
                .bearing(0.0)
                .tilt(0.0)
                .build()
            
            try {
                //val styleJson = readMapLibreStyle(mapView.context)
                map.setStyle(Style.Builder().fromUri(STYLE_URL))
            } catch (_: Exception) {
                errorOnLoadMap.value = true
            }


            // Persiste a posição sempre que a câmera para de se mover.
            map.addOnCameraIdleListener {
                val pos = map.cameraPosition
                pos.target?.let { target ->
                    cameraState = MapCameraState(
                        latitude = target.latitude,
                        longitude = target.longitude,
                        zoom = pos.zoom,
                    )
                }
            }
        }
        onDispose { }
    }

    val zoomMenuItems = remember(mapLibreMap) {
        listOf(
            FabMenuItem(
                icon = Icons.Filled.Add,
                label = "Zoom in",
                onClick = { mapLibreMap?.animateCamera(CameraUpdateFactory.zoomIn()) },
            ),
            FabMenuItem(
                icon = Icons.Filled.Remove,
                label = "Zoom out",
                onClick = { mapLibreMap?.animateCamera(CameraUpdateFactory.zoomOut()) },
            ),
        )
    }

    Scaffold(
        modifier = modifier,
        floatingActionButton = {
            ExpandableFabMenu(
                expanded = isMenuExpanded,
                onExpandedChange = { isMenuExpanded = it },
                items = zoomMenuItems,
            )
        },
    ) { paddingValues ->
        Box(modifier = Modifier.padding(paddingValues)) {
            AndroidView(
                factory = { mapView },
                modifier = modifier.padding(paddingValues),
            )

            if (errorOnLoadMap.value) {
                MapUnavailableNotice(
                    modifier = Modifier.align(Alignment.Center),
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun MapUnavailableNotice(
    modifier: Modifier = Modifier,
) {
    Card(modifier = modifier.widthIn(max = 420.dp).testTag("MAP_UNAVAILABLE_TAG")) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(imageVector = Icons.Filled.Warning, contentDescription = null)
            Text(
                text = stringResource(R.string.map_unavailable_title),
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 12.dp),
            )
            Text(
                text = stringResource(R.string.map_unavailable_message),
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 8.dp),
            )
        }
    }
}