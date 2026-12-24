package com.br.showcasejetpackcompose.feature.button.presentation.catalog

import com.br.showcasejetpackcompose.core.ui.ExampleModel
import com.br.showcasejetpackcompose.core.ui.Topic
import com.br.showcasejetpackcompose.feature.button.presentation.component.ButtonsExample

/** Registro do tópico no catálogo da Home ([com.br.showcasejetpackcompose.core.navigation.catalog]). */
val buttonTopic = Topic(
    id = "button",
    title = "Button",
    examples = listOf(
        ExampleModel(
            title = "Buttons",
            description = "Material 3 button variants",
            content = { ButtonsExample() },
        ),
    ),
)
