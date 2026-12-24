package com.br.showcasejetpackcompose.feature.clickable.presentation.catalog

import com.br.showcasejetpackcompose.core.ui.ExampleModel
import com.br.showcasejetpackcompose.core.ui.Topic
import com.br.showcasejetpackcompose.feature.clickable.presentation.component.CustomScaleClickableBox

/** Registro do tópico no catálogo da Home ([com.br.showcasejetpackcompose.core.navigation.catalog]). */
val clickableTopic = Topic(
    id = "clickable",
    title = "Clickable",
    examples = listOf(
        ExampleModel(
            title = "Custom Scale Clickable Box",
            description = "CustomScaleClickableBox.kt",
            fullScreenSlide = true,
            content = { CustomScaleClickableBox() },
        ),
    ),
)
