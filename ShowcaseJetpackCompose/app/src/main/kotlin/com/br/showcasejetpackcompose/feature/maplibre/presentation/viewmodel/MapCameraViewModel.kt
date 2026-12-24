package com.br.showcasejetpackcompose.feature.maplibre.presentation.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel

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
