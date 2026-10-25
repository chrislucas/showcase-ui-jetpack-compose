package com.br.showcasejetpackcompose.ui.examples.input.modifler.drawmodifiernode.screensonar.v1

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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.node.DelegatableNode
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kotlin.math.hypot
import kotlin.math.max
import kotlinx.coroutines.launch

/*
    como fazer o sonar mudar de cor dependendo da força e se propagar para tela inteira,
    partindo do centro do componente clicado ?

        Para propagar o sonar pela tela inteira a partir do centro do componente, (independente
    de onde tocamos nele), e alterar a cor dinamicamente com
    base na "força" (podemos interpretar de duas formas: pressao fisica da tela se o HW suportar
    ou o tempo de retenção/duração do clique)

    O Jetpack compose expões pressao do toque pelo campo pressure dentro do evento Press.
    Juntando isso ao cálculo dinâmico  das dimensoes da tela, conseguimos o efeito desejado
 */


/*
    Farica que recebe as paletas de cores para transicao baseada na forca
 */

data class MultiColorSonarIndication(
    val colorPalette: List<Color> = listOf(
        Color(0xFF107DF1),
        Color(0xFF268AF2),
        Color(0xFF3C96F3),
        Color(0xFF52A3F4),
        Color(0xFF68B0F5),
        Color(0xFF7EBCF6),
        Color(0xFF3B96F4),
        Color(0xFF66AEF6),
        Color(0xFF91C6F9),
        Color(0xFFBCDEFB),
        Color(0xFFE7F3FE),
    ),
    val pressureProvider: () -> Float
) : IndicationNodeFactory {
    override fun create(interactionSource: InteractionSource): DelegatableNode {
        return MultiColorScreenSonarNode(interactionSource, colorPalette, pressureProvider)
    }
}

/*
    Nó que calcula o centro do componente e gerencia
    a cor baseada na pressão
 */
private class MultiColorScreenSonarNode(
    private val interactionSource: InteractionSource,
    private val colorPalette: List<Color>,
    val pressureProvider: () -> Float
) : Modifier.Node(), DrawModifierNode {

    private val expansionProgress = Animatable(0f)
    private var capturedPressure = .5f
    private var tapOffset: Offset = Offset.Zero

    override fun onAttach() {
        super.onAttach()
        coroutineScope.launch {
            interactionSource.interactions.collect { interaction ->
                when (interaction) {
                    is PressInteraction.Press -> {
                        tapOffset = interaction.pressPosition
                        /*
                            captura a pressao do toque, caso o hardware nao
                            suporte, o padrao do Android é 1.0f
                            Tambem tratamos possíveis flutuações limitando entre 0.1 e 1,
                         */
                        capturedPressure = pressureProvider().coerceIn(0.1f, 1f)
                        expansionProgress.run {
                            /*
                                snapTo(0f): define o valor da animação INSTANTANEAMENTE
                                para 0, sem transição/interpolação. É uma função suspensa
                                (suspend), mas retorna de imediato pois não anima nada.
                                Usamos aqui para "resetar" o progresso ao início toda vez
                                que um novo toque começa, garantindo que o sonar sempre
                                parta do zero (centro) mesmo que uma animação anterior
                                ainda estivesse em andamento. snapTo também cancela
                                qualquer animação em curso no mesmo Animatable.
                             */
                            snapTo(0f)
                            /*
                                animateTo(1f): anima o valor de 0 até 1 de forma
                                INTERPOLADA ao longo do tempo, suspendendo a coroutine
                                até a animação terminar (ou ser interrompida por outra
                                chamada no mesmo Animatable). Aqui conduz o progresso do
                                sonar do centro (0) até a borda da tela (1) usando um
                                tween linear de 1000ms. Como é suspensa, o fluxo só
                                continua após o fim da propagação.
                             */
                            animateTo(
                                targetValue = 1f,
                                animationSpec = tween(
                                    durationMillis = 800,
                                    easing = LinearEasing
                                )
                            )
                        }
                    }

                    is PressInteraction.Release,
                    is PressInteraction.Cancel -> {
                        /*
                            Ao soltar ou cancelar o toque: se a propagação ainda não
                            chegou ao fim (value < 1f), usamos animateTo para
                            COMPLETAR suavemente o restante da animação até 1f,
                            porém num tempo mais curto (300ms). Isso evita um corte
                            abrupto, dando a sensação de que a onda terminou de se
                            propagar naturalmente após o usuário soltar.
                         */
                        if (expansionProgress.value < 1f) {
                            expansionProgress.animateTo(
                                targetValue = 1f,
                                animationSpec = tween(durationMillis = 300)
                            )
                        }
                        /*
                            snapTo(0f): depois que a onda completou, reposicionamos o
                            progresso de volta ao início INSTANTANEAMENTE (sem animação),
                            deixando o nó pronto para o próximo toque. Como é imediato,
                            o usuário não vê nenhuma transição ao resetar.
                         */
                        expansionProgress.snapTo(0f)
                    }
                }
            }
        }
    }

    /*
        funcao para interpolar entre multiplos elementos de uma lista de cores
     */
    private fun getInterpolatedColor(value: Float, palette: List<Color>): Color {
        if (palette.isEmpty()) return Color.Transparent
        if (palette.size == 1 || value <= 0f) return palette[0]
        if (value >= 1f) return palette.last()

        val segmentCount = palette.size - 1
        val scaledValue = value * segmentCount
        val startIndex = scaledValue.toInt()
        val endIndex = (startIndex + 1).coerceAtMost(segmentCount)

        val localProgress = scaledValue - startIndex
        val startColor = palette[startIndex]
        val endColor = palette[endIndex]

        /*
             return lerp(startColor, endColor, localProgress)/
         */


        /*
            LERP MANUAL (interpolação linear componente a componente)

            Para cada canal (red, green, blue, alpha) aplicamos a fórmula clássica
            do lerp:
                resultado = início + (fim - início) * t
            onde t (localProgress) vai de 0 a 1. Com t = 0 obtemos exatamente a
            startColor; com t = 1, a endColor; valores intermediários produzem a
            mistura proporcional. Fazemos isso canal por canal e remontamos a Color.

            DIFERENÇA PARA androidx.compose.ui.graphics.lerp(start, stop, fraction):

            1) Espaço de cor: este lerp manual interpola DIRETO no espaço sRGB
               (nos valores de componente já gamma-encoded, 0..1 do objeto Color).
               Já a função lerp do pacote graphics converte as cores para um espaço
               LINEAR (e lida com o color space de cada Color via connect/convert)
               antes de interpolar, resultando numa transição percebida como mais
               correta/suave, especialmente entre cores muito distintas. Ou seja,
               para as mesmas entradas os resultados NÃO são necessariamente iguais.

            2) Color space: o lerp oficial respeita e converte entre diferentes
               ColorSpaces das cores de entrada; o manual assume implicitamente que
               ambas estão no mesmo espaço (sRGB) e ignora conversões.

            3) Robustez/semântica: o lerp oficial é testado, trata os color spaces
               e é a forma idiomática no Compose. O manual é didático e mostra o que
               acontece "por baixo", mas é mais propenso a resultados visualmente
               diferentes e a erros caso as cores estejam em espaços distintos.

            Resumo: funcionalmente ambos "misturam" duas cores por um fator t, mas o
            lerp do androidx.compose.ui.graphics faz a interpolação em espaço linear
            e com tratamento de color space, enquanto este faz uma média aritmética
            simples dos componentes em sRGB.
         */
        return Color(
            red = startColor.red + (endColor.red - startColor.red) * localProgress,
            green = startColor.green + (endColor.green - startColor.green) * localProgress,
            blue = startColor.blue + (endColor.blue - startColor.blue) * localProgress,
            alpha = startColor.alpha + (endColor.alpha - startColor.alpha) * localProgress
        )
    }

    override fun ContentDrawScope.draw() {
        drawContent()
        val progress = expansionProgress.value
        if (progress > 0f && progress < 1f) {
            // Cálculo para cobrir a tela inteira a partir do ponto tocado
            val maxHorizontal = max(tapOffset.x, size.width - tapOffset.x)
            val maxVertical = max(tapOffset.y, size.height - tapOffset.y)
            val maxRadiusPx = hypot(maxHorizontal, maxVertical) * 1.2f

            val currentRadius = maxRadiusPx * progress
            val alpha = 1f - progress

            // Busca a cor correspondente na paleta baseado no valor capturado
            val baseColor = getInterpolatedColor(capturedPressure, colorPalette)

            // Aplica o fade-out natural da onda por cima da cor selecionada da paleta
            val finalColor = baseColor.copy(alpha = alpha)

            drawCircle(
                color = finalColor.copy(alpha = alpha * 0.8f),
                radius = currentRadius,
                center = tapOffset,
                style = Stroke(width = 6f)
            )

            drawCircle(
                color = finalColor.copy(alpha = alpha * 0.15f),
                radius = currentRadius,
                center = tapOffset
            )
        }
    }
}

@Preview(showBackground = true, showSystemUi = false)
@Composable
fun MultiColorSonarScreen() {
    val interactionSource = remember { MutableInteractionSource() }
    var liveInputStrength by remember { mutableFloatStateOf(0.0f) }

    // A sua lista de cores original fornecida
    val colorPalette = remember {
        listOf(
            Color(0xFF107DF1), Color(0xFF268AF2), Color(0xFF3C96F3), Color(0xFF52A3F4),
            Color(0xFF68B0F5), Color(0xFF7EBCF6), Color(0xFF3B96F4), Color(0xFF66AEF6),
            Color(0xFF91C6F9), Color(0xFFBCDEFB), Color(0xFFE7F3FE)
        )
    }

    // Instancia o Sonar passando a paleta
    val multiColorSonar = remember(colorPalette) {
        MultiColorSonarIndication(
            colorPalette = colorPalette,
            pressureProvider = { liveInputStrength }
        )
    }

    Box(
        modifier = Modifier.fillMaxSize().background(Color(0xFF070B12)),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(120.dp)
                .background(Color(0xFF161B22), shape = CircleShape)
                .pointerInput(Unit) {
                    awaitPointerEventScope {
                        while (true) {
                            val event = awaitPointerEvent()
                            val pointerChange = event.changes.firstOrNull()
                            if (pointerChange != null) {
                                // Lê o valor (Exemplo utilizando pressão do hardware)
                                liveInputStrength = pointerChange.pressure
                            }
                        }
                    }
                }
                .clickable(
                    interactionSource = interactionSource,
                    indication = multiColorSonar,
                    onClick = {}
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(text = "PULSAR", color = Color.White)
        }
    }
}