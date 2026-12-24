package com.br.showcasejetpackcompose.feature.textfieldstate.presentation.catalog

import com.br.showcasejetpackcompose.core.ui.ExampleModel
import com.br.showcasejetpackcompose.core.ui.Topic
import com.br.showcasejetpackcompose.feature.textfieldstate.presentation.component.BasicTextFieldState
import com.br.showcasejetpackcompose.feature.textfieldstate.presentation.component.BasicTextInputSearch
import com.br.showcasejetpackcompose.feature.textfieldstate.presentation.component.SimpleTextFieldState
import com.br.showcasejetpackcompose.feature.textfieldstate.presentation.screen.FormScreen

/** Registro do tópico no catálogo da Home ([com.br.showcasejetpackcompose.core.navigation.catalog]). */
val textFieldStateTopic = Topic(
    id = "textfieldstate",
    title = "TextFieldState",
    examples = listOf(
        ExampleModel(
            title = "Basic Text Input Search",
            description = "BasicObserverTextState.kt",
            fullScreenSlide = true,
            content = { BasicTextInputSearch() },
        ),
        ExampleModel(
            title = "Simple Text Field State",
            description = "BasicTextFieldState.kt",
            fullScreenSlide = true,
            content = { SimpleTextFieldState() },
        ),
        ExampleModel(
            title = "Basic Text Field State",
            description = "BasicTextFieldStateSample.kt",
            fullScreenSlide = true,
            content = { BasicTextFieldState() },
        ),
        ExampleModel(
            title = "Form",
            description = "FormScreen.kt",
            fullScreenSlide = true,
            content = { FormScreen() },
        ),
    ),
    notes = listOf("ConfigureTextField.kt"),
)
