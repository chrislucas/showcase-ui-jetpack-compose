package com.br.showcasejetpackcompose.feature.linebreak.presentation.catalog

import com.br.showcasejetpackcompose.core.ui.ExampleModel
import com.br.showcasejetpackcompose.core.ui.Topic
import com.br.showcasejetpackcompose.feature.linebreak.presentation.component.InsertLineBreakText

/** Registro do tópico no catálogo da Home ([com.br.showcasejetpackcompose.core.navigation.catalog]). */
val lineBreakTopic = Topic(
    id = "linebreak",
    title = "Line break",
    examples = listOf(
        ExampleModel(
            title = "Insert Line Break Text",
            description = "TextLineBreak.kt",
            fullScreenSlide = true,
            content = { InsertLineBreakText() },
        ),
    ),
    notes = listOf("TextCustomLineBreak.kt"),
)
