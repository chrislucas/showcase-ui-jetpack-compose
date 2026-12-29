package com.br.showcasejetpackcompose.feature.labs.lifecycleaware.presentation.state

import com.br.showcasejetpackcompose.feature.labs.lifecycleaware.domain.model.GeoPoint

data class LocationMapUiState(
    val hasPermission: Boolean = false,
    val isTracking: Boolean = false,
    val point: GeoPoint? = null,
    val fixes: Int = 0,
)
