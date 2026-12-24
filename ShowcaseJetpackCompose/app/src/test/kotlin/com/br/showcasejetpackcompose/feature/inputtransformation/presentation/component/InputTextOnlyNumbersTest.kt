package com.br.showcasejetpackcompose.feature.inputtransformation.presentation.component

import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextReplacement
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class InputTextOnlyNumbersTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val field get() = composeTestRule.onNode(hasSetTextAction())

    @Before
    fun setUp() {
        composeTestRule.setContent { InputTextOnlyNumbers(content = "12345") }
    }

    @Test
    fun givenField_whenDigitsAreTyped_thenFieldShowsThem() {
        field.performTextReplacement("987")

        field.assertTextContains("987")
    }

    @Test
    fun givenField_whenLettersAreTyped_thenFieldKeepsPreviousValue() {
        field.performTextReplacement("12a")

        field.assertTextContains("12345")
    }

    @Test
    fun givenField_whenCleared_thenItIsEmptyAndDoesNotCrash() {
        field.performTextClearance()

        field.assertTextContains("")
    }
}
