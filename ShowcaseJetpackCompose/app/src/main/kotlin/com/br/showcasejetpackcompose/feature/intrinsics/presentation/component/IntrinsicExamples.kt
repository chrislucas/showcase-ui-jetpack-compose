package com.br.showcasejetpackcompose.feature.intrinsics.presentation.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.br.showcasejetpackcompose.core.designsystem.ShowcaseJetpackComposeTheme

@Composable
fun IntrinsicExample() {
    Column(modifier = Modifier.padding(16.dp).width(IntrinsicSize.Min)) {
        Text(
            text = "Short",
            modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.primary).padding(8.dp),
            color = MaterialTheme.colorScheme.onPrimary
        )
        Text(
            text = "Much longer text that defines the width",
            modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.secondary).padding(8.dp),
            color = MaterialTheme.colorScheme.onSecondary
        )
    }
}

@Preview(showBackground = true, name = "Intrinsics")
@Composable
private fun IntrinsicExamplePreview() {
    ShowcaseJetpackComposeTheme(dynamicColor = false) {
        IntrinsicExample()
    }
}
