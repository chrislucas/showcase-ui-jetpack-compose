package com.br.showcasejetpackcompose.feature.dialog.presentation.catalog

import com.br.showcasejetpackcompose.core.ui.ExampleModel
import com.br.showcasejetpackcompose.core.ui.Topic
import com.br.showcasejetpackcompose.feature.dialog.presentation.component.DialogExample

/** Registro do tópico no catálogo da Home ([com.br.showcasejetpackcompose.core.navigation.catalog]). */
val dialogTopic = Topic(
    id = "dialog",
    title = "Dialog",
    examples = listOf(
        ExampleModel(
            title = "Dialog",
            description = "DialogExample.kt",
            fullScreenSlide = true,
            content = { DialogExample() },
        ),
    ),
)
