package com.br.showcasejetpackcompose.feature.timepicker.presentation.component

import android.os.Build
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
import com.br.showcasejetpackcompose.core.designsystem.ShowcaseJetpackComposeTheme
import java.time.LocalTime
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimePickerExample() {
    var showDialog by remember { mutableStateOf(false) }

    val initialHour: Int
    val initialMinute: Int

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val now = LocalTime.now()
        initialHour = now.hour
        initialMinute = now.minute
    } else {
        val calendar = Calendar.getInstance()
        initialHour = calendar.get(Calendar.HOUR_OF_DAY)
        initialMinute = calendar.get(Calendar.MINUTE)
    }

    val state = rememberTimePickerState(
        initialHour = initialHour,
        initialMinute = initialMinute,
        is24Hour = true
    )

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
                "Escolher hora (${state.hour.toString().padStart(2, '0')}:${
                    state.minute.toString().padStart(2, '0')
                })"
            )
        }

        if (showDialog) {
            AlertDialog(
                onDismissRequest = { showDialog = false },
                modifier = Modifier.semantics {
                    contentDescription = "Diálogo de escolha de hora Material 3"
                },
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
                        modifier = Modifier.semantics {
                            contentDescription = "Cancelar escolha de hora"
                        },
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
