package com.br.showcasejetpackcompose.feature.adaptive.presentation.catalog

import com.br.showcasejetpackcompose.core.ui.ExampleModel
import com.br.showcasejetpackcompose.core.ui.Topic
import com.br.showcasejetpackcompose.feature.adaptive.presentation.component.AdaptiveExample
import com.br.showcasejetpackcompose.feature.adaptive.presentation.component.AdaptiveGridExample

/** Registro do tópico no catálogo da Home ([com.br.showcasejetpackcompose.core.navigation.catalog]). */
val adaptiveTopic = Topic(
    id = "adaptive",
    title = "Adaptive",
    examples = listOf(
        ExampleModel(
            title = "Adaptive Layout",
            description = "ListDetailPaneScaffold for multi-pane",
            content = { AdaptiveExample() },
        ),
        ExampleModel(
            title = "Adaptive Grid",
            description = "AdaptiveGridExample.kt",
            fullScreenSlide = true,
            content = { AdaptiveGridExample() },
        ),
    ),
)
