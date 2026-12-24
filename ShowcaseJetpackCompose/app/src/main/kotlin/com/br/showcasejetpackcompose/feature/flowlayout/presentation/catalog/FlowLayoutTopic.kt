package com.br.showcasejetpackcompose.feature.flowlayout.presentation.catalog

import com.br.showcasejetpackcompose.core.ui.ExampleModel
import com.br.showcasejetpackcompose.core.ui.Topic
import com.br.showcasejetpackcompose.feature.flowlayout.presentation.component.FlowRowSimpleUsageExamplePreview
import com.br.showcasejetpackcompose.feature.flowlayout.presentation.component.BasicFlowRow
import com.br.showcasejetpackcompose.feature.flowlayout.presentation.component.FlowRowArrangementSpacedByDpValue
import com.br.showcasejetpackcompose.feature.flowlayout.presentation.component.FlowExample

/** Registro do tópico no catálogo da Home ([com.br.showcasejetpackcompose.core.navigation.catalog]). */
val flowLayoutTopic = Topic(
    id = "flowlayout",
    title = "Flow layout",
    examples = listOf(
        ExampleModel(
            title = "Flow Layout",
            description = "FlowRow for wrapping content",
            content = { FlowExample() },
        ),
        ExampleModel(
            title = "Flow Row Simple Usage",
            description = "FlowRowExample.kt",
            fullScreenSlide = true,
            content = { FlowRowSimpleUsageExamplePreview() },
        ),
        ExampleModel(
            title = "Basic Flow Row",
            description = "FlowRowExample.kt",
            fullScreenSlide = true,
            content = { BasicFlowRow() },
        ),
        ExampleModel(
            title = "Flow Row Arrangement Spaced By",
            description = "FlowRowExample.kt",
            fullScreenSlide = true,
            content = { FlowRowArrangementSpacedByDpValue() },
        ),
    ),
    notes = listOf("FlowLayoutAlternatingGrid.kt"),
)
