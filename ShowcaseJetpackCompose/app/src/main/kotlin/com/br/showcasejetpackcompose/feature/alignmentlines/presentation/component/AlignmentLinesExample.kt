package com.br.showcasejetpackcompose.feature.alignmentlines.presentation.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.br.showcasejetpackcompose.core.designsystem.ShowcaseJetpackComposeTheme

@Composable
fun AlignmentLinesExample() {
    Column(
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
    ) {
        Text(
            "Linhas de baseline aliam tipografia em [Row]",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.semantics {
                contentDescription = "Demonstração texto com linhas de base de alinhamento"
            },
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .semantics {
                    contentDescription =
                        "Alinhamentos verticais com tipografias grandes e médias combinadas lado a lado"
                },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceAround,
        ) {
            Column {
                Text(
                    text = "Grande",
                    style = MaterialTheme.typography.displayLarge,
                    maxLines = 1,
                    modifier = Modifier.semantics { contentDescription = "Texto de tamanho display" },
                )
            }
            Column {
                Text("Subtítulo", style = MaterialTheme.typography.headlineMedium)
                Text("Descrição menor", style = MaterialTheme.typography.bodyMedium)
            }
        }

        HorizontalDivider(
            modifier = Modifier.semantics {
                contentDescription = "Linha divisor entre cenários baseline"
            }
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .semantics {
                    contentDescription =
                        "Alinha textos distintos usando a base visual (linha inferior típica)."
                },
            verticalAlignment = Alignment.Bottom,
        ) {
            Text(
                text = "Alfa",
                style = MaterialTheme.typography.headlineLarge,
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "beta",
                modifier = Modifier.semantics {
                    contentDescription =
                        "Segundo texto menor alinhado pela base com o cabeçalho maior"
                },
                style = MaterialTheme.typography.bodyLarge,
            )
        }

        Text(
            "`Row(verticalAlignment = Alignment.Bottom)` empilha baselines naturalmente sem `alignBy` explícito.",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Preview(showBackground = true, name = "Baseline alignment")
@Composable
private fun AlignmentLinesExamplePreview() {
    ShowcaseJetpackComposeTheme(dynamicColor = false) {
        AlignmentLinesExample()
    }
}
