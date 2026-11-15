package com.br.showcasejetpackcompose.ui.examples.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.android.tools.screenshot.PreviewTest
import com.br.showcasejetpackcompose.ui.examples.components.button.ButtonsExample
import com.br.showcasejetpackcompose.ui.theme.ShowcaseJetpackComposeTheme


/*
    Compose Preview Screenshot Testing
    https://developer.android.com/studio/preview/compose-screenshot-testing
 */

class ButtonsExampleTest {


    @PreviewTest
    @Preview(showBackground = true)
    @Composable
    fun ButtonExamplePreview() {
        ShowcaseJetpackComposeTheme {
            ButtonsExample()
        }
    }

}