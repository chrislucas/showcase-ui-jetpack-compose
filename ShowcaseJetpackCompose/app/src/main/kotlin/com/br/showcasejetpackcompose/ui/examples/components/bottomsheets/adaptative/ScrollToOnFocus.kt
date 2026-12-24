package com.br.showcasejetpackcompose.ui.examples.components.bottomsheets.adaptative

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed

/*
    como gerenciar o foco do teclado para que a tela role automaticamente
    para o campo correto quando o aparelho estiver deitado?

    https://share.google/aimode/DVApKE9o0dVSWhFuB
 */

@OptIn(ExperimentalFoundationApi::class)
fun Modifier.scrollToOnFocus(): Modifier = composed {
    this
}
