package com.br.showcasejetpackcompose.feature.maplibre.presentation.screen

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import com.br.showcasejetpackcompose.feature.fabmenu.presentation.component.ExpandableFabMenu
import com.br.showcasejetpackcompose.feature.fabmenu.presentation.component.FabMenuItem
import org.maplibre.android.camera.CameraPosition
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.MapView
import org.maplibre.android.maps.Style

/**
 * ABORDAGEM 1 — ViewModel + SavedStateHandle.
 *
 * O estado da câmera (lat, lng, zoom) vive no [SavedStateHandle] dentro de um
 * [MapCameraViewModel]. O `SavedStateHandle` persiste primitivos (Double) no
 * Bundle, de modo que a posição sobrevive tanto à ROTAÇÃO quanto à MORTE DE
 * PROCESSO (ex.: app em background derrubado pelo sistema).
 *
 * Pontos-chave para o estudo:
 *  1. `getMapAsync` é registrado UMA vez dentro de um `DisposableEffect`, e não
 *     no corpo do composable — assim a câmera não é resetada a cada recomposição.
 *  2. A posição inicial vem do ViewModel (restaurada ou default), nunca de um
 *     literal fixo.
 *  3. `addOnCameraIdleListener` grava a posição mais recente no ViewModel, então
 *     o que é restaurado é a ÚLTIMA posição navegada pelo usuário.
 */
class MapCameraViewModel(
    private val savedStateHandle: SavedStateHandle,
) : ViewModel() {

    // Lê o estado salvo (restaurado após rotação/morte de processo) ou o default.
    val latitude: Double get() = savedStateHandle[KEY_LAT] ?: DEFAULT_LAT
    val longitude: Double get() = savedStateHandle[KEY_LNG] ?: DEFAULT_LNG
    val zoom: Double get() = savedStateHandle[KEY_ZOOM] ?: DEFAULT_ZOOM

    fun saveCamera(latitude: Double, longitude: Double, zoom: Double) {
        savedStateHandle[KEY_LAT] = latitude
        savedStateHandle[KEY_LNG] = longitude
        savedStateHandle[KEY_ZOOM] = zoom
    }

    companion object {
        private const val KEY_LAT = "camera_lat"
        private const val KEY_LNG = "camera_lng"
        private const val KEY_ZOOM = "camera_zoom"

        private const val DEFAULT_LAT = -23.5053423
        private const val DEFAULT_LNG = -46.3602821
        private const val DEFAULT_ZOOM = 4.0
    }
}

@Composable
fun MapLibreWithViewModelScreen(
    modifier: Modifier,
    mapView: MapView,
    viewModel: MapCameraViewModel = viewModel(),
) {
    val lifecycleOwner = LocalLifecycleOwner.current

    var mapLibreMap by remember { mutableStateOf<MapLibreMap?>(null) }
    /*
        Todo, mover para uma UiState gerenciado pela viewModel
     */
    var isMenuExpanded by rememberSaveable { mutableStateOf(false) }

    // Encaminha os eventos de lifecycle para o MapView.
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> mapView.onStart()
                Lifecycle.Event.ON_RESUME -> mapView.onResume()
                Lifecycle.Event.ON_PAUSE -> {
                    // Salva a posição antes de uma possível recriação. ON_PAUSE
                    // dispara cedo; cobre saídas rápidas e perda de foco.
                    saveCurrentCamera(mapLibreMap, viewModel)
                    mapView.onPause()
                }
                Lifecycle.Event.ON_STOP -> {
                    // ON_STOP é o último ponto garantido antes de onSaveInstanceState/
                    // onDestroy na rotação — ponto canônico para persistir estado.
                    saveCurrentCamera(mapLibreMap, viewModel)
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

    // Registra o mapa UMA vez e liga o estado ao ViewModel.
    DisposableEffect(mapView) {
        mapView.getMapAsync { map ->
            mapLibreMap = map

            // Restaura a posição salva (ou aplica o default na primeira execução).
            map.cameraPosition = CameraPosition.Builder()
                .target(LatLng(viewModel.latitude, viewModel.longitude))
                .zoom(viewModel.zoom)
                .build()

            map.setStyle(
                Style.Builder().fromUri("https://demotiles.maplibre.org/style.json"),
            )

            // Persiste a posição sempre que a câmera para de se mover.
            map.addOnCameraIdleListener {
                val pos = map.cameraPosition
                pos.target?.let { target ->
                    viewModel.saveCamera(target.latitude, target.longitude, pos.zoom)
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
        AndroidView(
            factory = { mapView },
            modifier = modifier.padding(paddingValues),
        )
    }
}

/**
 * Lê a posição atual da câmera e persiste no ViewModel. Chamada nos eventos de
 * lifecycle (ON_PAUSE/ON_STOP) para fechar a janela de corrida em que o usuário
 * rotaciona o aparelho no meio de uma animação de zoom, antes do onCameraIdle.
 */
private fun saveCurrentCamera(map: MapLibreMap?, viewModel: MapCameraViewModel) {
    val pos = map?.cameraPosition ?: return
    pos.target?.let { target ->
        viewModel.saveCamera(target.latitude, target.longitude, pos.zoom)
    }
}
