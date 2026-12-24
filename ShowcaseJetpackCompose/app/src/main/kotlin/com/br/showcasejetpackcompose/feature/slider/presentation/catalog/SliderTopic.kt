package com.br.showcasejetpackcompose.feature.slider.presentation.catalog

import com.br.showcasejetpackcompose.core.ui.ExampleModel
import com.br.showcasejetpackcompose.core.ui.Topic
import com.br.showcasejetpackcompose.feature.slider.presentation.component.SliderExample

/** Registro do tópico no catálogo da Home ([com.br.showcasejetpackcompose.core.navigation.catalog]). */
val sliderTopic = Topic(
    id = "slider",
    title = "Slider",
    examples = listOf(
        ExampleModel(
            title = "Slider",
            description = "SliderExample.kt",
            fullScreenSlide = true,
            content = { SliderExample() },
        ),
    ),
)
