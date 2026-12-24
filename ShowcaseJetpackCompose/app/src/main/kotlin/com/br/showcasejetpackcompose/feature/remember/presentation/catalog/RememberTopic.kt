package com.br.showcasejetpackcompose.feature.remember.presentation.catalog

import com.br.showcasejetpackcompose.core.ui.ExampleModel
import com.br.showcasejetpackcompose.core.ui.Topic
import com.br.showcasejetpackcompose.feature.remember.presentation.component.RememberProfileScreen

/** Registro do tópico no catálogo da Home ([com.br.showcasejetpackcompose.core.navigation.catalog]). */
val rememberTopic = Topic(
    id = "remember",
    title = "Remember",
    examples = listOf(
        ExampleModel(
            title = "Remember Profile",
            description = "RememberComponent.kt",
            fullScreenSlide = true,
            content = { RememberProfileScreen() },
        ),
    ),
)
