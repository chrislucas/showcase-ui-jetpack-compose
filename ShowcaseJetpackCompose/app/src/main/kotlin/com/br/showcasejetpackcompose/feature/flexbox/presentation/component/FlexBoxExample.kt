package com.br.showcasejetpackcompose.feature.flexbox.presentation.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.br.showcasejetpackcompose.core.designsystem.ShowcaseJetpackComposeTheme

/**
 * TODO estudar
 * Em Compose, [FlowRow]/[androidx.compose.foundation.layout.FlowColumn]
 * substituem cenários clássicos de flexbox com wrapping.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FlexBoxExample() {
    val tags = rememberList()
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            "Fluxo principal + quebra automática (FlowRow)",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary,
        )
        FlowRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp)
                .semantics {
                    contentDescription =
                        "Grupo flexível de elementos com quebra ao fim da linha disponível"
                },
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            tags.forEach { label ->
                SuggestionChip(
                    onClick = {},
                    label = {
                        Text(label)
                    },
                    modifier = Modifier.semantics {
                        contentDescription =
                            "Etiqueta $label dentro de layout flexível tipo flexbox"
                    },
                )
            }
        }

        Text(
            "Use `weight` em [Row]/[Column]; use `Flow*` quando precisar de flex wrap semelhante a CSS flexbox.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Preview(showBackground = true, name = "Flex / Flow")
@Composable
private fun FlexBoxExamplePreview() {
    ShowcaseJetpackComposeTheme(dynamicColor = false) {
        FlexBoxExample()
    }
}

private fun rememberList(): List<String> = listOf(
    "Main axis",
    "Cross axis",
    "Wrap",
    "Gap",
    "Justify",
)
