package com.br.showcasejetpackcompose.feature.labs.lifecycleaware.presentation.effect

sealed interface EffectLabEffect {
    data class ShowMessage(val id: Int) : EffectLabEffect
}
