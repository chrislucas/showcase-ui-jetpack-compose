package com.br.showcasejetpackcompose.feature.bottomsheet.presentation.catalog

import com.br.showcasejetpackcompose.core.ui.ExampleModel
import com.br.showcasejetpackcompose.core.ui.Topic
import com.br.showcasejetpackcompose.feature.bottomsheet.presentation.component.ModalBottomSheetComponent
import com.br.showcasejetpackcompose.feature.bottomsheet.presentation.component.PartialBottomSheetComponent

/** Registro do tópico no catálogo da Home ([com.br.showcasejetpackcompose.core.navigation.catalog]). */
val bottomSheetTopic = Topic(
    id = "bottomsheet",
    title = "Bottom sheet",
    examples = listOf(
        ExampleModel(
            title = "Modal Bottom Sheet",
            description = "ModalBottomSheetExample.kt",
            fullScreenSlide = true,
            content = { ModalBottomSheetComponent() },
        ),
        ExampleModel(
            title = "Partial Bottom Sheet",
            description = "PartialBottomSheet.kt",
            fullScreenSlide = true,
            content = { PartialBottomSheetComponent() },
        ),
    ),
    notes = listOf("AdaptiveScrollForm.kt", "FluidAnimatedTransitionOnRotation.kt"),
)
