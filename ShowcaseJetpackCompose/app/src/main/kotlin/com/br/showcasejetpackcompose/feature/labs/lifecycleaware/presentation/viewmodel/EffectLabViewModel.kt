package com.br.showcasejetpackcompose.feature.labs.lifecycleaware.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.br.showcasejetpackcompose.feature.labs.lifecycleaware.presentation.effect.EffectLabEffect
import com.br.showcasejetpackcompose.feature.labs.lifecycleaware.presentation.event.EffectLabEvent
import com.br.showcasejetpackcompose.feature.labs.lifecycleaware.presentation.state.EffectLabUiState
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.flow.updateAndGet
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.seconds

/** Envia cada efeito por dois caminhos para comparar o que acontece quando ninguém está coletando. */
class EffectLabViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(EffectLabUiState())
    val uiState: StateFlow<EffectLabUiState> = _uiState.asStateFlow()

    // Guarda o efeito até alguém coletar.
    private val channel = Channel<EffectLabEffect>(Channel.UNLIMITED)
    val channelEffects: Flow<EffectLabEffect> = channel.receiveAsFlow()

    // Sem replay: sem coletor, o efeito é descartado. O buffer extra só atende coletor lento.
    private val _sharedFlowEffects = MutableSharedFlow<EffectLabEffect>(extraBufferCapacity = 64)
    val sharedFlowEffects: SharedFlow<EffectLabEffect> = _sharedFlowEffects.asSharedFlow()

    fun onEvent(event: EffectLabEvent) {
        when (event) {
            EffectLabEvent.SendClicked -> send()

            EffectLabEvent.SendLaterClicked -> viewModelScope.launch {
                delay(SEND_DELAY)
                send()
            }

            is EffectLabEvent.ChannelEffectHandled ->
                _uiState.update { it.copy(receivedFromChannel = it.receivedFromChannel + event.id) }

            is EffectLabEvent.SharedFlowEffectHandled ->
                _uiState.update { it.copy(receivedFromSharedFlow = it.receivedFromSharedFlow + event.id) }
        }
    }

    private fun send() {
        val id = _uiState.updateAndGet { it.copy(sent = it.sent + 1) }.sent
        val effect = EffectLabEffect.ShowMessage(id)
        channel.trySend(effect)
        _sharedFlowEffects.tryEmit(effect)
    }

    companion object {
        val SEND_DELAY = 3.seconds
    }
}
