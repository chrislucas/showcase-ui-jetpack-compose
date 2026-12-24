package com.br.showcasejetpackcompose.feature.flexbox.presentation.catalog

import com.br.showcasejetpackcompose.core.ui.ExampleModel
import com.br.showcasejetpackcompose.core.ui.Topic
import com.br.showcasejetpackcompose.feature.flexbox.presentation.component.FlexBoxExample

/** Registro do tópico no catálogo da Home ([com.br.showcasejetpackcompose.core.navigation.catalog]). */
val flexBoxTopic = Topic(
    id = "flexbox",
    title = "FlexBox",
    examples = listOf(
        ExampleModel(
            title = "Flex Box",
            description = "FlexBoxExample.kt",
            fullScreenSlide = true,
            content = { FlexBoxExample() },
        ),
    ),
)
