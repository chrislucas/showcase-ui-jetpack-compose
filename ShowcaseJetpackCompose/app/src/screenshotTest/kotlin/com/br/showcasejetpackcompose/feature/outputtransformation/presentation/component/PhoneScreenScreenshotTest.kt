package com.br.showcasejetpackcompose.feature.outputtransformation.presentation.component

import android.content.res.Configuration
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import com.android.tools.screenshot.PreviewTest
import com.br.showcasejetpackcompose.core.designsystem.ShowcaseJetpackComposeTheme

class PhoneScreenScreenshotTest {

    @PreviewTest
    @Preview(showBackground = true)
    @Composable
    fun PhoneScreenDefaultPreview(
        @PreviewParameter(PhonePreviewParameterProvider::class) params: PhonePreviewParams
    ) {
        ShowcaseJetpackComposeTheme {
            PhoneScreen(mask = params.mask, initialValue = params.initialValue)
        }
    }

    @PreviewTest
    @Preview(showBackground = true, fontScale = 1.5f)
    @Composable
    fun PhoneScreenLargeFontPreview() {
        ShowcaseJetpackComposeTheme {
            PhoneScreen()
        }
    }

    @PreviewTest
    @Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
    @Composable
    fun PhoneScreenDarkModePreview() {
        ShowcaseJetpackComposeTheme {
            PhoneScreen()
        }
    }

    @PreviewTest
    @Preview(showBackground = true, widthDp = 900, heightDp = 1000)
    @Composable
    fun PhoneScreenExpandedPreview() {
        ShowcaseJetpackComposeTheme {
            PhoneScreen()
        }
    }
}
