package com.br.showcasejetpackcompose

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import com.br.showcasejetpackcompose.core.datastore.SettingsStore
import com.br.showcasejetpackcompose.core.navigation.MainScreen
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import org.junit.Rule
import org.junit.Test

class MainScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun testNavigationDrawerInteraction() {
        // Given: The app is launched and the MainScreen is displayed.
        val settingsStore = mockk<SettingsStore>(relaxed = true)
        every { settingsStore.isDarkMode } returns flowOf(false)
        every { settingsStore.themeColorIndex } returns flowOf(0)

        composeTestRule.setContent {
            MainScreen(settingsStore = settingsStore)
        }

        // Verify initial screen is "Components" (Top Bar Title)
        composeTestRule.onNode(hasText("Components") and hasAnyAncestor(hasTestTag("TopAppBar")))
            .assertIsDisplayed()

        // When: The user opens the navigation drawer
        composeTestRule.onNodeWithContentDescription("Open Drawer").performClick()

        // And selects "Foundation Layout" from the drawer
        // We use a more specific matcher if needed, but for now text should work.
        // Drawer items are also in the composition.
        composeTestRule.onNode(hasText("Foundation Layout") and isSelectable()).performClick()

        // Then: The TopAppBar title should change to "Foundation Layout"
        composeTestRule.onNode(hasText("Foundation Layout") and hasAnyAncestor(hasTestTag("TopAppBar")))
            .assertIsDisplayed()
    }
}
