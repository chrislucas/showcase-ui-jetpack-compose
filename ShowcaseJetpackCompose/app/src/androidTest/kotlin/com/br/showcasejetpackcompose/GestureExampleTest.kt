package com.br.showcasejetpackcompose

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import com.br.showcasejetpackcompose.feature.gestures.presentation.component.GestureExample
import org.junit.Rule
import org.junit.Test

class GestureExampleTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun testTapInteractions() {
        // Given: The GestureExample is displayed
        composeTestRule.setContent {
            GestureExample()
        }

        // When: The user performs a long press on the box
        // The box initially says "Tap or drag me"
        composeTestRule.onNodeWithText("Tap or drag me").performTouchInput {
            longClick()
        }

        // Then: The box text should update to "Long Pressed!"
        composeTestRule.onNodeWithText("Long Pressed!").assertIsDisplayed()

        // When: The user double taps the box
        composeTestRule.onNodeWithText("Long Pressed!").performTouchInput {
            doubleClick()
        }

        // Then: The box text should update to "Double Tapped!"
        composeTestRule.onNodeWithText("Double Tapped!").assertIsDisplayed()
    }
}
