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
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.br.showcasejetpackcompose.feature.fabmenu.presentation.component.ExpandableFabMenu
import com.br.showcasejetpackcompose.feature.fabmenu.presentation.component.FabMenuItem
import org.maplibre.android.camera.CameraPosition
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.MapView
import org.maplibre.android.maps.Style

/**
 * Estado da câmera como um tipo simples e imutável — fácil de serializar.
 */
data class MapCameraState(
    val latitude: Double,
    val longitude: Double,
    val zoom: Double,
)

/**
 * Saver que converte [MapCameraState] em uma lista de primitivos (Double) e de
 * volta. O `rememberSaveable` sabe guardar List<Double> no Bundle, logo este é
 * o jeito idiomático de preservar um objeto customizado sem torná-lo Parcelable.
 *
 * A ordem da lista é o contrato: [latitude, longitude, zoom].
 */
val MapCameraStateSaver = listSaver(
    save = { state -> listOf(state.latitude, state.longitude, state.zoom) },
    restore = { list -> MapCameraState(list[0], list[1], list[2]) },
)

/**
 * ABORDAGEM 2 — rememberSaveable + listSaver.
 *
 * Em vez de um ViewModel, o estado da câmera vive diretamente na UI via
 * `rememberSaveable`. Ele sobrevive à ROTAÇÃO e à MORTE DE PROCESSO porque é
 * persistido no Bundle do `savedInstanceState`.
 *
 * Quando preferir esta abordagem (em vez do ViewModel):
 *  - Estado puramente de UI, sem regra de negócio ou acesso a dados.
 *  - Componente autocontido que não precisa compartilhar estado com outras telas.
 *
 * Observação: o padrão de registrar `getMapAsync` em um `DisposableEffect`,
 * restaurar a posição na primeira carga e salvar em `onCameraIdle` é o mesmo da
 * abordagem com ViewModel — só muda ONDE o estado é guardado.
 */
@Composable
fun MapLibreWithListSaverScreen(
    modifier: Modifier,
    mapView: MapView,
) {
    val lifecycleOwner = LocalLifecycleOwner.current

    // Estado da câmera preservado via listSaver (rotação + morte de processo).
    // Com o delegate `by`, `rememberSaveable` aplica o Saver diretamente ao valor,
    // sem precisar envolver manualmente um MutableState.
    var cameraState: MapCameraState by rememberSaveable(stateSaver = MapCameraStateSaver) {
        mutableStateOf(
            MapCameraState(
                latitude = -23.5053423,
                longitude = -46.3602821,
                zoom = 4.0,
            ),
        )
    }

    var mapLibreMap by remember { mutableStateOf<MapLibreMap?>(null) }
    var isMenuExpanded by rememberSaveable { mutableStateOf(false) }

    // Lê a posição atual e atualiza o estado preservado. Usada nos eventos de
    // lifecycle para cobrir a rotação no meio de uma animação de zoom (antes do
    // onCameraIdle). A lambda fecha sobre o setter do delegate `by`.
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

    DisposableEffect(mapView) {
        mapView.getMapAsync { map ->
            mapLibreMap = map

            // Restaura a posição salva (ou aplica o default na primeira execução).
            val current = cameraState
            map.cameraPosition = CameraPosition.Builder()
                .target(LatLng(current.latitude, current.longitude))
                .zoom(current.zoom)
                .build()

            map.setStyle(
                Style.Builder().fromUri("https://demotiles.maplibre.org/style.json"),
            )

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
        AndroidView(
            factory = { mapView },
            modifier = modifier.padding(paddingValues),
        )
    }
}
