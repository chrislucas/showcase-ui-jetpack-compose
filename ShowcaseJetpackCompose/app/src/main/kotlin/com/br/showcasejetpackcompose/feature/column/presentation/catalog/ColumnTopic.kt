package com.br.showcasejetpackcompose.feature.column.presentation.catalog

import com.br.showcasejetpackcompose.core.ui.ExampleModel
import com.br.showcasejetpackcompose.core.ui.Topic
import com.br.showcasejetpackcompose.feature.column.presentation.component.ColumnExample

/** Registro do tópico no catálogo da Home ([com.br.showcasejetpackcompose.core.navigation.catalog]). */
val columnTopic = Topic(
    id = "column",
    title = "Column",
    examples = listOf(
        ExampleModel(
            title = "Column",
            description = "Vertical linear layout",
            content = { ColumnExample() },
        ),
    ),
)
