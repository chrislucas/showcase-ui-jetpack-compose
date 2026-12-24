package com.br.showcasejetpackcompose.feature.fabmenu.presentation.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/*
    Criar um menu flutuante de float buttons com efeito de expandir e retrair em
    jetpack compose para usar no Scaffold

    https://share.google/aimode/CtEPxWJuQUVGyqKdv
 */

data class FloatingMenuItemModel(
    val icon: ImageVector,
    val label: String,
    val onClick: () -> Unit
)

@OptIn(ExperimentalMaterial3Api::class)
@Preview(showBackground = true)
@Composable
fun StatefulMainScreenExpandableFloatingMenu() {
    var isMenuExpanded by remember { mutableStateOf(false) }
    var showOverlayComponent by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text(text = "Expandable Float menu ") },
                    navigationIcon = {
                        IconButton(onClick = { }) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back"
                            )
                        }
                    }
                )
            },
            floatingActionButton = {
                ExpandableFloatingMenu(
                    isExpanded = isMenuExpanded,
                    items = listOf(
                        FloatingMenuItemModel(
                            icon = Icons.Default.Add,
                            label = "Adicionar",
                            onClick = {}
                        ),
                        FloatingMenuItemModel(
                            icon = Icons.Default.Remove,
                            label = "Remover",
                            onClick = {}
                        )
                    ),
                    onToggleMenu = {
                        isMenuExpanded = !isMenuExpanded
                        showOverlayComponent = isMenuExpanded && !showOverlayComponent
                    },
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
            visible = showOverlayComponent,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            OverlayComponent(textContentOverlay = "Overlay Content") {
                showOverlayComponent = !showOverlayComponent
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
                color = Color.Black.copy(alpha = 0.6f)
            )
            .clickable(
                /*
                    O que significa esses 2 argumentos na função clickable?
                        - indication = null
                        - interactionSource = remember {MutableInteractionSource()},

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
internal fun ExpandableFloatingMenu(
    isExpanded: Boolean,
    onToggleMenu: () -> Unit,
    items: List<FloatingMenuItemModel>,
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

    Column(
        modifier = modifier.padding(16.dp),
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        val finiteAnimationSpec: FiniteAnimationSpec<Float> = tween(durationMillis = 200)
        val enterAnimation = fadeIn(animationSpec = finiteAnimationSpec) + expandVertically(
            expandFrom = Alignment.Bottom
        ) + scaleIn()

        val exitAnimation = fadeOut(animationSpec = finiteAnimationSpec) + shrinkVertically(
            shrinkTowards = Alignment.Bottom
        ) + scaleOut()

        AnimatedVisibility(
            isExpanded,
            enter = enterAnimation,
            exit = exitAnimation
        ) {
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items.forEach { item ->
                    FloatingMenuItem(
                        label = item.label,
                        icon = item.icon,
                        onClick = item.onClick
                    )
                }
            }
        }

        FloatingActionButton(onClick = onToggleMenu) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = "Toggle Menu",
                modifier = Modifier.rotate(rotationAngles)
            )
        }
    }
}

class MenuExpandedStateProvider : PreviewParameterProvider<Boolean> {
    override val values = sequenceOf(true, false)
}

@Preview(showBackground = true)
@Composable
private fun ExpandableFloatingMenuPreview(
    @PreviewParameter(provider = MenuExpandedStateProvider::class) isExpanded: Boolean
) {
    MaterialTheme {
        ExpandableFloatingMenu(
            isExpanded = isExpanded,
            items = listOf(
                FloatingMenuItemModel(
                    icon = Icons.Default.Add,
                    label = "Adicionar",
                    onClick = {}
                ),
                FloatingMenuItemModel(
                    icon = Icons.Default.Remove,
                    label = "Remover",
                    onClick = {}
                )
            ),
            onToggleMenu = {},
        )
    }
}

@Composable
fun FloatingMenuItem(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = label,
            style = TextStyle(
                fontSize = 14.sp,
                fontStyle = FontStyle.Italic,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace
            )
        )

        SmallFloatingActionButton(onClick = onClick) {
            Icon(
                imageVector = icon,
                contentDescription = label
            )
        }
    }
}
