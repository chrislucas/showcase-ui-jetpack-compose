package com.br.showcasejetpackcompose.core.navigation

import android.app.Application
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.test.core.app.ApplicationProvider
import com.br.showcasejetpackcompose.core.datastore.SettingsStore
import com.br.showcasejetpackcompose.feature.maplibre.presentation.screen.SimpleMapLibreViewActivity
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class AppNavigationTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val app: Application = ApplicationProvider.getApplicationContext()

    @Before
    fun setUp() {
        composeTestRule.setContent { AppNavigation(settingsStore = SettingsStore(app)) }
    }

    private fun assertTitle(title: String) {
        composeTestRule.onNode(hasText(title) and hasAnyAncestor(hasTestTag("TopAppBar"))).assertIsDisplayed()
    }

    private fun openCategory(id: String) {
        composeTestRule.onNodeWithTag("HomeList").performScrollToNode(hasTestTag("category_$id"))
        composeTestRule.onNodeWithTag("category_$id").performClick()
    }

    private fun openTopic(id: String) {
        composeTestRule.onNodeWithTag("TopicList").performScrollToNode(hasTestTag("topic_$id"))
        composeTestRule.onNodeWithTag("topic_$id").performClick()
    }

    @Test
    fun homeToCategoryToTopicAndBack() {
        assertTitle(APP_TITLE)

        openCategory("foundation")
        assertTitle("Foundation")

        openTopic("box")
        assertTitle("Box")

        composeTestRule.onNodeWithContentDescription("Voltar").performClick()
        assertTitle("Foundation")
        composeTestRule.onNodeWithContentDescription("Voltar").performClick()
        assertTitle(APP_TITLE)
    }

    @Test
    fun activityDestinationStartsTheActivityAndLeavesTheBackStack() {
        openCategory("maps")
        openTopic("maplibre")

        composeTestRule.onNodeWithTag("activity_SimpleMapLibreViewActivity").performClick()
        composeTestRule.waitForIdle()

        val started = shadowOf(app).nextStartedActivity
        assertEquals(SimpleMapLibreViewActivity::class.java.name, started.component?.className)
        // A chave da Activity saiu da pilha: o topo continua sendo o tópico.
        assertTitle("MapLibre")
    }

    @Test
    fun settingsIsReachableFromTheTopBar() {
        composeTestRule.onNodeWithContentDescription("Settings").performClick()

        assertTitle("Settings")
    }
}
