package com.br.showcasejetpackcompose.feature.inputtransformation.presentation.component

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import com.br.showcasejetpackcompose.R
import com.br.showcasejetpackcompose.core.designsystem.ShowcaseJetpackComposeTheme
import com.br.showcasejetpackcompose.core.ui.BoxSlotComponent
import com.br.showcasejetpackcompose.core.ui.preview.MultiDeviceOrientationPreviews
import com.br.showcasejetpackcompose.core.ui.preview.UiModePreview

/*
    https://share.google/aimode/Dqug5WTS11yFuqAAZ
 */

@Composable
fun InputTextOnlyNumbers(content: String) {
    // O estado é o texto digitado, não o número: campo vazio e zeros à esquerda são válidos
    // enquanto se digita. Quem precisar do valor usa text.toBigIntegerOrNull().
    var text by rememberSaveable(content) { mutableStateOf(content) }

    BoxSlotComponent(modifier = Modifier.fillMaxSize()) {
        OutlinedTextField(
            value = text,
            onValueChange = { newText ->
                if (newText.all { it.isDigit() }) {
                    text = newText
                }
            },
            label = {
                Text(text = stringResource(R.string.input_text_only_numbers))
            },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        )
    }
}

@Composable
@MultiDeviceOrientationPreviews
@UiModePreview
@Preview(showBackground = true)
fun InputTextOnlyNumbersPreview() {
    ShowcaseJetpackComposeTheme {
        BoxSlotComponent {
            InputTextOnlyNumbers(content = "12345")
        }
    }
}
