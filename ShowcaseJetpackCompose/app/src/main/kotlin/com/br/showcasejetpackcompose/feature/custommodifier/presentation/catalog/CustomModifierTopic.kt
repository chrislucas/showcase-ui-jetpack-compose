package com.br.showcasejetpackcompose.feature.custommodifier.presentation.catalog

import com.br.showcasejetpackcompose.core.ui.ExampleModel
import com.br.showcasejetpackcompose.core.ui.Topic
import com.br.showcasejetpackcompose.feature.custommodifier.presentation.component.CustomModifiersExample

/** Registro do tópico no catálogo da Home ([com.br.showcasejetpackcompose.core.navigation.catalog]). */
val customModifierTopic = Topic(
    id = "custommodifier",
    title = "Custom modifier",
    examples = listOf(
        ExampleModel(
            title = "Custom Modifiers",
            description = "CustomModifiersExample.kt",
            fullScreenSlide = true,
            content = { CustomModifiersExample() },
        ),
    ),
)
