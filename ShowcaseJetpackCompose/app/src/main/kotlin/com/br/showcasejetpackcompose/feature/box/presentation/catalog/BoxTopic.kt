package com.br.showcasejetpackcompose.feature.box.presentation.catalog

import com.br.showcasejetpackcompose.core.ui.ExampleModel
import com.br.showcasejetpackcompose.core.ui.Topic
import com.br.showcasejetpackcompose.feature.box.presentation.component.BoxExample

/** Registro do tópico no catálogo da Home ([com.br.showcasejetpackcompose.core.navigation.catalog]). */
val boxTopic = Topic(
    id = "box",
    title = "Box",
    examples = listOf(
        ExampleModel(
            title = "Box",
            description = "Stack elements on top of each other",
            content = { BoxExample() },
        ),
    ),
)
