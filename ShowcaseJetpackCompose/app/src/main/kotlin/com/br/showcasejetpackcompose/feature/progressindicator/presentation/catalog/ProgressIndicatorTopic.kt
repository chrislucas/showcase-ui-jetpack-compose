package com.br.showcasejetpackcompose.feature.progressindicator.presentation.catalog

import com.br.showcasejetpackcompose.core.ui.ExampleModel
import com.br.showcasejetpackcompose.core.ui.Topic
import com.br.showcasejetpackcompose.feature.progressindicator.presentation.component.ProgressIndicatorExample

/** Registro do tópico no catálogo da Home ([com.br.showcasejetpackcompose.core.navigation.catalog]). */
val progressIndicatorTopic = Topic(
    id = "progressindicator",
    title = "Progress indicator",
    examples = listOf(
        ExampleModel(
            title = "Progress Indicator",
            description = "ProgressIndicatorExample.kt",
            fullScreenSlide = true,
            content = { ProgressIndicatorExample() },
        ),
    ),
)
