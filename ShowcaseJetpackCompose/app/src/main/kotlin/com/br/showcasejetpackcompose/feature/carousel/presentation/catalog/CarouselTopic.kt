package com.br.showcasejetpackcompose.feature.carousel.presentation.catalog

import com.br.showcasejetpackcompose.core.ui.ExampleModel
import com.br.showcasejetpackcompose.core.ui.Topic
import com.br.showcasejetpackcompose.feature.carousel.presentation.component.CarouselExample

/** Registro do tópico no catálogo da Home ([com.br.showcasejetpackcompose.core.navigation.catalog]). */
val carouselTopic = Topic(
    id = "carousel",
    title = "Carousel",
    examples = listOf(
        ExampleModel(
            title = "Carousel",
            description = "CarouselExample.kt",
            fullScreenSlide = true,
            content = { CarouselExample() },
        ),
    ),
)
