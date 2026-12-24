package com.br.showcasejetpackcompose.feature.labs.sonarindication.presentation.catalog

import com.br.showcasejetpackcompose.core.ui.ExampleModel
import com.br.showcasejetpackcompose.core.ui.Topic
import com.br.showcasejetpackcompose.feature.labs.sonarindication.presentation.component.MultiColorSonarScreen
import com.br.showcasejetpackcompose.feature.labs.sonarindication.presentation.component.SonarButtonScreen

/** Registro do tópico no catálogo da Home ([com.br.showcasejetpackcompose.core.navigation.catalog]). */
val sonarIndicationTopic = Topic(
    id = "sonarindication",
    title = "Sonar indication",
    examples = listOf(
        ExampleModel(
            title = "Multi Color Sonar",
            description = "MultiColorSonarIndication.kt",
            fullScreenSlide = true,
            content = { MultiColorSonarScreen() },
        ),
        ExampleModel(
            title = "Sonar Button",
            description = "SonarIndication.kt",
            fullScreenSlide = true,
            content = { SonarButtonScreen() },
        ),
    ),
)
