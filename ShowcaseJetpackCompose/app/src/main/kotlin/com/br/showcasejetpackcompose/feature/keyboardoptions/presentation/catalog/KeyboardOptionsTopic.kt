package com.br.showcasejetpackcompose.feature.keyboardoptions.presentation.catalog

import com.br.showcasejetpackcompose.core.ui.ExampleModel
import com.br.showcasejetpackcompose.core.ui.Topic
import com.br.showcasejetpackcompose.feature.keyboardoptions.presentation.component.AllKeyBoardOptions

/** Registro do tópico no catálogo da Home ([com.br.showcasejetpackcompose.core.navigation.catalog]). */
val keyboardOptionsTopic = Topic(
    id = "keyboardoptions",
    title = "Keyboard options",
    examples = listOf(
        ExampleModel(
            title = "All Key Board Options",
            description = "OutlinedTextFieldKeyboardOptions.kt",
            fullScreenSlide = true,
            content = { AllKeyBoardOptions() },
        ),
    ),
)
