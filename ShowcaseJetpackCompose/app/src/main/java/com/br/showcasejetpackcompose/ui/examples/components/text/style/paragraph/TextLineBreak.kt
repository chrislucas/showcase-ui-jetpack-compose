package com.br.showcasejetpackcompose.ui.examples.components.text.style.paragraph

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.br.showcasejetpackcompose.ui.theme.ShowcaseJetpackComposeTheme

/*
    Insert line breaks
    https://developer.android.com/develop/ui/compose/text/style-paragraph#customize-line
 */

private const val SAMPLE_LONG_TEXT =
    "Jetpack Compose is Android’s modern toolkit for building native UI. " +
        "It simplifies and accelerates UI development on Android bringing your apps " +
        "to life with less code, powerful tools, and intuitive Kotlin APIs. " +
        "It makes building Android UI faster and easier."

@Preview(showBackground = true)
@Composable
fun InsertLineBreakText() {
    TextSample(
        samples = mapOf(
            "Simple Line Break" to {
                Text(
                    text = SAMPLE_LONG_TEXT,
                    modifier = Modifier
                        .width(130.dp)
                        .border(BorderStroke(1.dp, Color.Gray)),
                    style = TextStyle(
                        fontSize = 14.sp,
                        lineBreak = LineBreak.Simple
                    )
                )
            },
            "Paragraph Line Break" to {
                Text(
                    text = SAMPLE_LONG_TEXT,
                    modifier = Modifier
                        .width(130.dp)
                        .border(BorderStroke(1.dp, Color.Gray)),
                    style = TextStyle(
                        fontSize = 14.sp,
                        lineBreak = LineBreak.Paragraph
                    )
                )
            }
        )
    )
}



@Composable
fun TextSample(samples: Map<String, @Composable () -> Unit>) {
    MaterialTheme() {
        Box(
            modifier = Modifier
                .background(MaterialTheme.colorScheme.background)
                .fillMaxWidth(),
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.padding(bottom = 16.dp),
            ) {
                samples.forEach { (name, content) ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),

                        ) {
                        /*
                         * COMO O ROW E O fillMaxWidth() COMPORTAM-SE AQUI:
                         * 1. O Row mede os elementos em ordem de declaração (da esquerda para a direita).
                         * 2. Primeiro, mede o `content()`, alocando o espaço que ele necessita.
                         * 3. Depois, mede o `Text(name)` fornecendo apenas a largura RESTANTE na linha.
                         * 4. O `Modifier.fillMaxWidth()` no Text indica "preencher 100% da largura RESTANTE disponível".
                         *    Por isso, dependendo do tamanho de `content()`, a largura restante varia e altera o layout.
                         */
                        Text(
                            text = name,
                            style = TextStyle(
                                textAlign = TextAlign.Center,
                                fontSize = MaterialTheme.typography.bodyMedium.fontSize,
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .align(Alignment.CenterVertically),
                        )

                        Box(modifier = Modifier.weight(1f)) {
                            content()
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun TextSamplePreview() {
    ShowcaseJetpackComposeTheme {
        TextSample(
            samples = mapOf(
                "Label Sample 1" to {
                    Text(
                        "Text Sample 1",
                        style = TextStyle(
                            textAlign = TextAlign.Center,
                            fontSize = MaterialTheme.typography.bodyMedium.fontSize,
                        ),
                    )
                },
                "Label Sample 2" to {
                    Text(
                        "Text Sample 2",
                        style = TextStyle(
                            textAlign = TextAlign.Center,
                            fontSize = MaterialTheme.typography.bodyMedium.fontSize,
                        ),
                    )
                },
            ),
        )
    }
}