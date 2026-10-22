package com.br.showcasejetpackcompose.ui.examples.input.modifler.clickable

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember

/**
 * Veja a funcao abaixo, que é de onde veio a vontade de estudar sobre InteractionSource
 * e Indication parâmetros da funcao Modifier.clickable
 *
 * @see com.br.showcasejetpackcompose.ui.examples.foundation.menu.floatmenu.OverlayComponent
 *
 Exemplo concreto de personalizacao do parâmetro infication da funcao Modifier clickable.

 - Um exemplo prático e completo no Jetpack Compose consiste em desativar o
 efeito visual padrao (Ripple) e escutar o MutableInteractionSource
 para aplicar uma animacao de escala personalizada (Efeito zoom out ou diminuir o tamanho)
 quando o usuário pressiona o componente
 */

@Composable
fun CustomScaleClickableBox() {
    // Criamos a fonte de interacao persistente
    val interactionSource = remember { MutableInteractionSource() }
    // Observamos se o componente está sendo pressionado no momento
    val isPressed by interactionSource.collectIsPressedAsState()
    // animamos a escala com base no estado de pressao (de 1.0f para 0.92f)
}
