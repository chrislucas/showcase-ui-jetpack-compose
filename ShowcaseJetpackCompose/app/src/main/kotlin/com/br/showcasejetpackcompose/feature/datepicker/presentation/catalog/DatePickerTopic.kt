package com.br.showcasejetpackcompose.feature.datepicker.presentation.catalog

import com.br.showcasejetpackcompose.core.ui.ExampleModel
import com.br.showcasejetpackcompose.core.ui.Topic
import com.br.showcasejetpackcompose.feature.datepicker.presentation.component.DatePickerExample

/** Registro do tópico no catálogo da Home ([com.br.showcasejetpackcompose.core.navigation.catalog]). */
val datePickerTopic = Topic(
    id = "datepicker",
    title = "Date picker",
    examples = listOf(
        ExampleModel(
            title = "Date Picker",
            description = "DatePickerExample.kt",
            fullScreenSlide = true,
            content = { DatePickerExample() },
        ),
    ),
)
