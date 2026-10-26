package com.br.showcasejetpackcompose.ui.examples.input.modifler.drawmodifiernode.sonar.particle

import androidx.compose.animation.Animatable
import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.IndicationNodeFactory
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.node.DelegatableNode
import androidx.compose.ui.node.DrawModifierNode
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlin.random.Random

/*
    como adicionar um efeito de partículas/poeira flutuando junto com a onda?

    Para adicionar partículas (ou "poeira") que flutuam e se espalham junto com a onda do sonar,
    precisamos criar uma estrutura de dados simples para cada partícula e
    atualizar suas posições (ângulo, velocidade e opacidade) a cada quadro da animação.


    Como o Jetpack Compose gerencia o ciclo de desenho de forma muito eficiente
    através do DrawModifierNode, podemos gerar uma lista de partículas contendo
     direções aleatórias assim que o usuário pressiona o componente.
 */
private data class SonarParticle(
    val angle: Double, // Ângulo em radianos para a direção da partícula
    val speedModifier: Float, // Velocidade de movimento da partícula para que cada uma tenha velocidade diferente
    val maxDistance: Float, // Distância máxima que a partícula pode percorrer antes de desaparecer
    val size: Float // tamanho do circulo particula
)

data class ParticleSonarIndication(
    val color: Color = Color(0xFFFFEB3B),
    val particleCounter: Int = 40,
) : IndicationNodeFactory {
    override fun create(interactionSource: InteractionSource): DelegatableNode =
        ParticleSonarNode(interactionSource, color, particleCounter)
}

private class ParticleSonarNode(
    private val interactionSource: InteractionSource,
    private val color: Color,
    private val particleCounter: Int
) : Modifier.Node(), DrawModifierNode {

    private val animationProgress = Animatable(0f)
    private val particles = mutableListOf<SonarParticle>()

    override fun onAttach() {
        super.onAttach()
        /**
         * A CoroutineScope that can be used to launch tasks that
         * should run while the node is attached.
         * @see Modifier.Node.coroutineScope
         */
        coroutineScope.launch {
            interactionSource.interactions.collectLatest { interaction ->
                // Quando o usuário pressiona, geramos partículas aleatórias
                if (interaction is androidx.compose.foundation.interaction.PressInteraction.Press) {
                    particles.clear()
                    particles.addAll(generateParticle(particleCounter))
                    animationProgress.snapTo(0f)
                    animationProgress.animateTo(
                        targetValue = 1f,
                        animationSpec = androidx.compose.animation.core.tween(durationMillis = 1000)
                    )
                }
            }
        }
    }

    private fun generateParticle(quantity: Int): List<SonarParticle> = buildList {
        repeat(quantity) {
            add(
                SonarParticle(
                    angle = Random.nextDouble(0.0, 2 * Math.PI), // Ângulo aleatório
                    speedModifier = Random.nextFloat() * .4f + .8f, // Velocidade aleatória
                    maxDistance = Random.nextFloat() * 300f + 100f, // Entre 100 e 400 pixels
                    size = Random.nextFloat() * 6f + 3f, // Tamanho de 3 a 9 pixels
                )
            )
        }
    }

    override fun ContentDrawScope.draw() {
        drawContent()
    }
}
