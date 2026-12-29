package com.br.showcasejetpackcompose.feature.labs.lifecycleaware.presentation.component

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.br.showcasejetpackcompose.core.common.ComponentLifecycleAware
import com.br.showcasejetpackcompose.core.designsystem.ShowcaseJetpackComposeTheme
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

/** O mesmo trabalho periódico, com e sem ciclo de vida. Escolha CREATED e compare os contadores. */
@Composable
fun ComponentLifecycleAwareSample(modifier: Modifier = Modifier) {
    LifecycleSimulator(modifier = modifier) { TickCounters() }
}

@Composable
internal fun TickCounters() {
    var unawareTicks by remember { mutableIntStateOf(0) }
    var awareTicks by remember { mutableIntStateOf(0) }
    var starts by remember { mutableIntStateOf(0) }

    // Só depende da composição: continua trabalhando com a tela parada.
    LaunchedEffect(Unit) { tickForever { unawareTicks++ } }

    ComponentLifecycleAware(
        onStateActive = {
            starts++
            tickForever { awareTicks++ }
        },
    ) {
        Text("LaunchedEffect: $unawareTicks")
        Text("ComponentLifecycleAware: $awareTicks")
        Text("Inícios do bloco: $starts")
    }
}

private suspend fun tickForever(onTick: () -> Unit) {
    while (true) {
        delay(TICK)
        onTick()
    }
}

private val TICK = 500.milliseconds

@Preview(showBackground = true)
@Composable
private fun ComponentLifecycleAwareSamplePreview() {
    ShowcaseJetpackComposeTheme { ComponentLifecycleAwareSample() }
}
