package com.br.showcasejetpackcompose.feature.indication.presentation.catalog

import com.br.showcasejetpackcompose.core.ui.ExampleModel
import com.br.showcasejetpackcompose.core.ui.Topic
import com.br.showcasejetpackcompose.feature.indication.presentation.component.CustomIndicatorScreen

/** Registro do tópico no catálogo da Home ([com.br.showcasejetpackcompose.core.navigation.catalog]). */
val indicationTopic = Topic(
    id = "indication",
    title = "Indication",
    examples = listOf(
        ExampleModel(
            title = "Custom Indicator",
            description = "IndicationNodeFactory.kt",
            fullScreenSlide = true,
            content = { CustomIndicatorScreen() },
        ),
    ),
)
