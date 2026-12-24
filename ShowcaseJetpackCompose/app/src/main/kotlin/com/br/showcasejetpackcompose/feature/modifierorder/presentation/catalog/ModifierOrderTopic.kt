package com.br.showcasejetpackcompose.feature.modifierorder.presentation.catalog

import com.br.showcasejetpackcompose.core.ui.ExampleModel
import com.br.showcasejetpackcompose.core.ui.Topic
import com.br.showcasejetpackcompose.feature.modifierorder.presentation.component.ModifierOrderExample

/** Registro do tópico no catálogo da Home ([com.br.showcasejetpackcompose.core.navigation.catalog]). */
val modifierOrderTopic = Topic(
    id = "modifierorder",
    title = "Modifier order",
    examples = listOf(
        ExampleModel(
            title = "Modifier Order",
            description = "ModifierOrderExample.kt",
            fullScreenSlide = true,
            content = { ModifierOrderExample() },
        ),
    ),
)
