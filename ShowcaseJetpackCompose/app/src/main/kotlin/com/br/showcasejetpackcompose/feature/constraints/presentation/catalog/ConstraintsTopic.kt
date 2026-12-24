package com.br.showcasejetpackcompose.feature.constraints.presentation.catalog

import com.br.showcasejetpackcompose.core.ui.ExampleModel
import com.br.showcasejetpackcompose.core.ui.Topic
import com.br.showcasejetpackcompose.feature.constraints.presentation.component.ConstraintsExample

/** Registro do tópico no catálogo da Home ([com.br.showcasejetpackcompose.core.navigation.catalog]). */
val constraintsTopic = Topic(
    id = "constraints",
    title = "Constraints",
    examples = listOf(
        ExampleModel(
            title = "Constraints",
            description = "ConstraintsExample.kt",
            fullScreenSlide = true,
            content = { ConstraintsExample() },
        ),
    ),
)
