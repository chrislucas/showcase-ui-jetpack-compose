package com.br.showcasejetpackcompose.feature.lists.presentation.component

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.br.showcasejetpackcompose.core.designsystem.ShowcaseJetpackComposeTheme

@Composable
fun ListExample() {
    val items = List(20) { "Item ${it + 1}" }
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(8.dp).testTag("ExampleList"),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        items(items) { item ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
            ) {
                Text(
                    text = item,
                    modifier = Modifier.padding(16.dp),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }
        }
    }
}

@Preview(showBackground = true, name = "Lazy list")
@Composable
private fun ListExamplePreview() {
    ShowcaseJetpackComposeTheme(dynamicColor = false) {
        Box(modifier = Modifier.height(400.dp).fillMaxWidth()) {
            ListExample()
        }
    }
}
