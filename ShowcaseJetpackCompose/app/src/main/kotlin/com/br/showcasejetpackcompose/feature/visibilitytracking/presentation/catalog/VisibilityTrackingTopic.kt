package com.br.showcasejetpackcompose.feature.visibilitytracking.presentation.catalog

import com.br.showcasejetpackcompose.core.ui.ExampleModel
import com.br.showcasejetpackcompose.core.ui.Topic
import com.br.showcasejetpackcompose.feature.visibilitytracking.presentation.component.VisibilityTrackingExample

/** Registro do tópico no catálogo da Home ([com.br.showcasejetpackcompose.core.navigation.catalog]). */
val visibilityTrackingTopic = Topic(
    id = "visibilitytracking",
    title = "Visibility tracking",
    examples = listOf(
        ExampleModel(
            title = "Visibility Tracking",
            description = "VisibilityTrackingExample.kt",
            fullScreenSlide = true,
            content = { VisibilityTrackingExample() },
        ),
    ),
)
