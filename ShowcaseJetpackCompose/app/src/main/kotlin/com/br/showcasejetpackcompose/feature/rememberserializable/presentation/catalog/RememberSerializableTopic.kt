package com.br.showcasejetpackcompose.feature.rememberserializable.presentation.catalog

import com.br.showcasejetpackcompose.core.ui.ExampleModel
import com.br.showcasejetpackcompose.core.ui.Topic
import com.br.showcasejetpackcompose.feature.rememberserializable.presentation.component.RememberSerializableProfileScreen
import com.br.showcasejetpackcompose.feature.rememberserializable.presentation.screen.ProfileScreen
import com.br.showcasejetpackcompose.feature.rememberserializable.presentation.screen.SimpleProfileViewModelSaverScreen
import com.br.showcasejetpackcompose.feature.rememberserializable.presentation.screen.SimpleProfileViewModelScreen

/** Registro do tópico no catálogo da Home ([com.br.showcasejetpackcompose.core.navigation.catalog]). */
val rememberSerializableTopic = Topic(
    id = "rememberserializable",
    title = "rememberSerializable",
    examples = listOf(
        ExampleModel(
            title = "Remember Serializable Profile",
            description = "RememberSerializableComponent.kt",
            fullScreenSlide = true,
            content = { RememberSerializableProfileScreen() },
        ),
        ExampleModel(
            title = "Profile",
            description = "ProfileScreen.kt",
            fullScreenSlide = true,
            content = { ProfileScreen() },
        ),
        ExampleModel(
            title = "Simple Profile View Model",
            description = "SimplifyUiStateProfileScreen.kt",
            fullScreenSlide = true,
            content = { SimpleProfileViewModelScreen() },
        ),
        ExampleModel(
            title = "Simple Profile View Model Saver",
            description = "SimplifyUiStateProfileScreen.kt",
            fullScreenSlide = true,
            content = { SimpleProfileViewModelSaverScreen() },
        ),
    ),
    notes = listOf("RememberSerializable.kt"),
)
