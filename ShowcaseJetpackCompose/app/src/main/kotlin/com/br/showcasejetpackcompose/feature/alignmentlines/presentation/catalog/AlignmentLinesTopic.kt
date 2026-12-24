package com.br.showcasejetpackcompose.feature.alignmentlines.presentation.catalog

import com.br.showcasejetpackcompose.core.ui.ExampleModel
import com.br.showcasejetpackcompose.core.ui.Topic
import com.br.showcasejetpackcompose.feature.alignmentlines.presentation.component.AlignmentLinesExample

/** Registro do tópico no catálogo da Home ([com.br.showcasejetpackcompose.core.navigation.catalog]). */
val alignmentLinesTopic = Topic(
    id = "alignmentlines",
    title = "Alignment lines",
    examples = listOf(
        ExampleModel(
            title = "Alignment Lines",
            description = "AlignmentLinesExample.kt",
            fullScreenSlide = true,
            content = { AlignmentLinesExample() },
        ),
    ),
)
