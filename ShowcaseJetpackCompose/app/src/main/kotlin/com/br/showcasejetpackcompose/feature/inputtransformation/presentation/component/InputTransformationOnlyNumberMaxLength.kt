package com.br.showcasejetpackcompose.feature.inputtransformation.presentation.component

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.maxLength
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.then
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import com.br.showcasejetpackcompose.core.designsystem.ShowcaseJetpackComposeTheme
import com.br.showcasejetpackcompose.core.common.onlyDigits

@Composable
fun InputTransformationOnlyNumberMaxLength() {
    val state = rememberTextFieldState(initialText = "")

    val onlyDigitFilter = InputTransformation {
        if (!asCharSequence().all { it.isDigit() }) {
            revertAllChanges()
        }
    }.then(InputTransformation.maxLength(3))

    OutlinedTextField(
        state = state,
        label = { Text("Only numbers, max length 3") },
        inputTransformation = onlyDigitFilter,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
    )
}

@Composable
fun InputTextOnlyDigit() {
    val state = rememberTextFieldState(initialText = "")

    OutlinedTextField(
        state = state,
        label = { Text("Only numbers") },
        inputTransformation = InputTransformation.onlyDigits.then(
            InputTransformation.maxLength(3),
        ),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
    )
}

@Preview(showBackground = true)
@Composable
private fun InputTransformationOnlyNumberMaxLengthPreview() {
    ShowcaseJetpackComposeTheme {
        InputTransformationOnlyNumberMaxLength()
    }
}

@Preview(showBackground = true)
@Composable
private fun InputTextOnlyDigitPreview() {
    ShowcaseJetpackComposeTheme {
        InputTextOnlyDigit()
    }
}
