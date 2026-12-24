package com.br.showcasejetpackcompose.feature.menu.presentation.catalog

import com.br.showcasejetpackcompose.core.ui.ExampleModel
import com.br.showcasejetpackcompose.core.ui.Topic
import com.br.showcasejetpackcompose.feature.menu.presentation.component.MenusExample

/** Registro do tópico no catálogo da Home ([com.br.showcasejetpackcompose.core.navigation.catalog]). */
val menuTopic = Topic(
    id = "menu",
    title = "Menu",
    examples = listOf(
        ExampleModel(
            title = "Menus",
            description = "MenusExample.kt",
            fullScreenSlide = true,
            content = { MenusExample() },
        ),
    ),
)
