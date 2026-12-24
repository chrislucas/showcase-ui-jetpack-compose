package com.br.showcasejetpackcompose.feature.home.presentation.screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ListItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.Preview
import com.br.showcasejetpackcompose.core.designsystem.ShowcaseJetpackComposeTheme
import com.br.showcasejetpackcompose.core.ui.Category
import com.br.showcasejetpackcompose.core.ui.Topic

/** Tópicos (features) de uma categoria. */
@Composable
fun CategoryScreen(
    category: Category,
    onTopicClick: (Topic) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(modifier = modifier.fillMaxSize().testTag("TopicList")) {
        items(category.topics, key = { it.id }) { topic ->
            ListItem(
                headlineContent = { Text(topic.title) },
                supportingContent = { Text(topic.summary()) },
                modifier = Modifier
                    .clickable { onTopicClick(topic) }
                    .testTag("topic_${topic.id}"),
            )
            HorizontalDivider()
        }
    }
}

internal fun Topic.summary(): String {
    val parts = buildList {
        if (examples.isNotEmpty()) add("${examples.size} exemplo(s)")
        if (activities.isNotEmpty()) add("${activities.size} Activity")
        if (notes.isNotEmpty()) add("${notes.size} anotação(ões)")
    }
    return if (parts.isEmpty()) "vazio" else parts.joinToString(" · ")
}

@Preview(showBackground = true)
@Composable
private fun CategoryScreenPreview() {
    ShowcaseJetpackComposeTheme(dynamicColor = false) {
        CategoryScreen(
            category = Category(
                id = "foundation",
                title = "Foundation",
                description = "",
                topics = listOf(Topic("box", "Box"), Topic("row", "Row", notes = listOf("Row.kt"))),
            ),
            onTopicClick = {},
        )
    }
}
