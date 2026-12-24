package com.br.showcasejetpackcompose.feature.snapshot.presentation.catalog

import com.br.showcasejetpackcompose.core.ui.ExampleModel
import com.br.showcasejetpackcompose.core.ui.Topic
import com.br.showcasejetpackcompose.feature.snapshot.presentation.component.CartComponentPreview

/** Registro do tópico no catálogo da Home ([com.br.showcasejetpackcompose.core.navigation.catalog]). */
val snapshotTopic = Topic(
    id = "snapshot",
    title = "Snapshot",
    examples = listOf(
        ExampleModel(
            title = "Cart Component",
            description = "SnapshotStateMap.kt",
            fullScreenSlide = true,
            content = { CartComponentPreview() },
        ),
    ),
    notes = listOf("ImproveAppPerformance.kt", "SnapshotStateList.kt", "SnapshotSystem.kt"),
)
