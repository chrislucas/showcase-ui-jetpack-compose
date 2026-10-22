package com.br.showcasejetpackcompose.ui.examples.input.text.basicsecuritytextfield

import androidx.compose.ui.test.junit4.v2.createComposeRule
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config


@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class StateBasedStatefulBasicSecurityTextFieldTest {

    @get:Rule
    val composeRule = createComposeRule()


    @Test
    fun `test`() {
        composeRule.setContent { StateBasedStatefulBasicSecurityTextField() }
    }
}