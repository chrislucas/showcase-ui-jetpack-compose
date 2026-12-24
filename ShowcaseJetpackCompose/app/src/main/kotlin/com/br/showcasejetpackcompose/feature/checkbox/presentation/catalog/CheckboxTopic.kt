package com.br.showcasejetpackcompose.feature.checkbox.presentation.catalog

import com.br.showcasejetpackcompose.core.ui.ExampleModel
import com.br.showcasejetpackcompose.core.ui.Topic
import com.br.showcasejetpackcompose.feature.checkbox.presentation.component.CheckboxExample

/** Registro do tópico no catálogo da Home ([com.br.showcasejetpackcompose.core.navigation.catalog]). */
val checkboxTopic = Topic(
    id = "checkbox",
    title = "Checkbox",
    examples = listOf(
        ExampleModel(
            title = "Checkbox",
            description = "CheckboxExample.kt",
            fullScreenSlide = true,
            content = { CheckboxExample() },
        ),
    ),
)
