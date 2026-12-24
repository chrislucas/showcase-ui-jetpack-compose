package com.br.showcasejetpackcompose.feature.autosize.presentation.catalog

import com.br.showcasejetpackcompose.core.ui.ExampleModel
import com.br.showcasejetpackcompose.core.ui.Topic
import com.br.showcasejetpackcompose.feature.autosize.presentation.component.AutoSizingBasicText
import com.br.showcasejetpackcompose.feature.autosize.presentation.component.BasicTextAutoSize

/** Registro do tópico no catálogo da Home ([com.br.showcasejetpackcompose.core.navigation.catalog]). */
val autoSizeTopic = Topic(
    id = "autosize",
    title = "Auto size",
    examples = listOf(
        ExampleModel(
            title = "Basic Text Auto Size",
            description = "BasicTextAutoSize.kt",
            fullScreenSlide = true,
            content = { BasicTextAutoSize() },
        ),
        ExampleModel(
            title = "Auto Sizing Basic Text",
            description = "BasicTextAutoSize.kt",
            fullScreenSlide = true,
            content = { AutoSizingBasicText() },
        ),
    ),
    notes = listOf("AutoSizingText.kt"),
)
