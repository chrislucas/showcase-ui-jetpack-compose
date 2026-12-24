package com.br.showcasejetpackcompose.feature.chip.presentation.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.br.showcasejetpackcompose.core.designsystem.ShowcaseJetpackComposeTheme

@Composable
fun ChipsExample() {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        AssistChip(
            onClick = { },
            label = { Text("Assist Chip") },
            leadingIcon = {
                Icon(
                    Icons.Filled.Favorite,
                    contentDescription = null,
                    Modifier.size(AssistChipDefaults.IconSize)
                )
            }
        )
        FilterChip(
            selected = true,
            onClick = { },
            label = { Text("Filter Chip") }
        )
        InputChip(
            selected = false,
            onClick = { },
            label = { Text("Input Chip") }
        )
        SuggestionChip(
            onClick = { },
            label = { Text("Suggestion Chip") }
        )
    }
}

@Preview(showBackground = true, name = "Chips")
@Composable
private fun ChipsExamplePreview() {
    ShowcaseJetpackComposeTheme(dynamicColor = false) {
        ChipsExample()
    }
}
