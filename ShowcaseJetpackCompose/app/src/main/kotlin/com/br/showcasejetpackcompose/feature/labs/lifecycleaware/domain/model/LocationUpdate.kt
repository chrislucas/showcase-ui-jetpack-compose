package com.br.showcasejetpackcompose.feature.labs.lifecycleaware.domain.model

data class GeoPoint(val latitude: Double, val longitude: Double)

sealed interface LocationUpdate {
    data class Fix(val point: GeoPoint) : LocationUpdate

    /** A localização está desligada no aparelho, ou não há provedor que a permissão concedida alcance. */
    data object Unavailable : LocationUpdate
}
