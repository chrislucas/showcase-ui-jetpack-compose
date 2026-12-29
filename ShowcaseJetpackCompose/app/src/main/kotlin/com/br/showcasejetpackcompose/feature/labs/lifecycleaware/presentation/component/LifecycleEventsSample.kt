package com.br.showcasejetpackcompose.feature.labs.lifecycleaware.presentation.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.currentStateAsState
import com.br.showcasejetpackcompose.core.designsystem.ShowcaseJetpackComposeTheme

/**
 * O ciclo de vida **real** da tela, sem simulador: o estado atual e os eventos recebidos.
 *
 * Um observador novo recebe os eventos que o levam até o estado atual. Por isso a lista já começa com
 * ON_CREATE, ON_START e ON_RESUME, mesmo que a tela tenha sido aberta antes.
 */
@Composable
fun LifecycleEventsSample(modifier: Modifier = Modifier) {
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val currentState by lifecycle.currentStateAsState()
    val events = remember(lifecycle) { mutableStateListOf<String>() }

    DisposableEffect(lifecycle) {
        val observer = LifecycleEventObserver { _, event -> events += "$event → ${event.targetState}" }
        lifecycle.addObserver(observer)
        onDispose { lifecycle.removeObserver(observer) }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text("Estado atual: $currentState", style = MaterialTheme.typography.titleMedium)
        Text("Vá para a tela inicial do aparelho e volte: a lista mostra o caminho.")
        events.forEachIndexed { index, event -> Text("${index + 1}. $event") }
    }
}

@Preview(showBackground = true)
@Composable
private fun LifecycleEventsSamplePreview() {
    ShowcaseJetpackComposeTheme { LifecycleEventsSample() }
}
