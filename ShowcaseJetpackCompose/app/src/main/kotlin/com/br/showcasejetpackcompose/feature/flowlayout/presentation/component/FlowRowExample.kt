package com.br.showcasejetpackcompose.feature.flowlayout.presentation.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.compose.ui.unit.dp
import com.br.showcasejetpackcompose.core.designsystem.ShowcaseJetpackComposeTheme
import com.br.showcasejetpackcompose.core.ui.BoxSlotComponent

/*
    https://developer.android.com/develop/ui/compose/layouts/flow
 */

class ProviderHorizontalArrangement : PreviewParameterProvider<Arrangement.Horizontal> {

    /*
        https://github.com/android/snippets/blob/2f888b3f2c87dcfd16031c3a0e709d0d3f54bf06/compose/snippets/src/main/java/com/example/compose/snippets/tooling/AndroidStudioComposeSnippets.kt#L172-L187
     */
    private val arrangements = listOf(
        Arrangement.Start,
        Arrangement.Center,
        Arrangement.End,
        Arrangement.SpaceBetween,
        Arrangement.SpaceAround,
        Arrangement.SpaceEvenly
    )

    override val values: Sequence<Arrangement.Horizontal>
        get() = arrangements.asSequence()

    override fun getDisplayName(index: Int): String {
        return arrangements[index].toString()
    }
}

@Composable
private fun FlowRowSimpleUsageExample() {
    FlowRow(modifier = Modifier.padding(8.dp)) {
        ChipItem {
            Text("Price: High to Low")
        }
        ChipItem {
            Text("Avg rating: 4+")
        }
        ChipItem {
            Text("Free breakfast")
        }
        ChipItem {
            Text("Free cancellation")
        }
        ChipItem {
            Text("£50 pn")
        }
    }
}

@Preview(showBackground = true)
@Composable
internal fun BasicFlowRow() {
    BoxSlotComponent(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding()
            .safeDrawingPadding()
    ) {
        FlowRow(modifier = Modifier.padding(6.dp)) {
            repeat(4) {
                ChipItem {
                    Text("Item $it")
                }
            }
        }
    }
}

@Composable
fun ChipItem(onClick: () -> Unit = {}, component: @Composable () -> Unit) {
    FilterChip(
        modifier = Modifier.padding(end = 4.dp),
        onClick = onClick,
        leadingIcon = {},
        border = BorderStroke(1.dp, Color(0xFF3B3A3C)),
        label = component,
        selected = false
    )
}

@Composable
@Preview(showBackground = true)
private fun FlowRowArrangement(
    @PreviewParameter(ProviderHorizontalArrangement::class) horizontalArrangement: Arrangement.Horizontal
) {
    FlowRow(
        modifier = Modifier
            .padding(8.dp)
            .fillMaxSize(),
        horizontalArrangement = horizontalArrangement
    ) {
        BoxItems()
    }
}

@Composable
@Preview(showBackground = true)
private fun BoxItemHeightFlowRowAHorizontalrrangement(
    @PreviewParameter(ProviderHorizontalArrangement::class) horizontalArrangement: Arrangement.Horizontal
) {
    FlowRow(
        modifier = Modifier
            .padding(8.dp)
            .fillMaxSize(),
        horizontalArrangement = horizontalArrangement
    ) {
        BoxItemsDifferentHeight()
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
internal fun FlowRowArrangementSpacedByDpValue() {
    ShowcaseJetpackComposeTheme {
        FlowRow(
            modifier = Modifier
                .navigationBarsPadding()
                .safeDrawingPadding()
                .fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(30.dp)
        ) {
            BoxItems()
        }
    }
}

@Preview(showBackground = true)
@Composable
internal fun FlowRowSimpleUsageExamplePreview() {
    ShowcaseJetpackComposeTheme {
        FlowRowSimpleUsageExample()
    }
}
