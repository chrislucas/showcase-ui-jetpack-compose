package com.br.showcasejetpackcompose

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import com.br.showcasejetpackcompose.core.datastore.SettingsStore
import com.br.showcasejetpackcompose.core.navigation.APP_TITLE
import com.br.showcasejetpackcompose.core.navigation.AppNavigation
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import org.junit.Rule
import org.junit.Test

/** Versão instrumentada de `AppNavigationTest` (que roda na JVM com Robolectric). */
class AppNavigationUITest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun testHomeToCategoryToTopicNavigation() {
        // Given: The app is launched and the Home (category list) is displayed.
        val settingsStore = mockk<SettingsStore>(relaxed = true)
        every { settingsStore.isDarkMode } returns flowOf(false)
        every { settingsStore.themeColorIndex } returns flowOf(0)

        composeTestRule.setContent {
            AppNavigation(settingsStore = settingsStore)
        }

        composeTestRule.onNode(hasText(APP_TITLE) and hasAnyAncestor(hasTestTag("TopAppBar")))
            .assertIsDisplayed()

        // When: The user opens the "Foundation" category
        composeTestRule.onNodeWithTag("HomeList").performScrollToNode(hasTestTag("category_foundation"))
        composeTestRule.onNodeWithTag("category_foundation").performClick()

        // Then: The TopAppBar title should change to "Foundation"
        composeTestRule.onNode(hasText("Foundation") and hasAnyAncestor(hasTestTag("TopAppBar")))
            .assertIsDisplayed()

        // And when the user opens the "Box" topic, the title follows
        composeTestRule.onNodeWithTag("topic_box").performClick()
        composeTestRule.onNode(hasText("Box") and hasAnyAncestor(hasTestTag("TopAppBar")))
            .assertIsDisplayed()
    }
}
