package com.br.showcasejetpackcompose.feature.dialog.presentation.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.br.showcasejetpackcompose.core.designsystem.ShowcaseJetpackComposeTheme

@Composable
fun DialogExample() {
    var basicOpen by remember { mutableStateOf(false) }
    var confirmOpen by remember { mutableStateOf(false) }

    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Button(
            onClick = { basicOpen = true },
            modifier = Modifier.semantics {
                contentDescription = "Mostrar diálogo de alerta simples"
            },
        ) {
            Text("AlertDialog")
        }

        Button(
            onClick = { confirmOpen = true },
            modifier = Modifier.semantics {
                contentDescription = "Mostrar diálogo com confirmação"
            },
        ) {
            Text("Confirmação")
        }

        if (basicOpen) {
            AlertDialog(
                onDismissRequest = { basicOpen = false },
                modifier = Modifier.semantics { contentDescription = "Caixa de diálogo alerta Material 3." },
                title = {
                    Text("Título")
                },
                text = {
                    Text("Texto de apoio explicativo.")
                },
                confirmButton = {
                    TextButton(
                        onClick = { basicOpen = false },
                        modifier = Modifier.semantics {
                            contentDescription = "Dispensar diálogo"
                        },
                    ) { Text("OK") }
                },
            )
        }

        if (confirmOpen) {
            AlertDialog(
                onDismissRequest = { confirmOpen = false },
                title = {
                    Text(
                        text = "Apagar?",
                        modifier = Modifier.semantics {
                            contentDescription = "Confirmar exclusão irreversível"
                        },
                    )
                },
                text = { Text("Esta ação não pode ser desfeita.") },
                dismissButton = {
                    TextButton(
                        onClick = { confirmOpen = false },
                        modifier = Modifier.semantics {
                            contentDescription = "Cancelar e fechar."
                        },
                    ) { Text("Cancelar") }
                },
                confirmButton = {
                    TextButton(
                        onClick = { confirmOpen = false },
                        modifier = Modifier.semantics { contentDescription = "Confirmar ação principal." },
                    ) { Text("Apagar") }
                },
                modifier = Modifier.semantics { contentDescription = "Diálogo duplo: confirmar ou cancelar." },
            )
        }
    }
}

@Preview(showBackground = true, name = "Dialog (closed)")
@Composable
private fun DialogExamplePreview() {
    ShowcaseJetpackComposeTheme(dynamicColor = false) {
        DialogExample()
    }
}
