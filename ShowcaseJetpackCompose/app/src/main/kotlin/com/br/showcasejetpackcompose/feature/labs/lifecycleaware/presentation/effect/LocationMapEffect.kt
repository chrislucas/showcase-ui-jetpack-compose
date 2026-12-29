package com.br.showcasejetpackcompose.feature.labs.lifecycleaware.presentation.effect

sealed interface LocationMapEffect {
    data object LocationUnavailable : LocationMapEffect
}
