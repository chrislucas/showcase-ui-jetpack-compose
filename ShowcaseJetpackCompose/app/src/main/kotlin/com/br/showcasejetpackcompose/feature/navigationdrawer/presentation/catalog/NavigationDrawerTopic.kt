package com.br.showcasejetpackcompose.feature.navigationdrawer.presentation.catalog

import com.br.showcasejetpackcompose.core.ui.ActivityLink
import com.br.showcasejetpackcompose.core.ui.ExampleModel
import com.br.showcasejetpackcompose.core.ui.Topic
import com.br.showcasejetpackcompose.feature.navigationdrawer.presentation.component.DismissibleNavigationDrawerSlotPreview
import com.br.showcasejetpackcompose.feature.navigationdrawer.presentation.component.ModalDrawerControlBehavior
import com.br.showcasejetpackcompose.feature.navigationdrawer.presentation.component.ModalDrawerDemoComponentPreview
import com.br.showcasejetpackcompose.feature.navigationdrawer.presentation.component.ModalDrawerSlotGroupNavNavigationDrawerPreview
import com.br.showcasejetpackcompose.feature.navigationdrawer.presentation.component.ModalNavigationDrawerSlotPreview
import com.br.showcasejetpackcompose.feature.navigationdrawer.presentation.component.PermanentNavigationDrawerSlotPreview
import com.br.showcasejetpackcompose.feature.navigationdrawer.presentation.component.ResponsiveAppCompactPreview
import com.br.showcasejetpackcompose.feature.navigationdrawer.presentation.component.ResponsiveAppExpandedPreview
import com.br.showcasejetpackcompose.feature.navigationdrawer.presentation.component.ResponsiveAppPreview
import com.br.showcasejetpackcompose.feature.navigationdrawer.presentation.component.ScreenContentPreview
import com.br.showcasejetpackcompose.feature.navigationdrawer.presentation.screen.ResponsiveNavigationDrawerActivity

/** Registro do tópico no catálogo da Home ([com.br.showcasejetpackcompose.core.navigation.catalog]). */
val navigationDrawerTopic = Topic(
    id = "navigationdrawer",
    title = "Navigation drawer",
    examples = listOf(
        ExampleModel(
            title = "Modal Drawer Control Behavior",
            description = "ControlBehaviorNavigationDrawer.kt",
            fullScreenSlide = true,
            content = { ModalDrawerControlBehavior() },
        ),
        ExampleModel(
            title = "Screen Content",
            description = "ResponsiveNavigationDrawer.kt",
            fullScreenSlide = true,
            content = { ScreenContentPreview() },
        ),
        ExampleModel(
            title = "Responsive App Compact",
            description = "ResponsiveNavigationDrawer.kt",
            fullScreenSlide = true,
            content = { ResponsiveAppCompactPreview() },
        ),
        ExampleModel(
            title = "Responsive App Expanded",
            description = "ResponsiveNavigationDrawer.kt",
            fullScreenSlide = true,
            content = { ResponsiveAppExpandedPreview() },
        ),
        ExampleModel(
            title = "Responsive App",
            description = "ResponsiveNavigationDrawer.kt",
            fullScreenSlide = true,
            content = { ResponsiveAppPreview() },
        ),
        ExampleModel(
            title = "Modal Navigation Drawer Slot",
            description = "ModalNavigationDrawerSlot.kt",
            fullScreenSlide = true,
            content = { ModalNavigationDrawerSlotPreview() },
        ),
        ExampleModel(
            title = "Modal Drawer Slot Group Nav",
            description = "ModalNavigationDrawerSlot.kt",
            fullScreenSlide = true,
            content = { ModalDrawerSlotGroupNavNavigationDrawerPreview() },
        ),
        ExampleModel(
            title = "Modal Drawer Demo",
            description = "ModalNavigationDrawer.kt",
            fullScreenSlide = true,
            content = { ModalDrawerDemoComponentPreview() },
        ),
        ExampleModel(
            title = "Permanent Navigation Drawer Slot",
            description = "StandardNavigationDrawer.kt",
            fullScreenSlide = true,
            content = { PermanentNavigationDrawerSlotPreview() },
        ),
        ExampleModel(
            title = "Dismissible Navigation Drawer Slot",
            description = "StandardNavigationDrawer.kt",
            fullScreenSlide = true,
            content = { DismissibleNavigationDrawerSlotPreview() },
        ),
    ),
    activities = listOf(
        ActivityLink(title = "Responsive Navigation Drawer", activity = ResponsiveNavigationDrawerActivity::class),
    ),
    notes = listOf(
        "DynamicScreenNavigation.kt",
        "MediumCaseNavigationDrawer.kt",
        "NavDrawerWithNavHost.kt",
        "NavDrawerWithNavigationApi.kt",
        "NavigationDrawerExample.kt"
    ),
)
