package com.br.showcasejetpackcompose.feature.labs.sonarindication.presentation.component

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.IndicationNodeFactory
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.node.DelegatableNode
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

data class SonarIndication(
    val color: Color = Color(0xFF00FFCC),
    val maxRadiusPx: Float = 500f
) : IndicationNodeFactory {
    override fun create(interactionSource: InteractionSource): DelegatableNode {
        return SonarNode(interactionSource, color, maxRadiusPx)
    }
}

private class SonarNode(
    private val interactionSource: InteractionSource,
    private val color: Color,
    private val maxRadiusPx: Float
) : Modifier.Node(), DrawModifierNode {
    // Controla o progresso da expansão (0f a 1f)
    private val animationProgress = Animatable(0f)

    // Armazena onde o usuário tocou na tela
    private var tapOffset: Offset = Offset.Zero

    override fun onAttach() {
        super.onAttach()
        coroutineScope.launch {
            interactionSource.interactions.collectLatest { interaction ->
                when (interaction) {
                    is PressInteraction.Press -> {
                        // Captura a coordenada exata do clique
                        tapOffset = interaction.pressPosition
                        // reinicia a animação para o início
                        animationProgress.snapTo(0f)
                        /*
                            Dispara o efeito de expansão linear (estilo sonar)
                         */
                        animationProgress.animateTo(
                            1f,
                            animationSpec = tween(durationMillis = 600, easing = LinearEasing)
                        )
                    }

                    is PressInteraction.Release, is PressInteraction.Cancel -> {
                        /*
                             Opcional: Garante que a animação termine de expandir
                             suavemente se o usuário soltar rápido
                         */
                        if (animationProgress.value < 1f) {
                            animationProgress.animateTo(
                                1f,
                                animationSpec = tween(durationMillis = 300, easing = LinearEasing)
                            )
                        }
                        // reinicia para sumir com o sonar
                        animationProgress.snapTo(0f)
                    }
                }
            }
        }
    }

    override fun ContentDrawScope.draw() {
        // Desenha o conteúdo original primeiro
        drawContent()
        val progression = animationProgress.value
        if (progression > 0f && progression < 1f) {
            // aumenta gradativamente o raio em relacao ao progresso da animacao
            val currentRadius = progression * maxRadiusPx
            val alpha = 1f - progression // Desaparece gradualmente
            // Efeito Sonar 1: A linha fina da onda externa (estilo radar)
            drawCircle(
                color = color.copy(alpha = alpha),
                radius = currentRadius,
                center = tapOffset,
                style = Stroke(width = 4f) // linha do sonar
            )

            /*
    Efeito 2
    Uma segunda onda menor e atrasada para dar profundidade
             */

            if (progression > 0.3f) {
                val delayedProgress = (progression - 0.2f) / 0.8f // normaliza para 0 a 1
                val currentRadius = delayedProgress * maxRadiusPx * 0.8f // menor raio
                val alpha = 1f - delayedProgress
                drawCircle(
                    color = color.copy(alpha = alpha * 0.6f), // mais transparente
                    radius = currentRadius,
                    center = tapOffset,
                    style = Stroke(width = 2f) // linha mais fina
                )
            }

            /*
                Efeito 3
                Um preenchimento solido bem suave expandido no centro
             */
            drawCircle(
                color = color.copy(alpha * .1f), // color.copy(alpha = 0.1f * (1f - progression)),
                radius = currentRadius, // progression * maxRadiusPx * 0.5f,
                center = tapOffset
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun SonarButtonScreen() {
    val interactionSource = remember { MutableInteractionSource() }
    val sonarIndication = remember {
        SonarIndication(
            color = Color(0xFF00FFCC),
            maxRadiusPx = 300f
        )
    }
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Box(
            modifier = Modifier
                .size(150.dp)
                .clip(CircleShape)
                .background(Color(0xFF1E1E24))
                .clickable(
                    interactionSource = interactionSource,
                    indication = sonarIndication
                ) {
                    // Ação a ser executada quando o botão é clicado
                },
            contentAlignment = Alignment.Center
        ) {
            Text(text = "Clicked!", color = Color.White)
        }
    }
}
