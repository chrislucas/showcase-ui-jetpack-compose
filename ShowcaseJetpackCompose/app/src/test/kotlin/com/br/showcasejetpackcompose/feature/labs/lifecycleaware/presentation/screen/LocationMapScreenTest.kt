package com.br.showcasejetpackcompose.feature.labs.lifecycleaware.presentation.screen

import androidx.compose.material3.Text
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.br.showcasejetpackcompose.feature.labs.lifecycleaware.domain.model.GeoPoint
import com.br.showcasejetpackcompose.feature.labs.lifecycleaware.domain.model.LocationUpdate
import com.br.showcasejetpackcompose.feature.labs.lifecycleaware.domain.repository.LocationRepository
import com.br.showcasejetpackcompose.feature.labs.lifecycleaware.presentation.component.StageLog
import com.br.showcasejetpackcompose.feature.labs.lifecycleaware.presentation.viewmodel.LocationMapViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class LocationMapScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val updates = MutableSharedFlow<LocationUpdate>(extraBufferCapacity = 8)
    private val viewModel = LocationMapViewModel(
        object : LocationRepository {
            override fun updates(): Flow<LocationUpdate> = updates
        },
    )

    @Before
    fun setUp() {
        composeTestRule.setContent {
            LocationMapScreen(
                viewModel = viewModel,
                stageLog = StageLog(),
                onRequestPermission = { viewModel.onPermissionChanged(granted = true) },
                map = { Text("Mapa em $it") },
            )
        }
    }

    private fun assertCollectors(expected: Int) {
        composeTestRule.waitForIdle()
        assertEquals(expected, updates.subscriptionCount.value)
    }

    @Test
    fun locationIsOnFromStarted_andOffInCreated() {
        assertCollectors(0)
        composeTestRule.onNodeWithText("Permitir localização").performClick()
        assertCollectors(1)

        composeTestRule.onNodeWithText("STARTED").performClick()
        assertCollectors(1)
        composeTestRule.onNodeWithText("CREATED").performClick()
        assertCollectors(0)
        composeTestRule.onNodeWithText("Localização: desligada").assertIsDisplayed()

        composeTestRule.onNodeWithText("RESUMED").performClick()
        assertCollectors(1)
    }

    @Test
    fun newPositionReachesTheMap() {
        composeTestRule.onNodeWithText("Permitir localização").performClick()
        composeTestRule.waitForIdle()

        updates.tryEmit(LocationUpdate.Fix(GeoPoint(1.0, 2.0)))

        composeTestRule.onNodeWithText("Mapa em ${GeoPoint(1.0, 2.0)}").assertExists()
    }

    @Test
    fun unavailableLocationShowsASnackbar() {
        composeTestRule.onNodeWithText("Permitir localização").performClick()
        composeTestRule.waitForIdle()

        updates.tryEmit(LocationUpdate.Unavailable)

        composeTestRule.onNodeWithText("Localização indisponível: ligue-a nas configurações.").assertExists()
    }
}
