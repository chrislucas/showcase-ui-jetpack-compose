package com.br.showcasejetpackcompose.feature.tooltip.presentation.catalog

import com.br.showcasejetpackcompose.core.ui.ExampleModel
import com.br.showcasejetpackcompose.core.ui.Topic
import com.br.showcasejetpackcompose.feature.tooltip.presentation.component.TooltipExample

/** Registro do tópico no catálogo da Home ([com.br.showcasejetpackcompose.core.navigation.catalog]). */
val tooltipTopic = Topic(
    id = "tooltip",
    title = "Tooltip",
    examples = listOf(
        ExampleModel(
            title = "Tooltip",
            description = "TooltipExample.kt",
            fullScreenSlide = true,
            content = { TooltipExample() },
        ),
    ),
)
