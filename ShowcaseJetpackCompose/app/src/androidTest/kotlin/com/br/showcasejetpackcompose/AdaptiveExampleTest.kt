package com.br.showcasejetpackcompose

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import com.br.showcasejetpackcompose.feature.adaptive.presentation.component.AdaptiveExample
import org.junit.Rule
import org.junit.Test

class AdaptiveExampleTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun testAdaptivePaneTransition() {
        // Given: The AdaptiveExample is displayed
        composeTestRule.setContent {
            AdaptiveExample()
        }

        // Initially in "List Pane"
        composeTestRule.onNodeWithText("List Pane").assertIsDisplayed()

        // When: The user clicks "Go to Detail"
        composeTestRule.onNodeWithText("Go to Detail").performClick()

        // Then: The Detail Pane should become visible (it has text "Detail Pane: 1")
        composeTestRule.onNodeWithText("Detail Pane: 1").assertIsDisplayed()

        // When: The user clicks "Go Back"
        composeTestRule.onNodeWithText("Go Back").performClick()

        // Then: Should return to "List Pane"
        composeTestRule.onNodeWithText("List Pane").assertIsDisplayed()
    }
}
