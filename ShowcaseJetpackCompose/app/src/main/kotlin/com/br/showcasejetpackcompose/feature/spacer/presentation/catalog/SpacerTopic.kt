package com.br.showcasejetpackcompose.feature.spacer.presentation.catalog

import com.br.showcasejetpackcompose.core.ui.ExampleModel
import com.br.showcasejetpackcompose.core.ui.Topic
import com.br.showcasejetpackcompose.feature.spacer.presentation.component.SpacerExample

/** Registro do tópico no catálogo da Home ([com.br.showcasejetpackcompose.core.navigation.catalog]). */
val spacerTopic = Topic(
    id = "spacer",
    title = "Spacer",
    examples = listOf(
        ExampleModel(
            title = "Spacer",
            description = "Flexible empty space",
            content = { SpacerExample() },
        ),
    ),
)
