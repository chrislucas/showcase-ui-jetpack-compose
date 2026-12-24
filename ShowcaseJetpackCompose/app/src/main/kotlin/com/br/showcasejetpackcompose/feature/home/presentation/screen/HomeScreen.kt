package com.br.showcasejetpackcompose.feature.home.presentation.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.br.showcasejetpackcompose.core.designsystem.ShowcaseJetpackComposeTheme
import com.br.showcasejetpackcompose.core.ui.Category
import com.br.showcasejetpackcompose.core.ui.Topic

/** Home: uma linha por categoria do catálogo. Sem ViewModel: o clique só navega. */
@Composable
fun HomeScreen(
    categories: List<Category>,
    onCategoryClick: (Category) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize().testTag("HomeList"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(categories, key = { it.id }) { category ->
            Card(
                onClick = { onCategoryClick(category) },
                modifier = Modifier.fillMaxWidth().testTag("category_${category.id}"),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = category.title, style = MaterialTheme.typography.titleMedium)
                    Text(text = category.description, style = MaterialTheme.typography.bodyMedium)
                    Text(
                        text = "${category.topics.size} tópicos",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun HomeScreenPreview() {
    ShowcaseJetpackComposeTheme(dynamicColor = false) {
        HomeScreen(
            categories = listOf(
                Category("foundation", "Foundation", "Box, Column, Row", listOf(Topic("box", "Box"))),
                Category("labs", "Laboratório", "Estudos livres", emptyList()),
            ),
            onCategoryClick = {},
        )
    }
}
