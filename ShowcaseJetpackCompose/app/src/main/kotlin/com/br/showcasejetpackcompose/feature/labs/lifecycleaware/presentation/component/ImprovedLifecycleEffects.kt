package com.br.showcasejetpackcompose.feature.labs.lifecycleaware.presentation.component

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

/**
 * Versão melhorada de [com.br.showcasejetpackcompose.core.common.ComponentLifecycleAware].
 *
 * O que muda em relação à original:
 * - [minActiveState] é chave: trocar o estado mínimo reinicia o efeito;
 * - [block] é lido por `rememberUpdatedState`: cada (re)início usa a lambda mais recente;
 * - [key] permite reiniciar o trabalho quando a entrada dele muda (um id, um filtro);
 * - `INITIALIZED` e `DESTROYED` são recusados com mensagem clara;
 * - não recebe `content`: é um efeito, não um contêiner, e por isso não emite UI.
 *
 * Uma lambda nova, sozinha, não reinicia um [block] que já está rodando. Se a mudança precisa valer
 * na hora, passe o valor em [key].
 */
@Composable
fun LifecycleAwareEffect(
    key: Any? = Unit,
    minActiveState: Lifecycle.State = Lifecycle.State.STARTED,
    block: suspend CoroutineScope.() -> Unit,
) {
    requireActiveState(minActiveState)
    val lifecycleOwner = LocalLifecycleOwner.current
    val currentBlock by rememberUpdatedState(block)
    LaunchedEffect(key, lifecycleOwner, minActiveState) {
        lifecycleOwner.lifecycle.repeatOnLifecycle(minActiveState) { currentBlock() }
    }
}

/**
 * Versão melhorada de [com.br.showcasejetpackcompose.core.common.CollectEffect].
 *
 * O que muda em relação à original:
 * - [minActiveState] é parâmetro (a original fixa `STARTED`) e chave;
 * - a coleta roda em `Dispatchers.Main.immediate`. O `repeatOnLifecycle` lança o bloco no contexto de
 *   quem chamou, aqui o dispatcher do Compose, que agenda a retomada. Entre o `Channel` entregar o item
 *   e a corrotina retomar, um `onStop` cancela a coleta e o item se perde. Com `immediate`, um envio
 *   feito na main thread é tratado na hora.
 *
 * Isso reduz a janela de perda, mas não a elimina: efeito que não pode se perder deve ser estado.
 */
@Composable
fun <T> LifecycleAwareCollectEffect(
    effects: Flow<T>,
    minActiveState: Lifecycle.State = Lifecycle.State.STARTED,
    onEffect: suspend (T) -> Unit,
) {
    val currentOnEffect by rememberUpdatedState(onEffect)
    LifecycleAwareEffect(key = effects, minActiveState = minActiveState) {
        withContext(Dispatchers.Main.immediate) {
            effects.collect { currentOnEffect(it) }
        }
    }
}

private fun requireActiveState(state: Lifecycle.State) {
    require(state.isAtLeast(Lifecycle.State.CREATED)) {
        "minActiveState deve ser CREATED, STARTED ou RESUMED, mas foi $state."
    }
}
