package com.br.showcasejetpackcompose

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import com.br.showcasejetpackcompose.feature.box.presentation.component.*
import com.br.showcasejetpackcompose.feature.column.presentation.component.*
import com.br.showcasejetpackcompose.feature.grid.presentation.component.*
import com.br.showcasejetpackcompose.feature.row.presentation.component.*
import com.br.showcasejetpackcompose.feature.spacer.presentation.component.*
import com.br.showcasejetpackcompose.feature.intrinsics.presentation.component.IntrinsicExample
import org.junit.Rule
import org.junit.Test

class FoundationShowcaseTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun testBoxExample() {
        composeTestRule.setContent { BoxExample() }
        composeTestRule.onNodeWithTag("BoxExample").assertIsDisplayed()
    }

    @Test
    fun testColumnExample() {
        composeTestRule.setContent { ColumnExample() }
        composeTestRule.onNodeWithText("1").assertIsDisplayed()
        composeTestRule.onNodeWithText("2").assertIsDisplayed()
        composeTestRule.onNodeWithText("3").assertIsDisplayed()
    }

    @Test
    fun testRowExample() {
        composeTestRule.setContent { RowExample() }
        composeTestRule.onNodeWithText("1").assertIsDisplayed()
        composeTestRule.onNodeWithText("2").assertIsDisplayed()
        composeTestRule.onNodeWithText("3").assertIsDisplayed()
    }

    @Test
    fun testSpacerExample() {
        composeTestRule.setContent { SpacerExample() }
        composeTestRule.onNodeWithTag("SpacerExample").assertIsDisplayed()
    }

    @Test
    fun testIntrinsicExample() {
        composeTestRule.setContent { IntrinsicExample() }
        composeTestRule.onNodeWithText("Short").assertIsDisplayed()
        composeTestRule.onNodeWithText("Much longer text that defines the width").assertIsDisplayed()
    }
}
