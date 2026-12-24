package com.br.showcasejetpackcompose.feature.card.presentation.catalog

import com.br.showcasejetpackcompose.core.ui.ExampleModel
import com.br.showcasejetpackcompose.core.ui.Topic
import com.br.showcasejetpackcompose.feature.card.presentation.component.CardsExample

/** Registro do tópico no catálogo da Home ([com.br.showcasejetpackcompose.core.navigation.catalog]). */
val cardTopic = Topic(
    id = "card",
    title = "Card",
    examples = listOf(
        ExampleModel(
            title = "Cards",
            description = "Card styles for content grouping",
            content = { CardsExample() },
        ),
    ),
)
