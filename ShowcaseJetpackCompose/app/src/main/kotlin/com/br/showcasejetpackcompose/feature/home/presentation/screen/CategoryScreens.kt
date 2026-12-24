package com.br.showcasejetpackcompose.feature.home.presentation.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.br.showcasejetpackcompose.core.ui.ExampleGallery
import com.br.showcasejetpackcompose.core.ui.ExampleModel
import com.br.showcasejetpackcompose.feature.card.presentation.component.CardsExample
import com.br.showcasejetpackcompose.feature.chip.presentation.component.ChipsExample
import com.br.showcasejetpackcompose.feature.button.presentation.component.ButtonsExample
import com.br.showcasejetpackcompose.feature.box.presentation.component.BoxExample
import com.br.showcasejetpackcompose.feature.column.presentation.component.ColumnExample
import com.br.showcasejetpackcompose.feature.grid.presentation.component.GridExample
import com.br.showcasejetpackcompose.feature.row.presentation.component.RowExample
import com.br.showcasejetpackcompose.feature.spacer.presentation.component.SpacerExample
import com.br.showcasejetpackcompose.feature.gestures.presentation.component.*
import com.br.showcasejetpackcompose.feature.adaptive.presentation.component.*
import com.br.showcasejetpackcompose.feature.alignmentlines.presentation.component.*
import com.br.showcasejetpackcompose.feature.constraints.presentation.component.*
import com.br.showcasejetpackcompose.feature.custommodifier.presentation.component.*
import com.br.showcasejetpackcompose.feature.flexbox.presentation.component.*
import com.br.showcasejetpackcompose.feature.flowlayout.presentation.component.*
import com.br.showcasejetpackcompose.feature.intrinsics.presentation.component.*
import com.br.showcasejetpackcompose.feature.lists.presentation.component.*
import com.br.showcasejetpackcompose.feature.modifierorder.presentation.component.*
import com.br.showcasejetpackcompose.feature.visibilitytracking.presentation.component.*
import com.br.showcasejetpackcompose.core.designsystem.ShowcaseJetpackComposeTheme

@Composable
fun ComponentsScreen() {
    val examples = listOf(
        ExampleModel(
            title = "Buttons",
            description = "Material 3 button variants",
            content = { ButtonsExample() }
        ),
        ExampleModel(
            title = "Cards",
            description = "Card styles for content grouping",
            content = { CardsExample() }
        ),
        ExampleModel(
            title = "Chips",
            description = "Compact elements for actions or filters",
            content = { ChipsExample() }
        )
    )
    ExampleGallery(examples)
}

@Composable
fun FoundationLayoutScreen() {
    val examples = listOf(
        ExampleModel(
            title = "Box",
            description = "Stack elements on top of each other",
            content = { BoxExample() }
        ),
        ExampleModel(
            title = "Column",
            description = "Vertical linear layout",
            content = { ColumnExample() }
        ),
        ExampleModel(
            title = "Row",
            description = "Horizontal linear layout",
            content = { RowExample() }
        ),
        ExampleModel(
            title = "Spacer",
            description = "Flexible empty space",
            content = { SpacerExample() }
        ),
        ExampleModel(
            title = "Grid",
            description = "LazyVerticalGrid for items",
            content = { GridExample() }
        )
    )
    ExampleGallery(examples)
}

@Composable
fun LayoutAppScreen() {
    val examples = listOf(
        ExampleModel(
            title = "Lists",
            description = "LazyColumn for efficient lists",
            content = { ListExample() }
        ),
        ExampleModel(
            title = "Flow Layout",
            description = "FlowRow for wrapping content",
            content = { FlowExample() }
        ),
        ExampleModel(
            title = "Adaptive Layout",
            description = "ListDetailPaneScaffold for multi-pane",
            content = { AdaptiveExample() }
        ),
        ExampleModel(
            title = "Intrinsic Size",
            description = "Width defined by children",
            content = { IntrinsicExample() }
        )
    )
    ExampleGallery(examples)
}

@Composable
fun TouchAndInputScreen() {
    val examples = listOf(
        ExampleModel(
            title = "Gestures",
            description = "Tap, Double Tap, Long Press, and Drag",
            content = { GestureExample() }
        )
    )
    ExampleGallery(examples)
}

@Composable
fun CategoryPlaceholder(name: String, color: Color) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(color)
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = name,
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onContainer(color)
        )
    }
}

@Preview(showBackground = true, name = "Category primary")
@Composable
private fun CategoryPlaceholderPrimaryPreview() {
    ShowcaseJetpackComposeTheme(dynamicColor = false) {
        Box(Modifier.height(200.dp)) {
            CategoryPlaceholder(
                name = "Primary",
                color = MaterialTheme.colorScheme.primaryContainer,
            )
        }
    }
}

@Preview(showBackground = true, name = "Category tertiary")
@Composable
private fun CategoryPlaceholderTertiaryPreview() {
    ShowcaseJetpackComposeTheme(dynamicColor = false) {
        Box(Modifier.height(200.dp)) {
            CategoryPlaceholder(
                name = "Tertiary",
                color = MaterialTheme.colorScheme.tertiaryContainer,
            )
        }
    }
}

@Preview(showBackground = true, name = "Category erro")
@Composable
private fun CategoryPlaceholderErrorPreview() {
    ShowcaseJetpackComposeTheme(dynamicColor = false) {
        Box(Modifier.height(200.dp)) {
            CategoryPlaceholder(
                name = "Erro",
                color = MaterialTheme.colorScheme.errorContainer,
            )
        }
    }
}

@Preview(showBackground = true, heightDp = 480, widthDp = 400, name = "Gestures screen")
@Composable
private fun TouchAndInputScreenPreview() {
    ShowcaseJetpackComposeTheme(dynamicColor = false) {
        TouchAndInputScreen()
    }
}

@Preview(showBackground = true, heightDp = 480, widthDp = 400, name = "Components screen")
@Composable
private fun ComponentsScreenPreview() {
    ShowcaseJetpackComposeTheme(dynamicColor = false) {
        ComponentsScreen()
    }
}

@Preview(showBackground = true, heightDp = 480, widthDp = 400, name = "Foundation screen")
@Composable
private fun FoundationLayoutScreenPreview() {
    ShowcaseJetpackComposeTheme(dynamicColor = false) {
        FoundationLayoutScreen()
    }
}

@Preview(showBackground = true, heightDp = 520, widthDp = 420, name = "Layout app screen")
@Composable
private fun LayoutAppScreenPreview() {
    ShowcaseJetpackComposeTheme(dynamicColor = false) {
        LayoutAppScreen()
    }
}

@Composable
fun ColorScheme.onContainer(containerColor: Color): Color {
    return when (containerColor) {
        primaryContainer -> onPrimaryContainer
        secondaryContainer -> onSecondaryContainer
        tertiaryContainer -> onTertiaryContainer
        errorContainer -> onErrorContainer
        else -> onSurface
    }
}
