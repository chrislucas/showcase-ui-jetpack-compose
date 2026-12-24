package com.br.showcasejetpackcompose.feature.labs.neonindication.presentation.catalog

import com.br.showcasejetpackcompose.core.ui.ExampleModel
import com.br.showcasejetpackcompose.core.ui.Topic
import com.br.showcasejetpackcompose.feature.labs.neonindication.presentation.component.DrawModifierNodeSample

/** Registro do tópico no catálogo da Home ([com.br.showcasejetpackcompose.core.navigation.catalog]). */
val neonIndicationTopic = Topic(
    id = "neonindication",
    title = "Neon indication",
    examples = listOf(
        ExampleModel(
            title = "Draw Modifier Node",
            description = "NeonBorderIndication.kt",
            fullScreenSlide = true,
            content = { DrawModifierNodeSample() },
        ),
    ),
)
