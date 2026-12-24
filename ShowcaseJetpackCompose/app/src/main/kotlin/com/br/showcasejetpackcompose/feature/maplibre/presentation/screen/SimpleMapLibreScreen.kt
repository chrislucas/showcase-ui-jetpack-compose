package com.br.showcasejetpackcompose.feature.maplibre.presentation.screen

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.br.showcasejetpackcompose.core.ui.ExpandableFabMenu
import com.br.showcasejetpackcompose.core.ui.FabMenuItem
import org.maplibre.android.camera.CameraPosition
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.MapView
import org.maplibre.android.maps.Style

@Composable
fun SimpleMapLibreScreen(
    modifier: Modifier,
    mapView: MapView
) {
    val lifecycleOwner = LocalLifecycleOwner.current

    // Guarda a referência do mapa, obtida de forma assíncrona em getMapAsync,
    // para que os botões de zoom possam controlar a câmera.
    var mapLibreMap by remember { mutableStateOf<MapLibreMap?>(null) }
    var isMenuExpanded by rememberSaveable { mutableStateOf(false) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                androidx.lifecycle.Lifecycle.Event.ON_START -> mapView.onStart()
                androidx.lifecycle.Lifecycle.Event.ON_RESUME -> mapView.onResume()
                androidx.lifecycle.Lifecycle.Event.ON_PAUSE -> mapView.onPause()
                androidx.lifecycle.Lifecycle.Event.ON_STOP -> mapView.onStop()
                androidx.lifecycle.Lifecycle.Event.ON_DESTROY -> mapView.onDestroy()
                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            mapView.onDestroy()
        }
    }

    // Num efeito, e não no corpo: com o mapa pronto, getMapAsync chama o callback na hora, e cada
    // recomposição reposicionaria a câmera e recarregaria o estilo.
    LaunchedEffect(mapView) {
        mapView.getMapAsync { map ->
            mapLibreMap = map
            map.cameraPosition = CameraPosition.Builder()
                .target(LatLng(-23.5053423, -46.3602821))
                .zoom(4.0)
                .build()

            map.setStyle(
                Style.Builder().fromUri("https://demotiles.maplibre.org/style.json")
            ) { style ->
                // O mapa está carregado e pronto!
                // Aqui você pode adicionar marcadores, linhas ou mover a câmera.
            }
        }
    }

    val zoomMenuItems = remember(mapLibreMap) {
        listOf(
            FabMenuItem(
                icon = Icons.Filled.Add,
                label = "Zoom in",
                /*
                    https://maplibre.org/maplibre-native/android/examples/camera/zoom-methods//
                 */
                onClick = { mapLibreMap?.animateCamera(CameraUpdateFactory.zoomIn()) }
            ),
            FabMenuItem(
                icon = Icons.Filled.Remove,
                label = "Zoom out",
                onClick = { mapLibreMap?.animateCamera(CameraUpdateFactory.zoomOut()) }
            )
        )
    }

    Scaffold(
        modifier = modifier,
        floatingActionButton = {
            ExpandableFabMenu(
                expanded = isMenuExpanded,
                onExpandedChange = { isMenuExpanded = it },
                items = zoomMenuItems
            )
        }
    ) { paddingValues ->
        // Renderiza o MapView no AndroidView
        AndroidView(
            factory = { mapView },
            modifier = modifier.padding(paddingValues)
        )
    }
}
