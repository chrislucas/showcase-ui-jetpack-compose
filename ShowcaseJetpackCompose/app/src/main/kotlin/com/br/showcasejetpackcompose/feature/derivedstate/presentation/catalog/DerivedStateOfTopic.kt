package com.br.showcasejetpackcompose.feature.derivedstate.presentation.catalog

import com.br.showcasejetpackcompose.core.ui.ExampleModel
import com.br.showcasejetpackcompose.core.ui.Topic
import com.br.showcasejetpackcompose.feature.derivedstate.presentation.component.StateConditionedComponent

/** Registro do tópico no catálogo da Home ([com.br.showcasejetpackcompose.core.navigation.catalog]). */
val derivedStateOfTopic = Topic(
    id = "derivedstate",
    title = "derivedStateOf",
    examples = listOf(
        ExampleModel(
            title = "State Conditioned",
            description = "StateConditionedComponent.kt",
            fullScreenSlide = true,
            content = { StateConditionedComponent() },
        ),
    ),
)
