package com.br.showcasejetpackcompose.feature.securetextfield.presentation.catalog

import com.br.showcasejetpackcompose.core.ui.ActivityLink
import com.br.showcasejetpackcompose.core.ui.ExampleModel
import com.br.showcasejetpackcompose.core.ui.Topic
import com.br.showcasejetpackcompose.feature.securetextfield.presentation.component.StateBasedStatefulBasicSecurityTextField
import com.br.showcasejetpackcompose.feature.securetextfield.presentation.component.StateBasedStatelessBasicSecureTextFieldRoute
import com.br.showcasejetpackcompose.feature.securetextfield.presentation.screen.StateBasedStatefulBasicSecurityTextFieldActivity
import com.br.showcasejetpackcompose.feature.securetextfield.presentation.screen.StateBasedStatelessBasicSecureTextFieldActivity

/** Registro do tópico no catálogo da Home ([com.br.showcasejetpackcompose.core.navigation.catalog]). */
val secureTextFieldTopic = Topic(
    id = "securetextfield",
    title = "Secure text field",
    examples = listOf(
        ExampleModel(
            title = "State Based Stateful Basic Security Text Field",
            description = "StateBasedStatefulBasicSecurityTextField.kt",
            fullScreenSlide = true,
            content = { StateBasedStatefulBasicSecurityTextField() },
        ),
        ExampleModel(
            title = "State Based Stateless Basic Secure Text Field Route",
            description = "StateBasedStatelessBasicSecureTextField.kt",
            fullScreenSlide = true,
            content = { StateBasedStatelessBasicSecureTextFieldRoute() },
        ),
    ),
    activities = listOf(
        ActivityLink(
            title = "State Based Stateful Basic Security Text Field",
            activity = StateBasedStatefulBasicSecurityTextFieldActivity::class
        ),
        ActivityLink(
            title = "State Based Stateless Basic Secure Text Field",
            activity = StateBasedStatelessBasicSecureTextFieldActivity::class
        ),
    ),
)
