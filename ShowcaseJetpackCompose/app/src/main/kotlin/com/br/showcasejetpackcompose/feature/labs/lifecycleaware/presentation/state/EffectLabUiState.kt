package com.br.showcasejetpackcompose.feature.labs.lifecycleaware.presentation.state

/** O que foi enviado e o que chegou à tela por cada caminho. */
data class EffectLabUiState(
    val sent: Int = 0,
    val receivedFromChannel: List<Int> = emptyList(),
    val receivedFromSharedFlow: List<Int> = emptyList(),
)
