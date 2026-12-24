package com.br.showcasejetpackcompose.feature.timepicker.presentation.catalog

import com.br.showcasejetpackcompose.core.ui.ExampleModel
import com.br.showcasejetpackcompose.core.ui.Topic
import com.br.showcasejetpackcompose.feature.timepicker.presentation.component.TimePickerExample

/** Registro do tópico no catálogo da Home ([com.br.showcasejetpackcompose.core.navigation.catalog]). */
val timePickerTopic = Topic(
    id = "timepicker",
    title = "Time picker",
    examples = listOf(
        ExampleModel(
            title = "Time Picker",
            description = "TimePickerExample.kt",
            fullScreenSlide = true,
            content = { TimePickerExample() },
        ),
    ),
)
