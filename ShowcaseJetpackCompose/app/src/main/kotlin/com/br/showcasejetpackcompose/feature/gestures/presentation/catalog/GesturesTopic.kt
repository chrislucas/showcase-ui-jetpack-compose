package com.br.showcasejetpackcompose.feature.gestures.presentation.catalog

import com.br.showcasejetpackcompose.core.ui.ExampleModel
import com.br.showcasejetpackcompose.core.ui.Topic
import com.br.showcasejetpackcompose.feature.gestures.presentation.component.GestureExample

/** Registro do tópico no catálogo da Home ([com.br.showcasejetpackcompose.core.navigation.catalog]). */
val gesturesTopic = Topic(
    id = "gestures",
    title = "Gestures",
    examples = listOf(
        ExampleModel(
            title = "Gestures",
            description = "Tap, Double Tap, Long Press, and Drag",
            content = { GestureExample() },
        ),
    ),
)
