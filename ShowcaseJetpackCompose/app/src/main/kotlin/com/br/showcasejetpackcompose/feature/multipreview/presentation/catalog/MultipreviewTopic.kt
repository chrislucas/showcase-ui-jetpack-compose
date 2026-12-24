package com.br.showcasejetpackcompose.feature.multipreview.presentation.catalog

import com.br.showcasejetpackcompose.core.ui.ExampleModel
import com.br.showcasejetpackcompose.core.ui.Topic
import com.br.showcasejetpackcompose.feature.multipreview.presentation.component.BoxPreview
import com.br.showcasejetpackcompose.feature.multipreview.presentation.component.Greeting

/** Registro do tópico no catálogo da Home ([com.br.showcasejetpackcompose.core.navigation.catalog]). */
val multipreviewTopic = Topic(
    id = "multipreview",
    title = "Multi-preview",
    examples = listOf(
        ExampleModel(
            title = "Box",
            description = "BoxComponent.kt",
            fullScreenSlide = true,
            content = { BoxPreview() },
        ),
        ExampleModel(
            title = "Greeting",
            description = "GreetingComponent.kt",
            fullScreenSlide = true,
            content = { Greeting() },
        ),
    ),
)
