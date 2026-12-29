package com.br.showcasejetpackcompose.feature.labs.lifecycleaware.presentation.viewmodel

import androidx.lifecycle.ViewModel
import com.br.showcasejetpackcompose.feature.labs.lifecycleaware.domain.model.LocationUpdate
import com.br.showcasejetpackcompose.feature.labs.lifecycleaware.domain.repository.LocationRepository
import com.br.showcasejetpackcompose.feature.labs.lifecycleaware.presentation.effect.LocationMapEffect
import com.br.showcasejetpackcompose.feature.labs.lifecycleaware.presentation.state.LocationMapUiState
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update

class LocationMapViewModel(private val repository: LocationRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(LocationMapUiState())
    val uiState: StateFlow<LocationMapUiState> = _uiState.asStateFlow()

    private val _effects = Channel<LocationMapEffect>(Channel.BUFFERED)
    val effects: Flow<LocationMapEffect> = _effects.receiveAsFlow()

    fun onPermissionChanged(granted: Boolean) {
        _uiState.update { it.copy(hasPermission = granted) }
    }

    /**
     * Suspende enquanto a localização estiver ligada. Não usa `viewModelScope` de propósito: o
     * `ViewModel` vive mais que a tela visível, e o GPS continuaria ligado em segundo plano.
     */
    suspend fun trackLocation() {
        _uiState.update { it.copy(isTracking = true) }
        try {
            repository.updates().collect { update ->
                when (update) {
                    is LocationUpdate.Fix ->
                        _uiState.update { it.copy(point = update.point, fixes = it.fixes + 1) }

                    LocationUpdate.Unavailable -> _effects.trySend(LocationMapEffect.LocationUnavailable)
                }
            }
        } finally {
            _uiState.update { it.copy(isTracking = false) }
        }
    }
}
