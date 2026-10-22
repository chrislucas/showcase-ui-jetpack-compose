package com.br.showcasejetpackcompose.ui.examples.input.text.basicsecuritytextfield

import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class StateBasedStatelessPasswordTextFieldUITest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun test() {
        composeRule.setContent {
            StateBasedStatelessPasswordTextField()
        }
    }
}