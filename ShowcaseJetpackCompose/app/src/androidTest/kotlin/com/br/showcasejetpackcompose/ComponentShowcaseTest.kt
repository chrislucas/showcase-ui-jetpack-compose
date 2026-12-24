package com.br.showcasejetpackcompose

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import com.br.showcasejetpackcompose.feature.button.presentation.component.ButtonsExample
import com.br.showcasejetpackcompose.feature.card.presentation.component.CardsExample
import com.br.showcasejetpackcompose.feature.chip.presentation.component.ChipsExample
import com.br.showcasejetpackcompose.feature.grid.presentation.component.GridExample
import com.br.showcasejetpackcompose.feature.flowlayout.presentation.component.FlowExample
import com.br.showcasejetpackcompose.feature.lists.presentation.component.ListExample
import org.junit.Rule
import org.junit.Test

class ComponentShowcaseTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun testButtonsExample() {
        composeTestRule.setContent { ButtonsExample() }
        composeTestRule.onNodeWithText("Filled Button").assertIsDisplayed()
        composeTestRule.onNodeWithText("Elevated Button").assertIsDisplayed()
        composeTestRule.onNodeWithText("Tonal Button").assertIsDisplayed()
        composeTestRule.onNodeWithText("Outlined Button").assertIsDisplayed()
        composeTestRule.onNodeWithText("Text Button").assertIsDisplayed()
    }

    @Test
    fun testCardsExample() {
        composeTestRule.setContent { CardsExample() }
        composeTestRule.onNodeWithText("Standard Card").assertIsDisplayed()
        composeTestRule.onNodeWithText("Elevated Card").assertIsDisplayed()
        composeTestRule.onNodeWithText("Outlined Card").assertIsDisplayed()
    }

    @Test
    fun testChipsExample() {
        composeTestRule.setContent { ChipsExample() }
        composeTestRule.onNodeWithText("Assist Chip").assertIsDisplayed()
        composeTestRule.onNodeWithText("Filter Chip").assertIsDisplayed()
        composeTestRule.onNodeWithText("Input Chip").assertIsDisplayed()
        composeTestRule.onNodeWithText("Suggestion Chip").assertIsDisplayed()
    }

    @Test
    fun testGridExample() {
        composeTestRule.setContent { GridExample() }
        // Verify items are displayed (may need to scroll for some, but 9 items should fit in 200dp)
        composeTestRule.onNodeWithText("1").assertIsDisplayed()
        composeTestRule.onNodeWithText("9").assertIsDisplayed()
    }

    @Test
    fun testListExample() {
        composeTestRule.setContent { ListExample() }
        // Verify first few items
        composeTestRule.onNodeWithText("Item 1").assertIsDisplayed()
        // Scroll down
        composeTestRule.onNodeWithTag("ExampleList") // I should add a tag to the list
        // Actually perform swipe on an item
        composeTestRule.onNodeWithText("Item 1").performTouchInput { swipeUp() }
        // Depending on screen size, Item 20 might be visible
        // composeTestRule.onNodeWithText("Item 20").assertIsDisplayed()
    }

    @Test
    fun testFlowExample() {
        composeTestRule.setContent { FlowExample() }
        composeTestRule.onNodeWithText("Jetpack").assertIsDisplayed()
        composeTestRule.onNodeWithText("Declarative").assertIsDisplayed()
    }
}
