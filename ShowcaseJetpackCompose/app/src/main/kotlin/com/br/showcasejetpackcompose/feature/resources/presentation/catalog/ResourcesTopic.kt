package com.br.showcasejetpackcompose.feature.resources.presentation.catalog

import com.br.showcasejetpackcompose.core.ui.ExampleModel
import com.br.showcasejetpackcompose.core.ui.Topic
import com.br.showcasejetpackcompose.feature.resources.presentation.component.ResourcesExample

/** Registro do tópico no catálogo da Home ([com.br.showcasejetpackcompose.core.navigation.catalog]). */
val resourcesTopic = Topic(
    id = "resources",
    title = "Resources",
    examples = listOf(
        ExampleModel(
            title = "Resources",
            description = "ResourcesExample.kt",
            fullScreenSlide = true,
            content = { ResourcesExample() },
        ),
    ),
)
