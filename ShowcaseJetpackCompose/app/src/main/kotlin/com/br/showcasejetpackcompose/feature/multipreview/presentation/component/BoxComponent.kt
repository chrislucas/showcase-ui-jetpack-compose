package com.br.showcasejetpackcompose.feature.multipreview.presentation.component

import android.content.res.Configuration.UI_MODE_NIGHT_YES
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.br.showcasejetpackcompose.core.ui.preview.DevicePreview
import com.br.showcasejetpackcompose.R
import com.br.showcasejetpackcompose.core.designsystem.ShowcaseJetpackComposeTheme

@Preview(uiMode = UI_MODE_NIGHT_YES, showBackground = true)
annotation class DarkNode

@DevicePreview
@DarkNode
@Composable
fun BoxPreview() {
    ShowcaseJetpackComposeTheme {
        Box(
            modifier =
            Modifier
                .fillMaxSize()
                .systemBarsPadding(),
        ) {
            Text(text = stringResource(R.string.app_name))
        }
    }
}
