package com.br.showcasejetpackcompose.feature.visualtransformation.presentation.catalog

import com.br.showcasejetpackcompose.core.ui.ExampleModel
import com.br.showcasejetpackcompose.core.ui.Topic
import com.br.showcasejetpackcompose.feature.visualtransformation.presentation.component.BrazilianCellphoneMaskStateBased
import com.br.showcasejetpackcompose.feature.visualtransformation.presentation.component.BrazilianCellphoneMaskValueBased
import com.br.showcasejetpackcompose.feature.visualtransformation.presentation.component.BrazilianCellphoneTextField

/** Registro do tópico no catálogo da Home ([com.br.showcasejetpackcompose.core.navigation.catalog]). */
val visualTransformationTopic = Topic(
    id = "visualtransformation",
    title = "VisualTransformation",
    examples = listOf(
        ExampleModel(
            title = "Brazilian Cellphone Mask State Based",
            description = "BrazilianCellphoneMaskStateBased.kt",
            fullScreenSlide = true,
            content = { BrazilianCellphoneMaskStateBased() },
        ),
        ExampleModel(
            title = "Brazilian Cellphone Mask Value Based",
            description = "BrazilianCellphoneMaskValueBased.kt",
            fullScreenSlide = true,
            content = { BrazilianCellphoneMaskValueBased() },
        ),
        ExampleModel(
            title = "Brazilian Cellphone Text Field",
            description = "BrazillianCellphoneTextField.kt",
            fullScreenSlide = true,
            content = { BrazilianCellphoneTextField() },
        ),
    ),
)
