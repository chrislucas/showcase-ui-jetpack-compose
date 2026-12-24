package com.br.showcasejetpackcompose.feature.outputtransformation.presentation.catalog

import com.br.showcasejetpackcompose.core.ui.ExampleModel
import com.br.showcasejetpackcompose.core.ui.Topic
import com.br.showcasejetpackcompose.feature.outputtransformation.presentation.component.PhoneScreen

/** Registro do tópico no catálogo da Home ([com.br.showcasejetpackcompose.core.navigation.catalog]). */
val outputTransformationTopic = Topic(
    id = "outputtransformation",
    title = "OutputTransformation",
    examples = listOf(
        ExampleModel(
            title = "Phone mask (BR)",
            description = "PhoneScreen.kt",
            fullScreenSlide = true,
            content = { PhoneScreen(initialValue = "11987654321", mask = "(##) #####-####") },
        ),
        ExampleModel(
            title = "Phone mask (US)",
            description = "PhoneScreen.kt",
            fullScreenSlide = true,
            content = { PhoneScreen(initialValue = "1234567890", mask = "(###) ###-####") },
        ),
    ),
)
