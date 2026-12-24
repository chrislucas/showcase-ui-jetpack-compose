package com.br.showcasejetpackcompose.feature.spacer.presentation.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.br.showcasejetpackcompose.core.designsystem.ShowcaseJetpackComposeTheme

@Composable
fun SpacerExample() {
    Column(modifier = Modifier.testTag("SpacerExample")) {
        Box(modifier = Modifier.size(50.dp).background(Color.Red))
        Spacer(modifier = Modifier.height(32.dp))
        Box(modifier = Modifier.size(50.dp).background(Color.Blue))
        Spacer(modifier = Modifier.height(16.dp))
        Row {
            Box(modifier = Modifier.size(50.dp).background(Color.Green))
            Spacer(modifier = Modifier.width(32.dp))
            Box(modifier = Modifier.size(50.dp).background(Color.Yellow))
        }
    }
}

@Preview(showBackground = true, name = "Spacer")
@Composable
private fun SpacerExamplePreview() {
    ShowcaseJetpackComposeTheme(dynamicColor = false) {
        SpacerExample()
    }
}
