package com.br.showcasejetpackcompose.feature.divider.presentation.catalog

import com.br.showcasejetpackcompose.core.ui.ExampleModel
import com.br.showcasejetpackcompose.core.ui.Topic
import com.br.showcasejetpackcompose.feature.divider.presentation.component.DividerExample

/** Registro do tópico no catálogo da Home ([com.br.showcasejetpackcompose.core.navigation.catalog]). */
val dividerTopic = Topic(
    id = "divider",
    title = "Divider",
    examples = listOf(
        ExampleModel(
            title = "Divider",
            description = "DividerExample.kt",
            fullScreenSlide = true,
            content = { DividerExample() },
        ),
    ),
)
