package com.br.showcasejetpackcompose.feature.outputtransformation.presentation.component

import android.content.res.Configuration
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import com.android.tools.screenshot.PreviewTest
import com.br.showcasejetpackcompose.core.designsystem.ShowcaseJetpackComposeTheme

private const val PHONE_US = "5559993333"
private const val MASK_US = "(###) ###-####"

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
            PhoneScreen(initialValue = PHONE_US, mask = MASK_US)
        }
    }

    @PreviewTest
    @Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
    @Composable
    fun PhoneScreenDarkModePreview() {
        ShowcaseJetpackComposeTheme {
            PhoneScreen(initialValue = PHONE_US, mask = MASK_US)
        }
    }

    @PreviewTest
    @Preview(showBackground = true, widthDp = 900, heightDp = 1000)
    @Composable
    fun PhoneScreenExpandedPreview() {
        ShowcaseJetpackComposeTheme {
            PhoneScreen(initialValue = PHONE_US, mask = MASK_US)
        }
    }
}
