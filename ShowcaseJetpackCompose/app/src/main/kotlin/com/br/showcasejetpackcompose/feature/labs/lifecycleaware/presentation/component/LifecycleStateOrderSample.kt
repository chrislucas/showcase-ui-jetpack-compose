package com.br.showcasejetpackcompose.feature.labs.lifecycleaware.presentation.component

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.currentStateAsState
import com.br.showcasejetpackcompose.core.designsystem.ShowcaseJetpackComposeTheme

/**
 * A ordem de **comparação** de `Lifecycle.State`, com um caso de uso por estado.
 *
 * DESTROYED é o último no tempo, mas o **menor** na comparação. Por isso `isAtLeast(CREATED)` é falso
 * depois da destruição.
 */
@Composable
fun LifecycleStateOrderSample(modifier: Modifier = Modifier) {
    LifecycleSimulator(modifier = modifier) {
        val current by LocalLifecycleOwner.current.lifecycle.currentStateAsState()
        Lifecycle.State.entries.forEach { state ->
            StateRow(state = state, reached = current.isAtLeast(state))
        }
    }
}

@Composable
private fun StateRow(state: Lifecycle.State, reached: Boolean) {
    Column {
        Text(
            text = "${state.ordinal}. $state · isAtLeast = $reached",
            style = MaterialTheme.typography.titleSmall,
            color = if (reached) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
        )
        Text(state.useCase, style = MaterialTheme.typography.bodyMedium)
        HorizontalDivider()
    }
}

private val Lifecycle.State.useCase: String
    get() = when (this) {
        Lifecycle.State.DESTROYED -> "Liberar de vez: MapView.onDestroy(), arquivos, conexões."
        Lifecycle.State.INITIALIZED -> "O objeto existe, mas onCreate não rodou: registrar o pedido de permissão."
        Lifecycle.State.CREATED -> "Criar e manter o que é caro: o MapView, mesmo com a tela escondida."
        Lifecycle.State.STARTED -> "Tela visível: receber posições do LocationManager e coletar estado."
        Lifecycle.State.RESUMED -> "Primeiro plano: animar a câmera do mapa, usar a câmera do aparelho."
    }

@Preview(showBackground = true)
@Composable
private fun LifecycleStateOrderSamplePreview() {
    ShowcaseJetpackComposeTheme { LifecycleStateOrderSample() }
}
