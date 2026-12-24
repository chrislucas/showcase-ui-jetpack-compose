package com.br.showcasejetpackcompose.feature.button.presentation.component

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import com.br.showcasejetpackcompose.feature.button.presentation.component.ButtonsExample
import com.br.showcasejetpackcompose.core.designsystem.ShowcaseJetpackComposeTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Unit tests for [com.br.showcasejetpackcompose.feature.button.presentation.component.ButtonsExample] using Robolectric to run on the JVM.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ButtonsExampleTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun buttonsExample_displaysAllButtons() {
        composeTestRule.setContent {
            ShowcaseJetpackComposeTheme {
                ButtonsExample()
            }
        }

        // Verify that all buttons are displayed with their respective text
        composeTestRule.onNodeWithText("Filled Button").assertIsDisplayed()
        composeTestRule.onNodeWithText("Elevated Button").assertIsDisplayed()
        composeTestRule.onNodeWithText("Tonal Button").assertIsDisplayed()
        composeTestRule.onNodeWithText("Outlined Button").assertIsDisplayed()
        composeTestRule.onNodeWithText("Text Button").assertIsDisplayed()
    }

    @Test
    fun buttonsExample_buttonsAreClickable() {
        composeTestRule.setContent {
            ShowcaseJetpackComposeTheme {
                ButtonsExample()
            }
        }

        // Verify that all buttons have click actions enabled
        composeTestRule.onNodeWithText("Filled Button").assertHasClickAction()
        composeTestRule.onNodeWithText("Elevated Button").assertHasClickAction()
        composeTestRule.onNodeWithText("Tonal Button").assertHasClickAction()
        composeTestRule.onNodeWithText("Outlined Button").assertHasClickAction()
        composeTestRule.onNodeWithText("Text Button").assertHasClickAction()
    }
}
