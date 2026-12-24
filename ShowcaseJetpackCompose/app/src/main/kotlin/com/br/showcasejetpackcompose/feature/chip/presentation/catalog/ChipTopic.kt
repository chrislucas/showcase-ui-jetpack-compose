package com.br.showcasejetpackcompose.feature.chip.presentation.catalog

import com.br.showcasejetpackcompose.core.ui.ExampleModel
import com.br.showcasejetpackcompose.core.ui.Topic
import com.br.showcasejetpackcompose.feature.chip.presentation.component.ChipsExample

/** Registro do tópico no catálogo da Home ([com.br.showcasejetpackcompose.core.navigation.catalog]). */
val chipTopic = Topic(
    id = "chip",
    title = "Chip",
    examples = listOf(
        ExampleModel(
            title = "Chips",
            description = "Compact elements for actions or filters",
            content = { ChipsExample() },
        ),
    ),
)
