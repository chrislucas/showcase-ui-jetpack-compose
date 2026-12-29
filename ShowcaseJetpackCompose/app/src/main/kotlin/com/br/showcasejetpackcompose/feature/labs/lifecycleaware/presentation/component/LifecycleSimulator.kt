package com.br.showcasejetpackcompose.feature.labs.lifecycleaware.presentation.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.currentStateAsState
import androidx.lifecycle.compose.rememberLifecycleOwner

private val activeStates = listOf(Lifecycle.State.CREATED, Lifecycle.State.STARTED, Lifecycle.State.RESUMED)

/**
 * Dá a [content] um `LifecycleOwner` filho, limitado ao estado escolhido nos botões.
 *
 * O filho nunca passa do estado da tela real: mandar o app para segundo plano também o derruba.
 */
@Composable
internal fun LifecycleSimulator(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    var maxState by rememberSaveable { mutableStateOf(Lifecycle.State.RESUMED) }
    val owner = rememberLifecycleOwner(maxLifecycle = maxState)
    val currentState by owner.lifecycle.currentStateAsState()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        StateSelector(label = "Limite do ciclo de vida", selected = maxState, onSelect = { maxState = it })
        Text("Estado atual: $currentState", style = MaterialTheme.typography.titleMedium)
        CompositionLocalProvider(LocalLifecycleOwner provides owner, content = content)
    }
}

@Composable
internal fun StateSelector(
    label: String,
    selected: Lifecycle.State,
    onSelect: (Lifecycle.State) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        Text(label, style = MaterialTheme.typography.labelLarge)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            activeStates.forEach { state ->
                FilterChip(
                    selected = state == selected,
                    onClick = { onSelect(state) },
                    label = { Text(state.name) },
                )
            }
        }
    }
}
