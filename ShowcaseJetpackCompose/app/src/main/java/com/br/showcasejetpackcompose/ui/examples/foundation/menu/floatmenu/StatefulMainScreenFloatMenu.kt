package com.br.showcasejetpackcompose.ui.examples.foundation.menu.floatmenu

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp

/*
    Criar um menu flutuante de float buttons com efeito de expandir e retrair em
    jetpack compose para usar no Scaffold

    https://gemini.google.com/app/19d605338e7f5461
 */

@OptIn(ExperimentalMaterial3Api::class)
@Preview(showBackground = true)
@Composable
fun StatefulMainScreenFloatMenu() {
    var isMenuExpanded by remember { mutableStateOf(false) }
    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            topBar = {
                TopAppBar(title = { Text(text = "Float menu Expandable") })
            },
            floatingActionButton = {
                FloatMenuComponent(
                    isExpanded = isMenuExpanded,
                    onToggleMenu = { isMenuExpanded = !isMenuExpanded },
                    onDismiss = { isMenuExpanded = false }
                )
            }
        ) { paddingValues ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Main Screen Content",
                    style = TextStyle(
                        fontSize = 23.sp,
                        fontStyle = FontStyle.Italic,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                )
            }
        }

        AnimatedVisibility(
            visible = isMenuExpanded,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            OverlayComponent(textContentOverlay = "Overlay Content") {
                isMenuExpanded = false
            }
        }
    }
}

@Composable
internal fun OverlayComponent(
    textContentOverlay: String = "",
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                color = Color.Black.copy(alpha = 0.5f)
            )
            .clickable(
                /*
                    Os 2 argumentos abaixo servem para remover o efeito de ripple (onda) do clique
                    e silenciar interações visuais no componente, no caso um Box Overlay
                    (Fundo escuro de bloqueio de tela)
                     indication = null:
                        - Responsavel por desenhar o efeito visual do clique (efeito Ripple).
                        ao passar null dizemos explicitamente ao Compose: Não desenhe nenhuma
                        animacao quando este componente for tocado

                    interactionSource:
                        - O Modifier clickckable obriga a passar um fluxo de
                        eventos de interacao (InteractionSource) caso queiramos PERSONALIZAR
                        OU REMOVER o parâmetro indication.

                        - MutableInterationSource:
                            - Funciona como um "livro de registro" que rastreia
                            os estados do componente (se ele esta sendo prssionado,
                            arrastado, focado)

                            - usamos o remember para que esse registro nao seja resetado
                            a cada vez que a tela precisar ser recomposta

                 */
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
    ) {
        if (textContentOverlay.isNotEmpty()) {
            Text(
                text = textContentOverlay,
                style = TextStyle(
                    fontSize = 12.sp,
                    fontStyle = FontStyle.Italic,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
            )
        }
    }
}

@Composable
fun FloatMenuComponent(
    isExpanded: Boolean,
    onToggleMenu: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val rotationAngles by animateFloatAsState(
        targetValue = if (isExpanded) 45f else 0f,
        /*
           Label
            - o atributo label serve como uma ferramenta de
            diagnostico e debug
            - as principais razoes dele existir
                - Inspecao no Android Studio (Animation Preview)
                Quando usamos o animation Preview no AS para inspecionar um componente
                que contém animacoes, essa ferramenta abre um painel
                com uma linha do tempo, permitindo o controle da animacao
                (oause, play, desaceleracao e analise dos gráficos de transicao
                de animacao)

                https://developer.android.com/develop/ui/compose/tooling/animation-preview?hl=pt-br

                Sem a label, o AS mostrará nomes genéricos e confusos
                como FloatAnimation, ou AnimateAsState, se tivermos
                muitas animacoes na mesma tela, será indistinguivel
                de qual animacao o AS está se referindo.

                - Ferramentas de Profilling e Logs (Análise de performance)
                    Caso a app apresente traveaento ou perda de frames
                    (jank) durante uma transição, podemos usar o Android Profiler
                    para rastrear o que está oesado.
                    A label ajuda a identificar os logs do sistema e nos
                    rastros de execucao (stack trace) qual animacao
                    estava rodando naquele ms especifico
         */
        label = "rotationAngleMainFloatButton"
    )
}

@Composable
fun SecondaryFabItem(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
}
