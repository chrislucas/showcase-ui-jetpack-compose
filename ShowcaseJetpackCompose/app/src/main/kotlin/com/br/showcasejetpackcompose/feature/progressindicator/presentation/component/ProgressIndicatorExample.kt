package com.br.showcasejetpackcompose.feature.progressindicator.presentation.component

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.br.showcasejetpackcompose.core.designsystem.ShowcaseJetpackComposeTheme

@Composable
fun ProgressIndicatorExample() {
    var progressTarget by remember { mutableFloatStateOf(0.45f) }
    val animated by animateFloatAsState(targetValue = progressTarget, label = "progress_anim")

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
    ) {
        Text(
            text = "Circular indeterminado",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        CircularProgressIndicator(
            modifier = Modifier.semantics {
                contentDescription =
                    "A carregar com indicador circular em ciclo quando a duração é desconhecida"
            },
        )

        Text(
            "Linear definido (${(animated * 100).toInt()}%)",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 16.dp),
        )
        LinearProgressIndicator(
            progress = { animated },
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .semantics {
                    contentDescription =
                        "Barra de progresso: ${(animated * 100).toInt()} por cento concluído"
                },
        )

        Slider(
            value = progressTarget,
            onValueChange = { progressTarget = it },
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .padding(top = 16.dp),
            valueRange = 0f..1f,
        )
        Text(
            "Deslizar para definir valor de progresso determinado.",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        CircularProgressIndicator(
            progress = { animated },
            modifier = Modifier
                .padding(top = 16.dp)
                .semantics {
                    contentDescription = "Progresso circular ${(animated * 100).toInt()} por cento"
                },
        )
        Spacer(Modifier.height(8.dp))
    }
}

@Preview(showBackground = true, name = "Progress")
@Composable
private fun ProgressIndicatorExamplePreview() {
    ShowcaseJetpackComposeTheme(dynamicColor = false) {
        ProgressIndicatorExample()
    }
}
