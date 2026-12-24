package com.br.showcasejetpackcompose.feature.card.presentation.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Card
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.br.showcasejetpackcompose.core.designsystem.ShowcaseJetpackComposeTheme

@Composable
fun CardsExample() {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Card(
            modifier = Modifier.size(width = 240.dp, height = 100.dp)
        ) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Standard Card")
            }
        }
        ElevatedCard(
            modifier = Modifier.size(width = 240.dp, height = 100.dp)
        ) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Elevated Card")
            }
        }
        OutlinedCard(
            modifier = Modifier.size(width = 240.dp, height = 100.dp)
        ) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Outlined Card")
            }
        }
    }
}

@Preview(showBackground = true, name = "Cards")
@Composable
private fun CardsExamplePreview() {
    ShowcaseJetpackComposeTheme(dynamicColor = false) {
        CardsExample()
    }
}
