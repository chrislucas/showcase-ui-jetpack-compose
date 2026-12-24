package com.br.showcasejetpackcompose.feature.tooltip.presentation.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.TooltipDefaults
import androidx.compose.material3.rememberTooltipState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.br.showcasejetpackcompose.core.designsystem.ShowcaseJetpackComposeTheme
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TooltipExample() {
    val plainTooltipState = rememberTooltipState(isPersistent = false)
    val richTooltipState = rememberTooltipState(isPersistent = true)
    val scope = rememberCoroutineScope()

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
    ) {
        TooltipBox(
            positionProvider = TooltipDefaults.rememberPlainTooltipPositionProvider(),
            tooltip = {
                Text(
                    "Dica rápida: longo toque também abre esta informação.",
                    modifier = Modifier.semantics { contentDescription = "Área da dica de ferramentas plana." },
                )
            },
            state = plainTooltipState,
            focusable = false,
        ) {
            IconButton(
                onClick = { scope.launch { plainTooltipState.show() } },
                modifier = Modifier.semantics {
                    contentDescription = "Mostrar dica de ferramenta curta sobre o ícone de informação"
                },
            ) {
                Icon(Icons.Default.Info, contentDescription = null)
            }
        }

        Box(
            Modifier
                .fillMaxWidth()
                .padding(top = 24.dp),
            contentAlignment = Alignment.Center,
        ) {
            TooltipBox(
                positionProvider = TooltipDefaults.rememberRichTooltipPositionProvider(),
                tooltip = {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            "Título explicativo",
                            style = androidx.compose.material3.MaterialTheme.typography.titleSmall
                        )
                        Text(
                            "Texto adicional quando precisa mais contexto: leitores de ecrã recebem etiquetas completas através de foco ou gesto contextual.",
                            style = androidx.compose.material3.MaterialTheme.typography.bodySmall,
                        )
                    }
                },
                state = richTooltipState,
            ) {
                androidx.compose.material3.ElevatedButton(
                    onClick = { scope.launch { richTooltipState.show() } },
                    modifier = Modifier.semantics {
                        contentDescription = "Abrir descrição longa com rich tooltip"
                    },
                ) {
                    Text("Rich tooltip (pressione)")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview(showBackground = true, name = "Tooltips")
@Composable
private fun TooltipExamplePreview() {
    ShowcaseJetpackComposeTheme(dynamicColor = false) {
        TooltipExample()
    }
}
