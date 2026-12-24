package com.br.showcasejetpackcompose.feature.indication.presentation.component

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.IndicationNodeFactory
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.node.DelegatableNode
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

/*
    como criar um efeito de indicação totalmente personalizado do zero
    (desenhando formas ou cores customizadas via IndicationNodeFactory) em vez de usar escala ?

    Para criar um efeito visual personalizado usando apis modernas do jetpack Compose, nós não
    usamos mais as antigas interfaces (IndicationInstance e o metodo rememberupdatedInstance())
    que foram descontinuadas.

    A abordagem de alta performance recomendada é utilizar
        - IndicationNodeFactory
            - https://developer.android.com/reference/kotlin/androidx/compose/foundation/IndicationNodeFactory

        Combinado com um Modifier.Node que implemente

        - DrawModifierNode
            - https://developer.android.com/reference/kotlin/androidx/compose/ui/node/DrawModifierNode


        Um exemplo concreto de um efeito chamado "Borda Neon Pulsante". Quando o componente
        é pressionado, ele desenha uma borda colorida personalizada e uma sobreposicao suave com cantos
        arredondados, sem alterar a escala e sem usar o Ripple do material design.

 */

/*
    A fabrica que compose usará para instanciar o efeito
 */
data class NeonBorderIndication(
    val glowColor: Color = Color(0xFF00FFCC),
    val strokeWidthPx: Float = 8f
) : IndicationNodeFactory {

    override fun create(interactionSource: InteractionSource): DelegatableNode {
        return NeonBorderNode(interactionSource, glowColor, strokeWidthPx)
    }
}

/*
    O nó que ecuta o estado reativo de toque e desenha formas personalizadas
 */
class NeonBorderNode(
    private val interactionSource: InteractionSource,
    private val glowColor: Color,
    private val strokeWidthPx: Float,
) : Modifier.Node(), DrawModifierNode {

    /*
        Animatable permite controlar o progresso (.0f, a 1.0f)
        de forma imperativa fora da composicao
     */
    private val animatedProgress = Animatable(0f)

    /*
        Lança uma coroutine quando o nó é adicionado a árvore do Compose
     */

    override fun onAttach() {
        super.onAttach()
        coroutineScope.launch {
            interactionSource.interactions.collectLatest { interaction ->
                when (interaction) {
                    is PressInteraction.Press -> {
                        /*
                            Quando pressionado, anima o progresso ate 1f (fade-in)
                         */
                        animatedProgress.animateTo(1f)
                    }

                    is PressInteraction.Release,
                    is PressInteraction.Cancel -> {
                        /*
                            QUando solto, esmaece de volta para 0f (fade-out)
                         */
                        animatedProgress.animateTo(0f)
                    }
                }
            }
        }
    }

    /*
        Metodo onde o desenho acontece
     */
    override fun ContentDrawScope.draw() {
        drawContent()
        val alpha = animatedProgress.value
        if (alpha > 0f) {
            /*
                Desenha um overlay colorido e semitransparente por cima do componente
             */

            val radius = CornerRadius(24f, 24f)
            drawRoundRect(
                color = glowColor.copy(alpha = alpha * 0.15f),
                cornerRadius = radius
            )

            /*
                Desenha uma borda personalizada estilo Neon acompanhando os cantos
             */
            drawRoundRect(
                color = glowColor.copy(alpha = alpha),
                cornerRadius = radius,
                style = Stroke(width = strokeWidthPx)
            )
        }
    }
}

@Preview(showBackground = true, showSystemUi = false)
@Composable
fun CustomIndicatorScreen() {
    val interactionSource = remember { MutableInteractionSource() }
    val customIndication = remember {
        NeonBorderIndication()
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Box(
            modifier = Modifier
                .size(200.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFF1E1E24))
                /*
                    Vinculamos a nossa IndicationNodeFactory personalizada ao Modifier.clickable
                 */
                .clickable(
                    interactionSource = interactionSource,
                    indication = customIndication
                ) {
                }
                .padding(
                    horizontal = 24.dp,
                    vertical = 16.dp
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Clique aqui",
                color = Color.White
            )
        }
    }
}
