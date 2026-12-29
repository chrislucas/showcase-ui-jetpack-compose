package com.br.showcasejetpackcompose.feature.labs.lifecycleaware.presentation.event

sealed interface EffectLabEvent {
    data object SendClicked : EffectLabEvent
    data object SendLaterClicked : EffectLabEvent
    data class ChannelEffectHandled(val id: Int) : EffectLabEvent
    data class SharedFlowEffectHandled(val id: Int) : EffectLabEvent
}
