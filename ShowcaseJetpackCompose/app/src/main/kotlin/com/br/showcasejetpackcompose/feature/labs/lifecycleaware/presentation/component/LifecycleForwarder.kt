package com.br.showcasejetpackcompose.feature.labs.lifecycleaware.presentation.component

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.compose.LocalLifecycleOwner

/**
 * Repassa o ciclo de vida a um objeto que tem os próprios `onStart`, `onStop`, `onDestroy` (um `MapView`).
 *
 * [release] cobre a saída que o `Lifecycle` não avisa: o composable sai da tela com a Activity ainda
 * ativa. Ele desce degrau por degrau (ON_PAUSE → ON_STOP → ON_DESTROY), e só uma vez.
 */
internal class LifecycleForwarder(private val dispatch: (Lifecycle.Event) -> Unit) : LifecycleEventObserver {

    private var state = Lifecycle.State.INITIALIZED

    override fun onStateChanged(source: LifecycleOwner, event: Lifecycle.Event) {
        if (state != Lifecycle.State.DESTROYED) moveBy(event)
    }

    fun release() {
        generateSequence { Lifecycle.Event.downFrom(state) }.forEach(::moveBy)
    }

    private fun moveBy(event: Lifecycle.Event) {
        state = event.targetState
        dispatch(event)
    }
}

/** Liga [target] ao `LocalLifecycleOwner` mais próximo e o encerra na ordem ao sair da composição. */
@Composable
internal fun ForwardLifecycleEffect(target: Any, onEvent: (Lifecycle.Event) -> Unit) {
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val currentOnEvent by rememberUpdatedState(onEvent)
    DisposableEffect(target, lifecycle) {
        val forwarder = LifecycleForwarder { currentOnEvent(it) }
        lifecycle.addObserver(forwarder)
        onDispose {
            lifecycle.removeObserver(forwarder)
            forwarder.release()
        }
    }
}
