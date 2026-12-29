package com.br.showcasejetpackcompose.feature.labs.lifecycleaware.presentation.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.br.showcasejetpackcompose.core.common.CollectEffect
import com.br.showcasejetpackcompose.core.designsystem.ShowcaseJetpackComposeTheme
import com.br.showcasejetpackcompose.feature.labs.lifecycleaware.presentation.effect.EffectLabEffect
import com.br.showcasejetpackcompose.feature.labs.lifecycleaware.presentation.event.EffectLabEvent
import com.br.showcasejetpackcompose.feature.labs.lifecycleaware.presentation.state.EffectLabUiState
import com.br.showcasejetpackcompose.feature.labs.lifecycleaware.presentation.viewmodel.EffectLabViewModel

/**
 * O mesmo efeito enviado por `Channel` e por `SharedFlow`, coletado com `CollectEffect`.
 *
 * Escolha CREATED, envie alguns efeitos e volte para RESUMED: só os do `Channel` chegam.
 */
@Composable
fun CollectEffectSample(
    modifier: Modifier = Modifier,
    viewModel: EffectLabViewModel = viewModel { EffectLabViewModel() },
) {
    // Fora do simulador de propósito: a tela continua atualizando enquanto a coleta dos efeitos para.
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LifecycleSimulator(modifier = modifier) {
        CollectEffect(viewModel.channelEffects) { effect ->
            when (effect) {
                is EffectLabEffect.ShowMessage -> viewModel.onEvent(EffectLabEvent.ChannelEffectHandled(effect.id))
            }
        }
        CollectEffect(viewModel.sharedFlowEffects) { effect ->
            when (effect) {
                is EffectLabEffect.ShowMessage -> viewModel.onEvent(EffectLabEvent.SharedFlowEffectHandled(effect.id))
            }
        }
        EffectLabContent(uiState = uiState, onEvent = viewModel::onEvent)
    }
}

@Composable
private fun EffectLabContent(uiState: EffectLabUiState, onEvent: (EffectLabEvent) -> Unit) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(onClick = { onEvent(EffectLabEvent.SendClicked) }) { Text("Enviar efeito") }
        OutlinedButton(onClick = { onEvent(EffectLabEvent.SendLaterClicked) }) { Text("Enviar em 3 s") }
    }
    Text("Enviados: ${uiState.sent}")
    Text("Channel: ${uiState.receivedFromChannel}")
    Text("SharedFlow: ${uiState.receivedFromSharedFlow}")
}

@Preview(showBackground = true)
@Composable
private fun CollectEffectSamplePreview() {
    ShowcaseJetpackComposeTheme {
        LifecycleSimulator {
            EffectLabContent(
                uiState = EffectLabUiState(
                    sent = 2,
                    receivedFromChannel = listOf(1, 2),
                    receivedFromSharedFlow = listOf(2)
                ),
                onEvent = {},
            )
        }
    }
}
