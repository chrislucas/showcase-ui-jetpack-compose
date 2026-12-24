package com.br.showcasejetpackcompose.feature.row.presentation.catalog

import com.br.showcasejetpackcompose.core.ui.ExampleModel
import com.br.showcasejetpackcompose.core.ui.Topic
import com.br.showcasejetpackcompose.feature.row.presentation.component.RowExample

/** Registro do tópico no catálogo da Home ([com.br.showcasejetpackcompose.core.navigation.catalog]). */
val rowTopic = Topic(
    id = "row",
    title = "Row",
    examples = listOf(
        ExampleModel(
            title = "Row",
            description = "Horizontal linear layout",
            content = { RowExample() },
        ),
    ),
    notes = listOf("RowHorizontalArragment.kt"),
)
