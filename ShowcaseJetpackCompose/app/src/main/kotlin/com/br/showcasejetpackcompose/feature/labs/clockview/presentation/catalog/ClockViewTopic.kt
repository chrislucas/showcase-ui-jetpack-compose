package com.br.showcasejetpackcompose.feature.labs.clockview.presentation.catalog

import com.br.showcasejetpackcompose.core.ui.ExampleModel
import com.br.showcasejetpackcompose.core.ui.Topic
import com.br.showcasejetpackcompose.core.ui.ActivityLink
import com.br.showcasejetpackcompose.feature.labs.clockview.presentation.component.LifeCycleAwareClockComponent
import com.br.showcasejetpackcompose.feature.labs.clockview.presentation.component.SimpleClockComponent
import com.br.showcasejetpackcompose.feature.labs.clockview.presentation.screen.LifecycleAwareClockComponentActivity
import com.br.showcasejetpackcompose.feature.labs.clockview.presentation.screen.SimpleClockComponentActivity
import com.br.showcasejetpackcompose.feature.labs.clockview.presentation.screen.TranslucidTestActivity

/** Registro do tópico no catálogo da Home ([com.br.showcasejetpackcompose.core.navigation.catalog]). */
val clockViewTopic = Topic(
    id = "clockview",
    title = "Clock view",
    examples = listOf(
        ExampleModel(
            title = "Simple Clock",
            description = "ClockComponent.kt",
            fullScreenSlide = true,
            content = { SimpleClockComponent() },
        ),
        ExampleModel(
            title = "Life Cycle Aware Clock",
            description = "ClockComponent.kt",
            fullScreenSlide = true,
            content = { LifeCycleAwareClockComponent() },
        ),
    ),
    activities = listOf(
        ActivityLink(title = "Lifecycle Aware Clock", activity = LifecycleAwareClockComponentActivity::class),
        ActivityLink(title = "Simple Clock", activity = SimpleClockComponentActivity::class),
        ActivityLink(title = "Translucid Test", activity = TranslucidTestActivity::class),
    ),
)
