package com.br.showcasejetpackcompose.feature.flowlayout.presentation.component

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.br.showcasejetpackcompose.core.designsystem.ShowcaseJetpackComposeTheme

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FlowExample() {
    val tags =
        listOf("Jetpack", "Compose", "Android", "UI", "Layout", "Material 3", "Kotlin", "Adaptive", "Navigation", "Declarative")
    FlowRow(
        modifier = Modifier.padding(8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        tags.forEach { tag ->
            SuggestionChip(
                onClick = { },
                label = { Text(tag) }
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Preview(showBackground = true, name = "Flow")
@Composable
private fun FlowExamplePreview() {
    ShowcaseJetpackComposeTheme(dynamicColor = false) {
        FlowExample()
    }
}
