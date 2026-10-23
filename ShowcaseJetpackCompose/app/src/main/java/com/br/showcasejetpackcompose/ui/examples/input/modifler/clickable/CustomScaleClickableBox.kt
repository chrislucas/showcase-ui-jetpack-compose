package com.br.showcasejetpackcompose.ui.examples.input.modifler.clickable

import android.util.Log
import android.widget.Toast
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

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

@Preview(showBackground = true, showSystemUi = false)
@Composable
fun CustomScaleClickableBox() {
    // Criamos a fonte de interacao persistente
    val interactionSource = remember { MutableInteractionSource() }
    // Observamos se o componente está sendo pressionado no momento
    val isPressed by interactionSource.collectIsPressedAsState()
    // animamos a escala com base no estado de pressao (de 1.0f para 0.92f)
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.92f else 1.0f,
        animationSpec = tween(durationMillis = 100)
    )

    /*
        - MutableInteractionSource():
            - Registra os evenots de toque
                - PressInteraction.Press, PressInteraction.Release
        - collectIsPressedAsState()
            - Converte esse fluxo reativo do InteractionSource em um estado booleano
                - true quando pressionado
                - false caso contrário
        - animateFloatAsState()
            - Suaviza a transicao numerica da escala quando
             o usuario aperta ou solta o dedo
         - indication = null
            - Anula completamente o efeito visual automatico do material design (Ripple effect),
            permitindo que a sua animacao de escala seja o único feedback visual
     */

    val coroutineScope = rememberCoroutineScope()
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Box(
            modifier = Modifier
                .size(150.dp)
                .scale(scale)
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xFF8350CC))
                .clickable(
                    interactionSource = interactionSource,
                    indication = null // Desativamos o efeito visual padrão (Ripple)
                ) {
                    // Ação a ser executada quando o componente é clicado
                    coroutineScope.launch {
                        interactionSource.interactions.collect { interaction ->
                            val action = when (interaction) {
                                is PressInteraction.Press -> {
                                    // O componente foi pressionado
                                    "Pressed"
                                }

                                is PressInteraction.Release -> {
                                    // O componente foi liberado
                                    "Released"
                                }

                                is PressInteraction.Cancel -> {
                                    // A interação foi cancelada
                                    "Cancelled"
                                }

                                else -> {
                                    "Unknown interaction"
                                }
                            }
                           Log.i("CustomScaleClickableBox", "Interaction: $action")
                        }
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            // Conteúdo do Box
            Text(
                if (isPressed) "Pressionado" else "Não pressionado",
                style = TextStyle(
                    color = Color.White,
                    fontSize = 20.sp,
                    textAlign = TextAlign.Center
                )
            )
        }
    }
}
