package com.br.showcasejetpackcompose.feature.intrinsics.presentation.catalog

import com.br.showcasejetpackcompose.core.ui.ExampleModel
import com.br.showcasejetpackcompose.core.ui.Topic
import com.br.showcasejetpackcompose.feature.intrinsics.presentation.component.IntrinsicExample

/** Registro do tópico no catálogo da Home ([com.br.showcasejetpackcompose.core.navigation.catalog]). */
val intrinsicsTopic = Topic(
    id = "intrinsics",
    title = "Intrinsics",
    examples = listOf(
        ExampleModel(
            title = "Intrinsic Size",
            description = "Width defined by children",
            content = { IntrinsicExample() },
        ),
    ),
)
