package com.br.showcasejetpackcompose.feature.radiobutton.presentation.catalog

import com.br.showcasejetpackcompose.core.ui.ExampleModel
import com.br.showcasejetpackcompose.core.ui.Topic
import com.br.showcasejetpackcompose.feature.radiobutton.presentation.component.RadioButtonExample

/** Registro do tópico no catálogo da Home ([com.br.showcasejetpackcompose.core.navigation.catalog]). */
val radioButtonTopic = Topic(
    id = "radiobutton",
    title = "Radio button",
    examples = listOf(
        ExampleModel(
            title = "Radio Button",
            description = "RadioButtonExample.kt",
            fullScreenSlide = true,
            content = { RadioButtonExample() },
        ),
    ),
)
