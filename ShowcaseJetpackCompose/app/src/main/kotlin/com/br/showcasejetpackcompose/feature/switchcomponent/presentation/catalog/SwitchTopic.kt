package com.br.showcasejetpackcompose.feature.switchcomponent.presentation.catalog

import com.br.showcasejetpackcompose.core.ui.ExampleModel
import com.br.showcasejetpackcompose.core.ui.Topic
import com.br.showcasejetpackcompose.feature.switchcomponent.presentation.component.SwitchExample

/** Registro do tópico no catálogo da Home ([com.br.showcasejetpackcompose.core.navigation.catalog]). */
val switchTopic = Topic(
    id = "switchcomponent",
    title = "Switch",
    examples = listOf(
        ExampleModel(
            title = "Switch",
            description = "SwitchExample.kt",
            fullScreenSlide = true,
            content = { SwitchExample() },
        ),
    ),
)
