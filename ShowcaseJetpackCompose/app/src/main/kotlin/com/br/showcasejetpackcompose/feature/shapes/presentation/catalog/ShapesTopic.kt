package com.br.showcasejetpackcompose.feature.shapes.presentation.catalog

import com.br.showcasejetpackcompose.core.ui.ExampleModel
import com.br.showcasejetpackcompose.core.ui.Topic
import com.br.showcasejetpackcompose.feature.shapes.presentation.component.HexagonShape

/** Registro do tópico no catálogo da Home ([com.br.showcasejetpackcompose.core.navigation.catalog]). */
val shapesTopic = Topic(
    id = "shapes",
    title = "Shapes",
    examples = listOf(
        ExampleModel(
            title = "Hexagon Shape",
            description = "ShapesInCompose.kt",
            fullScreenSlide = true,
            content = { HexagonShape() },
        ),
    ),
)
