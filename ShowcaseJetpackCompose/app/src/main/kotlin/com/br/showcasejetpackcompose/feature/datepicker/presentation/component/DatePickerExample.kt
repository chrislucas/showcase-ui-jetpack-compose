package com.br.showcasejetpackcompose.feature.datepicker.presentation.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DatePickerExample() {
    var show by remember { mutableStateOf(false) }
    val state = rememberDatePickerState()

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Button(
            onClick = { show = true },
            modifier = Modifier.semantics {
                contentDescription = "Abrir diálogo de seleção de data"
            },
        ) {
            Text("Escolher data")
        }

        Text(
            text = state.selectedDateMillis?.let {
                SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date(it))
            } ?: "Nenhuma data selecionada",
            modifier = Modifier.semantics {
                contentDescription =
                    "Data atualmente selecionada: ${state.selectedDateMillis?.let { SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date(it)) } ?: "nenhuma"}"
            },
        )

        if (show) {
            DatePickerDialog(
                onDismissRequest = { show = false },
                confirmButton = {
                    TextButton(
                        onClick = { show = false },
                        modifier = Modifier.semantics { contentDescription = "Confirmar data selecionada" },
                    ) { Text("OK") }
                },
                dismissButton = {
                    TextButton(
                        onClick = { show = false },
                        modifier = Modifier.semantics { contentDescription = "Cancelar seleção de data" },
                    ) { Text("Cancelar") }
                },
            ) {
                DatePicker(
                    state = state,
                    showModeToggle = true,
                    modifier = Modifier.semantics {
                        contentDescription = "Calendário Material 3 para escolher a data."
                    },
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview(showBackground = true, name = "Date picker")
@Composable
private fun DatePickerExamplePreview() {
    ShowcaseJetpackComposeTheme(dynamicColor = false) {
        DatePickerExample()
    }
}
