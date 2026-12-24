package com.br.showcasejetpackcompose.feature.flowlayout.presentation.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.compose.ui.unit.dp
import com.br.showcasejetpackcompose.core.designsystem.ShowcaseJetpackComposeTheme

class ProviderVerticalArrangement : PreviewParameterProvider<Arrangement.Vertical> {

    private val arrangements = listOf(
        Arrangement.Top,
        Arrangement.Center,
        Arrangement.Bottom
    )

    override val values: Sequence<Arrangement.Vertical>
        get() = arrangements.asSequence()

    override fun getDisplayName(index: Int): String {
        return arrangements[index].toString()
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun FlowRowBoxItemsVerticalArrangement(
    @PreviewParameter(ProviderVerticalArrangement::class) verticalArrangement: Arrangement.Vertical
) {
    ShowcaseJetpackComposeTheme {
        FlowRow(
            modifier = Modifier
                .navigationBarsPadding()
                .safeDrawingPadding()
                .fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = verticalArrangement
        ) {
            BoxItems()
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun FlowRowBoxItemsDifferentHeightVerticalArrangement(
    @PreviewParameter(ProviderVerticalArrangement::class) verticalArrangement: Arrangement.Vertical
) {
    ShowcaseJetpackComposeTheme {
        FlowRow(
            modifier = Modifier
                .navigationBarsPadding()
                .safeDrawingPadding()
                .fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = verticalArrangement
        ) {
            BoxItemsDifferentHeight()
        }
    }
}
