package com.br.showcasejetpackcompose.feature.textfieldstate.presentation.component

import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview

/**
 *
 Como usar o TextFieldState do TextField do composable
 * @see com.br.showcasejetpackcompose.feature.textfieldstate.presentation.component.BasicTextInputSearch
 * @see com.br.showcasejetpackcompose.feature.textfieldstate.presentation.component.SimpleTextFieldState
 */

@Preview(showBackground = true)
@Composable
fun BasicTextFieldState() {
    val textFieldState = rememberTextFieldState(initialText = "Hello World")
    OutlinedTextField(
        state = textFieldState,
        label = { Text("Label") }
    )
}
