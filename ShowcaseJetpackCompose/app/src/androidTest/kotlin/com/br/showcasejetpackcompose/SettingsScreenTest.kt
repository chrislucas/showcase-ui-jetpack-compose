package com.br.showcasejetpackcompose

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import com.br.showcasejetpackcompose.feature.settings.presentation.screen.SettingsScreen
import io.mockk.mockk
import io.mockk.verify
import org.junit.Rule
import org.junit.Test

class SettingsScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun testDarkModeToggle() {
        // Given: The SettingsScreen is displayed
        val onDarkModeChange = mockk<(Boolean?) -> Unit>(relaxed = true)
        val onColorIndexChange = mockk<(Int) -> Unit>(relaxed = true)

        composeTestRule.setContent {
            SettingsScreen(
                isDarkMode = null,
                onDarkModeChange = onDarkModeChange,
                selectedColorIndex = 0,
                onColorIndexChange = onColorIndexChange
            )
        }

        // When: The user clicks the "Dark" mode chip
        composeTestRule.onNodeWithText("Dark").performClick()

        // Then: The onDarkModeChange callback should be called with true
        verify { onDarkModeChange(true) }
    }

    @Test
    fun testColorSelection() {
        // Given: The SettingsScreen is displayed
        val onDarkModeChange = mockk<(Boolean?) -> Unit>(relaxed = true)
        val onColorIndexChange = mockk<(Int) -> Unit>(relaxed = true)

        composeTestRule.setContent {
            SettingsScreen(
                isDarkMode = null,
                onDarkModeChange = onDarkModeChange,
                selectedColorIndex = 0,
                onColorIndexChange = onColorIndexChange
            )
        }

        // When: The user selects "Emerald" color
        composeTestRule.onNodeWithText("Emerald").performClick()

        // Then: The onColorIndexChange callback should be triggered (Emerald is index 1 in ThemeOptions)
        verify { onColorIndexChange(1) }
    }
}
