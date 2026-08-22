package com.br.showcasejetpackcompose.ui.examples.input.text.textfieldstate

import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview

/**
 *
    Como usar o TextFieldState do TextField do composable
 * @see com.br.showcasejetpackcompose.ui.examples.components.textfield.state.BasicTextInputSearch
 * @see com.br.showcasejetpackcompose.ui.examples.components.textfield.state.SimpleTextFieldState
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