package com.br.showcasejetpackcompose.feature.adaptive.presentation.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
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

/**
 * Demonstra [GridCells.Adaptive] em detrimento das células fixas já mostradas em Foundation.
 */
@Composable
fun AdaptiveGridExample() {
    val dataset = List(24) { index -> "Área ${index + 1}" }

    Column(
        Modifier
            .fillMaxWidth(),
    ) {
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 120.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
                .semantics {
                    contentDescription =
                        "Grelha vertical com colunas adaptativas com largura mínima de cento e vinte dips"
                },
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(8.dp),
        ) {
            items(dataset, key = { it }) { label ->
                Box(
                    Modifier
                        .background(
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                            shape = MaterialTheme.shapes.medium,
                        )
                        .semantics {
                            contentDescription = "Célula $label"
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(label, style = MaterialTheme.typography.labelLarge)
                }
            }
        }
        Text(
            "Adaptive column width + lazy virtualization evita centenas de `Row`/`Column` aninhados.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Preview(showBackground = true, name = "Adaptive grid")
@Composable
private fun AdaptiveGridExamplePreview() {
    ShowcaseJetpackComposeTheme(dynamicColor = false) {
        AdaptiveGridExample()
    }
}
