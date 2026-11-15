package com.br.showcasejetpackcompose.ui.examples.states.derivatestate.feature.clockview.presentation.screen

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.br.showcasejetpackcompose.ui.examples.google.snippets.ui.theme.ShowcaseJetpackComposeTheme
import com.br.showcasejetpackcompose.ui.examples.states.derivatestate.core.ComponentLifecycleAware
import com.br.showcasejetpackcompose.ui.examples.states.derivatestate.feature.clockview.presentation.viewmodel.ClockViewModel

data class UiClock(val currentHour: String)

@Composable
fun SimpleClockComponent(
    modifier: Modifier = Modifier,
    viewModel: ClockViewModel = viewModel(factory = ClockViewModel.FACTORY)
) {
    /*

     */
    val clockState by viewModel.clockFlow.collectAsStateWithLifecycle(
        minActiveState = Lifecycle.State.RESUMED
    )
    ClockScreen(modifier = modifier, uiClock = clockState)
}

@Composable
fun LifeCycleAwareClockComponent(
    modifier: Modifier = Modifier,
    viewModel: ClockViewModel = viewModel(factory = ClockViewModel.FACTORY)
) {
    /*
        ### O que acontece em cada etapa do ciclo de vida

     * **1. Tela abre (`onStart` -> `STARTED`):**
     * O `MeuComponenteLifecycleAware` dispara o `repeatOnLifecycle(STARTED)` e inicia o `collect` no `viewModel.clockFlow`.
     * Como agora existe um assinante ativo, o `SharingStarted.WhileSubscribed(5000)` dentro do `ClockViewModel` inicia o bloco `flow { ... }` e começa a emitir a hora a cada 1 segundo.

     * **2. Usuário gira a tela (Recriação da Activity):**
     * O `MeuComponenteLifecycleAware` antigo cancela a coleta, mas o `WhileSubscribed(5000)` segura o loop do ViewModel vivo por 5 segundos.
     * A nova tela recriada chama o `collect` em milissegundos, reaproveitando o fluxo sem interromper o relógio.

     * **3. Usuário minimiza o app (`onStop` -> `CREATED`):**
     * O `MeuComponenteLifecycleAware` cai abaixo de `STARTED` e cancela imediatamente a corrotina do `collect`.
     * Após 5 segundos sem nenhum coletor ativo, o `ClockViewModel` interrompe o `while` automaticamente, economizando CPU e bateria em segundo plano.

     * **4. Usuário volta para o app (`onStart` -> `STARTED`):**
     * O `MeuComponenteLifecycleAware` reinicia o `collect`, que por sua vez acorda o `flow` no `ClockViewModel` e atualiza a tela na hora.

     */
    var uiClock by remember { mutableStateOf(viewModel.clockFlow.value) }
    ComponentLifecycleAware(onStateActive = {
        viewModel.clockFlow.collect { uiClock = it }
    }) {
        ClockScreen(modifier = modifier, uiClock = uiClock)
    }
}

@Composable
fun ClockScreen(modifier: Modifier = Modifier, uiClock: UiClock) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(
            text = "Current time: ${uiClock.currentHour}",
            style = TextStyle(
                fontSize = 16.sp,
                lineHeight = 20.sp,
                lineHeightStyle = LineHeightStyle(
                    alignment = LineHeightStyle.Alignment.Center,
                    trim = LineHeightStyle.Trim.None
                )
            )
        )
    }
}

@Preview(showBackground = true, showSystemUi = false)
@Composable
private fun ClockScreenPreview() {
    ShowcaseJetpackComposeTheme {
        ClockScreen(uiClock = UiClock(currentHour = "12:34:56"))
    }
}
