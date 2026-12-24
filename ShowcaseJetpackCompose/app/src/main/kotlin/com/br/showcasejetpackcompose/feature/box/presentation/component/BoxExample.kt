package com.br.showcasejetpackcompose.feature.box.presentation.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.br.showcasejetpackcompose.core.designsystem.ShowcaseJetpackComposeTheme

@Composable
fun BoxExample() {
    Box(
        modifier = Modifier
            .size(150.dp)
            .background(MaterialTheme.colorScheme.primary, shape = MaterialTheme.shapes.medium)
            .testTag("BoxExample"),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(100.dp)
                .background(MaterialTheme.colorScheme.secondary, shape = MaterialTheme.shapes.medium),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .background(MaterialTheme.colorScheme.tertiary, shape = MaterialTheme.shapes.medium)
            )
        }
    }
}

@Preview(showBackground = true, name = "Box claro")
@Composable
fun BoxExamplePreview() {
    ShowcaseJetpackComposeTheme(dynamicColor = false) {
        BoxExample()
    }
}

@Preview(showBackground = true, name = "Box escuro")
@Composable
private fun BoxExampleDarkPreview() {
    ShowcaseJetpackComposeTheme(darkTheme = true, dynamicColor = false) {
        BoxExample()
    }
}
