package com.br.showcasejetpackcompose.feature.fabmenu.presentation.component

import android.content.Context
import android.graphics.drawable.Icon
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Surface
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

/*
    Criar um menu flutuante de float buttons com efeito de expandir e retrair
    em jetpack compose para usar no Scaffold

    https://gemini.google.com/app/19d605338e7f5461
 */

data class FabMenuItem(
    val icon: ImageVector,
    val label: String,
    val onClick: () -> Unit
)

fun Context.showToastMessage(message: String) = Toast.makeText(
    this,
    message,
    Toast.LENGTH_SHORT
).show()

@OptIn(ExperimentalMaterial3Api::class)
@Preview(showBackground = true)
@Composable
fun StatefulExpandableFabMenuScreen() {
    var isMenuExpanded by remember { mutableStateOf(false) }
    val ctx = LocalContext.current
    val menuItems = remember {
        listOf(
            FabMenuItem(
                icon = Icons.Filled.Add,
                label = "Add",
                onClick = {
                    ctx.showToastMessage("Add clicked")
                }
            ),
            FabMenuItem(
                icon = Icons.Filled.Refresh,
                label = "Refresh",
                onClick = {
                    ctx.showToastMessage("Refresh clicked")
                }
            ),
            FabMenuItem(
                icon = Icons.Filled.Remove,
                label = "Remove",
                onClick = {
                    ctx.showToastMessage("Remove clicked")
                }
            )
        )
    }

    Scaffold(
        topBar = {
            /*
                Navigate from top app bar
                https://developer.android.com/develop/ui/compose/components/app-bars-navigate
             */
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
            ExpandableFabMenu(
                expanded = isMenuExpanded,
                onExpandedChange = { isMenuExpanded = it },
                items = menuItems
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            Text(
                text = "Content goes here",
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.align(Alignment.Center)
            )

            BoxOverlay(isVisible = isMenuExpanded, onClick = { isMenuExpanded = false })
        }
    }
}

@Composable
private fun BoxOverlay(isVisible: Boolean, onClick: () -> Unit) {
    AnimatedVisibility(
        visible = isVisible,
        enter = fadeIn(tween(durationMillis = 200)),
        exit = fadeOut(tween(durationMillis = 200))
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.5f))
                .clickable(
                    /**
                     * @see OverlayComponent
                     Se removermos o parâmetro indication, definirmos como null, precisamos
                     indicar um InteractionSource para o modifier.clickable. Remover o indication
                     significa tirar o efeito visual Ripple (Propagacao de onda) do componente,
                     e ai precisamos indicar um InteractionSource personalizado para o componente
                     registrar que ocorreu uma interacao partindo do usuario (cklick, arrasto)

                     - MutableInterationSource:
                     - Funciona como um "livro de registro" que rastreia
                     os estados do componente (se ele esta sendo prssionado,
                     arrastado, focado)
                     */
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) {
                    // Handle overlay click if needed
                    onClick()
                }
        )
    }
}

@Composable
fun ExpandableFabMenu(
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    items: List<FabMenuItem>,
    modifier: Modifier = Modifier
) {
    val animationRotation by animateFloatAsState(
        targetValue = if (expanded) 45f else 0f,
        animationSpec = tween(durationMillis = 250),
        label = "FabRotation"
    )

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        val fadeInAnimationSpec = fadeIn(tween(durationMillis = 200)) +
            expandVertically(expandFrom = Alignment.Bottom) + scaleIn()

        val fadeOutAnimationSpec = fadeOut(tween(durationMillis = 200)) +
            shrinkVertically(shrinkTowards = Alignment.Bottom) + scaleOut()

        AnimatedVisibility(
            visible = expanded,
            enter = fadeInAnimationSpec,
            exit = fadeOutAnimationSpec
        ) {
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(bottom = 4.dp)
            ) {
                items.forEach { item ->
                    FabMenuItemComponent(item) {
                        item.onClick()
                    }
                }
            }
        }

        // Botão flutuante principal
        FloatingActionButton(
            onClick = { onExpandedChange(!expanded) },
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = if (expanded) "Close Menu" else "Open Menu",
                modifier = Modifier.rotate(animationRotation)
            )
        }
    }
}

@Composable
fun FabMenuItemComponent(
    item: FabMenuItem,
    onItemClick: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.testTag("FabMenuItemComponent_${item.label}")
    ) {
        // Rótulo ao lado do mini botao
        Surface(
            shape = RoundedCornerShape(8.dp)
        ) {
            Text(
                text = item.label,
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.padding(
                    horizontal = 8.dp,
                    vertical = 4.dp
                )
            )
        }
        // mini fab
        SmallFloatingActionButton(
            onClick = onItemClick,
            containerColor = MaterialTheme.colorScheme.secondary,
            contentColor = MaterialTheme.colorScheme.onSecondary,
            modifier = Modifier.testTag("SmallFloatingActionButton_${item.label}")
        ) {
            Icon(
                imageVector = item.icon,
                contentDescription = item.label
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ExpandableFabMenuExpanded() {
    MaterialTheme {
        ExpandableFabMenu(
            true,
            onExpandedChange = {},
            items = listOf(
                FabMenuItem(
                    icon = Icons.Filled.Add,
                    label = "Add",
                    onClick = {}
                ),
                FabMenuItem(
                    icon = Icons.Filled.Refresh,
                    label = "Refresh",
                    onClick = {}
                ),
                FabMenuItem(
                    icon = Icons.Filled.Remove,
                    label = "Remove",
                    onClick = {}
                )
            )
        )
    }
}

@Preview(showBackground = true)
@Composable
fun ExpandableFabMenuNonExpanded() {
    MaterialTheme {
        ExpandableFabMenu(
            false,
            onExpandedChange = {},
            items = listOf(
                FabMenuItem(
                    icon = Icons.Filled.Add,
                    label = "Add",
                    onClick = {}
                ),
                FabMenuItem(
                    icon = Icons.Filled.Refresh,
                    label = "Refresh",
                    onClick = {}
                ),
                FabMenuItem(
                    icon = Icons.Filled.Remove,
                    label = "Remove",
                    onClick = {}
                )
            )
        )
    }
}
