package com.br.showcasejetpackcompose.feature.lists.presentation.catalog

import com.br.showcasejetpackcompose.core.ui.ExampleModel
import com.br.showcasejetpackcompose.core.ui.Topic
import com.br.showcasejetpackcompose.feature.lists.presentation.component.ListExample

/** Registro do tópico no catálogo da Home ([com.br.showcasejetpackcompose.core.navigation.catalog]). */
val listsTopic = Topic(
    id = "lists",
    title = "Lists",
    examples = listOf(
        ExampleModel(
            title = "Lists",
            description = "LazyColumn for efficient lists",
            content = { ListExample() },
        ),
    ),
)
