package com.br.showcasejetpackcompose.feature.inputtransformation.presentation.catalog

import com.br.showcasejetpackcompose.core.ui.ExampleModel
import com.br.showcasejetpackcompose.core.ui.Topic
import com.br.showcasejetpackcompose.feature.inputtransformation.presentation.component.InputTextOnlyDigit
import com.br.showcasejetpackcompose.feature.inputtransformation.presentation.component.InputTextOnlyNumbersPreview
import com.br.showcasejetpackcompose.feature.inputtransformation.presentation.component.InputTransformationOnlyNumberMaxLength

/** Registro do tópico no catálogo da Home ([com.br.showcasejetpackcompose.core.navigation.catalog]). */
val inputTransformationTopic = Topic(
    id = "inputtransformation",
    title = "InputTransformation",
    examples = listOf(
        ExampleModel(
            title = "Input Text Only Numbers",
            description = "InputTextOnlyNumbers.kt",
            fullScreenSlide = true,
            content = { InputTextOnlyNumbersPreview() },
        ),
        ExampleModel(
            title = "Input Transformation Only Number Max Length",
            description = "InputTransformationOnlyNumberMaxLength.kt",
            fullScreenSlide = true,
            content = { InputTransformationOnlyNumberMaxLength() },
        ),
        ExampleModel(
            title = "Input Text Only Digit",
            description = "InputTransformationOnlyNumberMaxLength.kt",
            fullScreenSlide = true,
            content = { InputTextOnlyDigit() },
        ),
    ),
)
