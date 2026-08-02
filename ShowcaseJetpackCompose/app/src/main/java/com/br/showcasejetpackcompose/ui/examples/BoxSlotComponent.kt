package com.br.showcasejetpackcompose.ui.examples

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.br.showcasejetpackcompose.ui.multiplespreviews.DeviceOrientationPreview
import com.br.showcasejetpackcompose.ui.theme.ShowcaseJetpackComposeTheme

@Composable
fun BoxSlotComponent(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}

@DeviceOrientationPreview
@Composable
fun BoxSlotComponentPreview() {
    ShowcaseJetpackComposeTheme {
        BoxSlotComponent(modifier = Modifier.fillMaxSize()) {
            Text(text = "Sample Content")
        }
    }
}
