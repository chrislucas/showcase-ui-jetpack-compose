package com.br.showcasejetpackcompose.ui.examples.states.derivatestate.core

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle

/*
    - qual a ordem do Lifecycle.State.STARTED
        1. INITIALIZED (Estado inicial)
        2. CREATED
        3. STARTED
        4. RESUMED
        5. DESTROYED (Estado final)

    Como criar um componente composable lifecycle aware a partir de um dado  Lifecycle.State ?
 */

@Composable
fun ComponentLifecycleAware(
    minActiveState: Lifecycle.State = Lifecycle.State.STARTED,
    onStateActive: suspend () -> Unit = {},
    content: @Composable () -> Unit = {}
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    LaunchedEffect(lifecycleOwner) {
        lifecycleOwner.lifecycle.repeatOnLifecycle(minActiveState) {
            onStateActive()
        }
    }
    content()
}
