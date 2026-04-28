package com.br.showcasejetpackcompose

import androidx.compose.material3.Text
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import com.br.showcasejetpackcompose.ui.components.ExampleGallery
import com.br.showcasejetpackcompose.ui.examples.ExampleModel
import org.junit.Rule
import org.junit.Test

class ExampleGalleryTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun testPagerSwiping() {
        // Given: A gallery with two examples
        val examples = listOf(
            ExampleModel("Title 1", "Description 1") { Text("Content 1") },
            ExampleModel("Title 2", "Description 2") { Text("Content 2") }
        )

        composeTestRule.setContent {
            ExampleGallery(examples = examples)
        }

        // Initially "Title 1" is displayed
        composeTestRule.onNodeWithText("Title 1").assertIsDisplayed()
        composeTestRule.onNodeWithText("Content 1").assertIsDisplayed()

        // When: The user swipes left on the pager
        // We perform the swipe on the node displaying the content to trigger the pager swipe
        composeTestRule.onNodeWithText("Title 1").performTouchInput {
            swipeLeft()
        }

        // Then: The second example should be displayed
        composeTestRule.onNodeWithText("Title 2").assertIsDisplayed()
        composeTestRule.onNodeWithText("Content 2").assertIsDisplayed()
    }
}
