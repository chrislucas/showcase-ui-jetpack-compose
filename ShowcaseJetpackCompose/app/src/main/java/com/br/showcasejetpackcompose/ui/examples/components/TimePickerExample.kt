package com.br.showcasejetpackcompose.ui.examples.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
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
import com.br.showcasejetpackcompose.ui.theme.ShowcaseJetpackComposeTheme
import java.time.LocalTime

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimePickerExample() {
    var showDialog by remember { mutableStateOf(false) }
    val now = LocalTime.now()
    val state = rememberTimePickerState(initialHour = now.hour, initialMinute = now.minute, is24Hour = true)

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.padding(8.dp),
    ) {
        Button(
            onClick = { showDialog = true },
            modifier = Modifier.semantics {
                contentDescription = "Abrir diálogo escolha de hora"
            },
        ) {
            Text(
                "Escolher hora (${state.hour.toString().padStart(2, '0')}:${state.minute.toString().padStart(2, '0')})"
            )
        }

        if (showDialog) {
            AlertDialog(
                onDismissRequest = { showDialog = false },
                modifier = Modifier.semantics { contentDescription = "Diálogo de escolha de hora Material 3" },
                title = {
                    Text("Hora prevista")
                },
                text = {
                    TimePicker(
                        state = state,
                        modifier = Modifier.semantics {
                            contentDescription =
                                "Controlo de relógio: ${state.hour} horas, ${state.minute} minutos."
                        },
                    )
                },
                confirmButton = {
                    TextButton(
                        onClick = { showDialog = false },
                        modifier = Modifier.semantics { contentDescription = "Confirmar hora" },
                    ) { Text("OK") }
                },
                dismissButton = {
                    TextButton(
                        onClick = { showDialog = false },
                        modifier = Modifier.semantics { contentDescription = "Cancelar escolha de hora" },
                    ) { Text("Cancelar") }
                },
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview(showBackground = true, name = "Time picker")
@Composable
private fun TimePickerExamplePreview() {
    ShowcaseJetpackComposeTheme(dynamicColor = false) {
        TimePickerExample()
    }
}
