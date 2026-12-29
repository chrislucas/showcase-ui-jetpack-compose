package com.br.showcasejetpackcompose.feature.labs.lifecycleaware.presentation.catalog

import com.br.showcasejetpackcompose.core.ui.ActivityLink
import com.br.showcasejetpackcompose.core.ui.ExampleModel
import com.br.showcasejetpackcompose.core.ui.Topic
import com.br.showcasejetpackcompose.feature.labs.lifecycleaware.presentation.component.CollectEffectSample
import com.br.showcasejetpackcompose.feature.labs.lifecycleaware.presentation.component.ComponentLifecycleAwareSample
import com.br.showcasejetpackcompose.feature.labs.lifecycleaware.presentation.component.LifecycleEventsSample
import com.br.showcasejetpackcompose.feature.labs.lifecycleaware.presentation.component.LifecycleStateOrderSample
import com.br.showcasejetpackcompose.feature.labs.lifecycleaware.presentation.component.OriginalVsImprovedSample
import com.br.showcasejetpackcompose.feature.labs.lifecycleaware.presentation.screen.LocationMapActivity

/** Registro do tópico no catálogo da Home ([com.br.showcasejetpackcompose.core.navigation.catalog]). */
val lifecycleAwareTopic = Topic(
    id = "lifecycleaware",
    title = "Lifecycle aware",
    examples = listOf(
        ExampleModel(
            title = "Lifecycle State Order",
            description = "LifecycleStateOrderSample.kt",
            fullScreenSlide = true,
            content = { LifecycleStateOrderSample() },
        ),
        ExampleModel(
            title = "Lifecycle Events",
            description = "LifecycleEventsSample.kt",
            fullScreenSlide = true,
            content = { LifecycleEventsSample() },
        ),
        ExampleModel(
            title = "Component Lifecycle Aware",
            description = "ComponentLifecycleAwareSample.kt",
            fullScreenSlide = true,
            content = { ComponentLifecycleAwareSample() },
        ),
        ExampleModel(
            title = "Original Vs Improved",
            description = "OriginalVsImprovedSample.kt",
            fullScreenSlide = true,
            content = { OriginalVsImprovedSample() },
        ),
        ExampleModel(
            title = "Collect Effect",
            description = "CollectEffectSample.kt",
            fullScreenSlide = true,
            content = { CollectEffectSample() },
        ),
    ),
    activities = listOf(
        ActivityLink(title = "Location Map", activity = LocationMapActivity::class),
    ),
)
