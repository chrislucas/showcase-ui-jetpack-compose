package com.br.showcasejetpackcompose.feature.grid.presentation.catalog

import com.br.showcasejetpackcompose.core.ui.ExampleModel
import com.br.showcasejetpackcompose.core.ui.Topic
import com.br.showcasejetpackcompose.feature.grid.presentation.component.GridExample

/** Registro do tópico no catálogo da Home ([com.br.showcasejetpackcompose.core.navigation.catalog]). */
val gridTopic = Topic(
    id = "grid",
    title = "Grid",
    examples = listOf(
        ExampleModel(
            title = "Grid",
            description = "LazyVerticalGrid for items",
            content = { GridExample() },
        ),
    ),
)
