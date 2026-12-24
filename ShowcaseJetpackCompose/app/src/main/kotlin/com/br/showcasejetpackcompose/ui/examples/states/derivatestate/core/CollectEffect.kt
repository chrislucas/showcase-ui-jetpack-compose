package com.br.showcasejetpackcompose.ui.examples.states.derivatestate.core

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberUpdatedState
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.flow.Flow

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
fun <T> CollectEffect(
    effects: Flow<T>,
    onEffect: suspend (T) -> Unit
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    /*
     * Por que rememberUpdatedState:
     * `onEffect` costuma ser uma lambda criada na recomposição, capturando valores do chamador
     * (navController, snackbarHostState, strings, callbacks...). A cada recomposição chega uma
     * instância nova. O LaunchedEffect abaixo, porém, roda uma vez só por combinação de chaves,
     * e uma lambda capturada diretamente dentro dele ficaria congelada na versão da primeira
     * composição — efeitos posteriores chamariam um callback desatualizado (stale closure).
     *
     * A alternativa óbvia — usar `onEffect` como chave do LaunchedEffect — é pior: como a lambda
     * muda a cada recomposição, a coleta seria cancelada e reiniciada o tempo todo, e um efeito
     * poderia ser consumido do Channel justamente no meio de um reinício e se perder.
     *
     * rememberUpdatedState resolve os dois problemas: guarda a lambda num State que é atualizado
     * a cada recomposição sem reiniciar o efeito. A coleta continua estável (chaves só `effects`
     * e `lifecycleOwner`) e, ao receber um efeito, lê `currentOnEffect.value`, que é sempre a
     * versão mais recente do callback.
     */
    val currentOnEffect = rememberUpdatedState(onEffect)
    LaunchedEffect(effects, lifecycleOwner) {
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            effects.collect { value ->
                // Lê `.value` no momento da entrega (não antes), para pegar o callback mais recente.
                currentOnEffect.value(value)
            }
        }
    }
}
