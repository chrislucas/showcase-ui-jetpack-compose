package com.br.showcasejetpackcompose.feature.carousel.presentation.component

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.br.showcasejetpackcompose.core.designsystem.ShowcaseJetpackComposeTheme

/**
 * Carousel-style showcase using [LazyRow] (avoid nesting [HorizontalPager] inside the showcase pager).
 */
@Composable
fun CarouselExample() {
    val pages = remember { (1..5).map { "Card $it" } }
    val listState = rememberLazyListState()
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = "Carrossel horizontal (LazyRow)",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        LazyRow(
            state = listState,
            modifier = Modifier
                .fillMaxWidth()
                .semantics {
                    contentDescription = "Lista horizontal de cartões tipo carrossel. Deslize com dois dedos ou use barras."
                },
            contentPadding = PaddingValues(horizontal = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            itemsIndexed(pages, key = { i, _ -> i }) { index, title ->
                Card(
                    modifier = Modifier
                        .width(260.dp)
                        .height(120.dp)
                        .semantics(mergeDescendants = true) {
                            contentDescription = "$title, item ${index + 1} de ${pages.size}"
                        },
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    ),
                ) {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            title,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                        )
                    }
                }
            }
        }
        Text(
            text = "Variante compacta em Row com scroll:",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        RowScrollStrip()
        Spacer(Modifier.height(4.dp))
    }
}

@Composable
private fun RowScrollStrip() {
    val scroll = rememberScrollState()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(scroll)
            .semantics { contentDescription = "Faixa rolável horizontal com marcadores compactos." },
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        repeat(8) { i ->
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
                modifier = Modifier
                    .width(96.dp)
                    .height(64.dp),
            ) {
                Box(
                    Modifier.padding(8.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        "${i + 1}",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, name = "Carousel lazy row")
@Composable
private fun CarouselExamplePreview() {
    ShowcaseJetpackComposeTheme(dynamicColor = false) {
        CarouselExample()
    }
}

@Preview(showBackground = true, name = "Carousel scroll strip")
@Composable
private fun RowScrollStripPreview() {
    ShowcaseJetpackComposeTheme(dynamicColor = false) {
        RowScrollStrip()
    }
}
