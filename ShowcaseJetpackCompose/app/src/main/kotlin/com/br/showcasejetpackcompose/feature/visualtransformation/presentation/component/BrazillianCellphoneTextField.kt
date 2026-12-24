package com.br.showcasejetpackcompose.feature.visualtransformation.presentation.component

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.br.showcasejetpackcompose.core.designsystem.ShowcaseJetpackComposeTheme
import com.br.showcasejetpackcompose.core.ui.ColumnSlotComponent
import com.br.showcasejetpackcompose.feature.visualtransformation.presentation.component.BrazilianCellphoneVisualTransformation.Companion.MAX_LENGTH_CELLPHONE

class BrazilianCellphoneVisualTransformation : VisualTransformation {
    companion object {
        private const val MAX_LENGTH_FOR_CURSOR_FIELD = 15
        const val MAX_LENGTH_CELLPHONE = 11
    }

    override fun filter(text: AnnotatedString): TransformedText {
        val inputText = text.text
        val output = StringBuilder()

        for (i in inputText.indices) {
            if (i == 0) output.append("(")
            if (i == 2) output.append(") ")
            if (i == 7) output.append("-")
            output.append(inputText[i])
        }

        val offsetMapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int {
                if (offset <= 0) return 0
                if (offset <= 2) return (offset + 1).coerceAtMost(MAX_LENGTH_FOR_CURSOR_FIELD)
                if (offset <= 7) return (offset + 3).coerceAtMost(MAX_LENGTH_FOR_CURSOR_FIELD)
                return (offset + 4).coerceAtMost(MAX_LENGTH_FOR_CURSOR_FIELD)
            }

            override fun transformedToOriginal(offset: Int): Int {
                if (offset <= 0) return 0
                if (offset <= 3) {
                    return (offset - 1).coerceAtLeast(0)
                        .coerceAtMost(MAX_LENGTH_FOR_CURSOR_FIELD)
                }
                if (offset <= 10) {
                    return (offset - 3).coerceAtLeast(0)
                        .coerceAtMost(MAX_LENGTH_FOR_CURSOR_FIELD)
                }
                return (offset - 4).coerceAtLeast(0).coerceAtMost(MAX_LENGTH_FOR_CURSOR_FIELD)
            }
        }

        return TransformedText(AnnotatedString(output.toString()), offsetMapping)
    }
}

@Composable
fun BrazilianCellphoneTextField() {
    var cellphone by remember { mutableStateOf("") }
    ColumnSlotComponent(modifier = Modifier.fillMaxSize()) {
        OutlinedTextField(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            value = cellphone,
            onValueChange = {
                if (it.length <= MAX_LENGTH_CELLPHONE) {
                    cellphone = it
                }
            },
            label = { Text("Cellphone") },
            visualTransformation = BrazilianCellphoneVisualTransformation(),
            supportingText = {
                Text(
                    modifier = Modifier.fillMaxWidth(),
                    text = "Max: ${cellphone.length}/$MAX_LENGTH_CELLPHONE",
                    style = TextStyle(
                        color = Color.Gray,
                        textAlign = TextAlign.End
                    )
                )
            }
        )
    }
}

@Preview(showBackground = true)
@Composable
fun BrazilianCellphoneTextFieldPreview() {
    ShowcaseJetpackComposeTheme {
        BrazilianCellphoneTextField()
    }
}
