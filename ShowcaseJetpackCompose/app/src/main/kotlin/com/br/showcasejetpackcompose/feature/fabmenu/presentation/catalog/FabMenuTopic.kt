package com.br.showcasejetpackcompose.feature.fabmenu.presentation.catalog

import com.br.showcasejetpackcompose.core.ui.ExampleModel
import com.br.showcasejetpackcompose.core.ui.Topic
import com.br.showcasejetpackcompose.feature.fabmenu.presentation.component.ExpandableFabMenuExpanded
import com.br.showcasejetpackcompose.feature.fabmenu.presentation.component.ExpandableFabMenuNonExpanded
import com.br.showcasejetpackcompose.feature.fabmenu.presentation.component.StatefulExpandableFabMenuScreen
import com.br.showcasejetpackcompose.feature.fabmenu.presentation.component.StatefulMainScreenExpandableFloatingMenu

/** Registro do tópico no catálogo da Home ([com.br.showcasejetpackcompose.core.navigation.catalog]). */
val fabMenuTopic = Topic(
    id = "fabmenu",
    title = "FAB menu",
    examples = listOf(
        ExampleModel(
            title = "Stateful Expandable Fab Menu",
            description = "StatefulExpandableFabMenuScreen.kt",
            fullScreenSlide = true,
            content = { StatefulExpandableFabMenuScreen() },
        ),
        ExampleModel(
            title = "Expandable Fab Menu Expanded",
            description = "StatefulExpandableFabMenuScreen.kt",
            fullScreenSlide = true,
            content = { ExpandableFabMenuExpanded() },
        ),
        ExampleModel(
            title = "Expandable Fab Menu Non Expanded",
            description = "StatefulExpandableFabMenuScreen.kt",
            fullScreenSlide = true,
            content = { ExpandableFabMenuNonExpanded() },
        ),
        ExampleModel(
            title = "Stateful Main Screen Expandable Floating Menu",
            description = "StatefulMainScreenFloatMenu.kt",
            fullScreenSlide = true,
            content = { StatefulMainScreenExpandableFloatingMenu() },
        ),
    ),
)
