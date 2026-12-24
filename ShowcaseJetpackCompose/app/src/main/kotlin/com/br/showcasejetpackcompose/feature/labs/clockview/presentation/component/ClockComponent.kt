package com.br.showcasejetpackcompose.feature.labs.clockview.presentation.component

import android.app.Activity
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.compose.currentStateAsState
import androidx.lifecycle.viewmodel.compose.viewModel
import com.br.showcasejetpackcompose.core.designsystem.ShowcaseJetpackComposeTheme
import com.br.showcasejetpackcompose.core.common.ComponentLifecycleAware
import com.br.showcasejetpackcompose.feature.labs.clockview.presentation.viewmodel.ClockViewModel
import com.br.showcasejetpackcompose.feature.labs.clockview.presentation.screen.TranslucidTestActivity

data class UiClock(val currentHour: String)

/*
    - qual a ordem do Lifecycle.State.STARTED
        1. INITIALIZED (Estado inicial)
        2. CREATED
        3. STARTED
        4. RESUMED
        5. DESTROYED (Estado final)

    Como criar um componente composable lifecycle aware a partir de um dado Lifecycle.State?
 */

private fun onClickStartActivity(
    ctx: Context,
    activity: Class<out Activity>
): () -> Unit = {
    ctx.startActivity(Intent(ctx, activity))
}

@Composable
fun SimpleClockComponent(
    modifier: Modifier = Modifier,
    viewModel: ClockViewModel = viewModel(factory = ClockViewModel.FACTORY)
) {
    /**
     * Comportamento da tela utilizando:
     * `viewModel.clockFlow.collectAsStateWithLifecycle(minActiveState = Lifecycle.State.RESUMED)`
     *
     * Ao configurar `RESUMED`, a UI só atualiza quando o usuário está interagindo
     * ativamente com a tela. A coleta para assim que a tela perde o foco de entrada,
     * mesmo que ainda esteja parcialmente visível.
     *
     * ### Passo a passo no ciclo de vida:
     *
     * 1. **Tela abre e ganha foco (`onResume` -> `RESUMED`):**
     *    - **Na tela:** Inicia a coleta do `clockFlow` e atualiza o `Text` a cada segundo.
     *    - **No ViewModel:** Como há um coletor ativo, o `SharingStarted.WhileSubscribed(5000)`
     *      inicia o bloco `flow { ... }` e começa a emitir a hora atual.
     *
     * 2. **Abre um diálogo do sistema, janela flutuante ou Split-Screen (`onPause` -> `STARTED`):**
     *    - **Detalhe crucial:** Mesmo com a tela ainda visível atrás de um diálogo de permissão
     *      ou na tela dividida, o estado cai de `RESUMED` para `STARTED`.
     *    - **Na tela:** Como o estado caiu abaixo de `RESUMED`, a coleta é cancelada
     *      imediatamente e o relógio congela visualmente na hora em que perdeu o foco.
     *    - **No ViewModel:** Após 5 segundos sem coleta, o `WhileSubscribed(5000)` encerra
     *      o loop `while` do relógio para economizar bateria.
     *
     * 3. **Usuário fecha o diálogo e volta a tocar na tela (`onResume` -> `RESUMED`):**
     *    - **Na tela:** A coleta reinicia na hora e o `Text` dá um salto visual direto
     *      para o horário atual correto.
     *    - **No ViewModel:** Se o loop havia parado, ele é reiniciado imediatamente.
     *
     * 4. **Usuário minimiza o app (`onPause` -> `STARTED` -> `onStop` -> `CREATED`):**
     *    - **Na tela:** A coleta já é cancelada logo no `onPause` (antes mesmo da animação
     *      de fechar terminar).
     *    - **No ViewModel:** Após 5 segundos sem assinantes, o `flow` é interrompido e não
     *      consome recursos em segundo plano.
     *
     * 5. **Usuário gira a tela (Recriação da Activity):**
     *    - **Na tela:** A Activity antiga cancela a coleta e a nova reconecta em milissegundos.
     *    - **No ViewModel:** Como o processo leva menos de 5 segundos, o `WhileSubscribed(5000)`
     *      mantém o fluxo vivo sem interromper a contagem.
     *
     * ### Resumo prático:
     * - Use `Lifecycle.State.RESUMED` para telas pesadas (animações complexas, câmera,
     *   alta frequência) que devem pausar sob pop-ups ou tela dividida.
     * - Para um relógio comum que deve continuar rodando no modo tela dividida,
     *   o padrão `Lifecycle.State.STARTED` é o mais indicado.
     */

    val clockState by viewModel.clockFlow.collectAsStateWithLifecycle(
        minActiveState = Lifecycle.State.RESUMED
    )

    val ctx = LocalContext.current
    ClockScreen(
        modifier = modifier,
        uiClock = clockState,
        onClick = onClickStartActivity(ctx, TranslucidTestActivity::class.java)
    )
}

@Composable
fun LifeCycleAwareClockComponent(
    modifier: Modifier = Modifier,
    viewModel: ClockViewModel = viewModel(factory = ClockViewModel.FACTORY)
) {
    /**
     *
     Esse aqui é só um teste, o ideal é usar o collectAsStateWithLifecycle como
     em:
     * @see SimpleClockComponent
     * veja o arquivo  docs/exemplo_view_model_com_state_flow_e_share_in.md
     * Lá temos uma tabela comparativa entre collectAsStateWithLifecycle e o componente lifecycle
     * aware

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
    val ctx = LocalContext.current
    val onClickStartActivity = onClickStartActivity(ctx, TranslucidTestActivity::class.java)
    ComponentLifecycleAware(onStateActive = {
        viewModel.clockFlow.collect { uiClock = it }
    }) {
        ClockScreen(modifier = modifier, uiClock = uiClock, onClick = onClickStartActivity)
    }
}

@Composable
fun ClockScreen(
    modifier: Modifier = Modifier,
    uiClock: UiClock,
    onClick: () -> Unit = {}
) {
    val lifecycleState = LocalLifecycleOwner.current.lifecycle.currentStateAsState().value
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(
            modifier = Modifier.padding(4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Aqui você pode adicionar o fundo do relógio, ponteiros, etc.

            Text(
                text = "Current time: ${uiClock.currentHour}. Lifecycle State: $lifecycleState",
                style = TextStyle(
                    fontSize = 16.sp,
                    lineHeight = 20.sp,
                    lineHeightStyle = LineHeightStyle(
                        alignment = LineHeightStyle.Alignment.Center,
                        trim = LineHeightStyle.Trim.None
                    ),
                    textAlign = TextAlign.Center
                )
            )
            Button(
                onClick = onClick,
                modifier = Modifier.fillMaxWidth(),
                shape = RectangleShape
            ) {
                Text(text = "Click")
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = false)
@Composable
private fun ClockScreenPreview() {
    ShowcaseJetpackComposeTheme {
        ClockScreen(uiClock = UiClock(currentHour = "12:34:56"))
    }
}
