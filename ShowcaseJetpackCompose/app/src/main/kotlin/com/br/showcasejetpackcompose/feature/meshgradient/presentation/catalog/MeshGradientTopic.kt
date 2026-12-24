package com.br.showcasejetpackcompose.feature.meshgradient.presentation.catalog

import com.br.showcasejetpackcompose.core.ui.ExampleModel
import com.br.showcasejetpackcompose.core.ui.Topic
import com.br.showcasejetpackcompose.core.ui.TopicActivity
import com.br.showcasejetpackcompose.feature.meshgradient.presentation.component.MeshGradientSampleComponent
import com.br.showcasejetpackcompose.feature.meshgradient.presentation.screen.MeshGradientSampleActivity

/** Registro do tópico no catálogo da Home ([com.br.showcasejetpackcompose.core.navigation.catalog]). */
val meshGradientTopic = Topic(
    id = "meshgradient",
    title = "Mesh gradient",
    examples = listOf(
        ExampleModel(
            title = "Mesh Gradient Sample",
            description = "MeshGradients.kt",
            fullScreenSlide = true,
            content = { MeshGradientSampleComponent() },
        ),
    ),
    activities = listOf(
        TopicActivity(title = "Mesh Gradient", activity = MeshGradientSampleActivity::class),
    ),
    notes = listOf("AnimatedAuroraMeshBackground.kt"),
)
