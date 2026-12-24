package com.br.showcasejetpackcompose.feature.home.presentation.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AssistChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.br.showcasejetpackcompose.core.designsystem.ShowcaseJetpackComposeTheme
import com.br.showcasejetpackcompose.core.ui.ExampleGallery
import com.br.showcasejetpackcompose.core.ui.ExampleModel
import com.br.showcasejetpackcompose.core.ui.Topic
import com.br.showcasejetpackcompose.core.ui.TopicActivity

/** Um tópico: atalhos para as Activities dele e a galeria dos exemplos em Compose. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TopicScreen(
    topic: Topic,
    onActivityClick: (TopicActivity) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxSize()) {
        if (topic.activities.isNotEmpty()) {
            // FlowRow: os atalhos descem de linha em telas estreitas.
            FlowRow(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                topic.activities.forEach { entry ->
                    AssistChip(
                        onClick = { onActivityClick(entry) },
                        label = { Text(entry.title) },
                        modifier = Modifier.testTag("activity_${entry.activity.simpleName}"),
                    )
                }
            }
        }
        if (topic.examples.isNotEmpty()) {
            Box(modifier = Modifier.weight(1f)) { ExampleGallery(topic.examples) }
        }
        if (topic.notes.isNotEmpty()) {
            Text(
                text = "Só anotações, sem exemplo executável: " + topic.notes.joinToString(),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(16.dp).testTag("TopicNotes"),
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun TopicScreenPreview() {
    ShowcaseJetpackComposeTheme(dynamicColor = false) {
        TopicScreen(
            topic = Topic(
                id = "box",
                title = "Box",
                examples = listOf(ExampleModel("Box", "BoxExample.kt") { Text("Box") }),
                notes = listOf("BoxNotes.kt"),
            ),
            onActivityClick = {},
        )
    }
}
