package com.br.showcasejetpackcompose.feature.outputtransformation.presentation.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.text.input.OutputTransformation
import androidx.compose.foundation.text.input.TextFieldBuffer
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.br.showcasejetpackcompose.core.designsystem.ShowcaseJetpackComposeTheme

@Composable
fun PhoneScreen(
    initialValue: String,
    mask: String
) {
    val state = rememberTextFieldState(initialText = initialValue)
    Column(modifier = Modifier.fillMaxSize()) {
        OutlinedTextField(
            state = state,
            label = { Text("Phone") },
            outputTransformation = PhoneOutputTransformation(mask = mask)
        )
    }
}

class PhoneOutputTransformation(private val mask: String) : OutputTransformation {
    override fun TextFieldBuffer.transformOutput() {
        val digits = asCharSequence().toString()
        if (digits.isEmpty()) return

        val formatted = buildString {
            var index = 0
            for (char in mask) {
                if (char == '#') {
                    append(digits.getOrElse(index) { _ -> '_' })
                    index++
                } else {
                    append(char)
                }
            }
        }

        replace(0, length, formatted)
    }
}

@Preview(showBackground = true)
@Composable
fun PhoneScreenPreview(
    @PreviewParameter(PhonePreviewParameterProvider::class) params: PhonePreviewParams
) {
    ShowcaseJetpackComposeTheme {
        PhoneScreen(mask = params.mask, initialValue = params.initialValue)
    }
}

data class PhonePreviewParams(
    val mask: String,
    val initialValue: String
)

class PhonePreviewParameterProvider : PreviewParameterProvider<PhonePreviewParams> {
    override val values = sequenceOf(
        PhonePreviewParams(mask = "(###) ###-####", initialValue = "1234567890"), // US
        PhonePreviewParams(mask = "(##) #####-####", initialValue = "11987654321") // BR
    )
}
