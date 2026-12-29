package com.br.showcasejetpackcompose.feature.labs.lifecycleaware.presentation.component

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.Lifecycle.State.CREATED
import androidx.lifecycle.Lifecycle.State.RESUMED
import androidx.lifecycle.Lifecycle.State.STARTED
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.br.showcasejetpackcompose.core.common.CollectEffect
import com.br.showcasejetpackcompose.core.common.ComponentLifecycleAware
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Documenta o comportamento dos componentes de `core/common` e o que a versão do lab corrige. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class LifecycleEffectsTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val owner = object : LifecycleOwner {
        val registry = LifecycleRegistry(this)
        override val lifecycle: Lifecycle get() = registry
    }

    private fun moveTo(state: Lifecycle.State) {
        composeTestRule.runOnUiThread { owner.registry.currentState = state }
        composeTestRule.waitForIdle()
    }

    private fun setContent(content: @Composable () -> Unit) {
        moveTo(RESUMED)
        composeTestRule.setContent {
            CompositionLocalProvider(LocalLifecycleOwner provides owner, content = content)
        }
        composeTestRule.waitForIdle()
    }

    @Test
    fun original_cancelsBelowMinStateAndRestarts() {
        val log = mutableListOf<String>()
        setContent {
            ComponentLifecycleAware(
                onStateActive = {
                    log += "início"
                    try {
                        awaitCancellation()
                    } finally {
                        log += "fim"
                    }
                },
            )
        }

        moveTo(STARTED)
        assertEquals("STARTED ainda satisfaz o mínimo", listOf("início"), log)
        moveTo(CREATED)
        assertEquals(listOf("início", "fim"), log)
        moveTo(RESUMED)
        assertEquals(listOf("início", "fim", "início"), log)
    }

    @Test
    fun original_keepsTheFirstLambda_improvedUsesTheLatest() {
        var version by mutableIntStateOf(1)
        val original = mutableListOf<Int>()
        val improved = mutableListOf<Int>()
        setContent {
            // Cópia fora da lambda: ela captura o valor, e não o State.
            val captured = version
            ComponentLifecycleAware(onStateActive = { original += captured })
            LifecycleAwareEffect { improved += captured }
        }

        version = 2
        moveTo(CREATED)
        moveTo(RESUMED)

        assertEquals(listOf(1, 1), original)
        assertEquals(listOf(1, 2), improved)
    }

    @Test
    fun original_ignoresNewMinState_improvedRestarts() {
        var minState by mutableStateOf(RESUMED)
        var original = 0
        var improved = 0
        setContent {
            ComponentLifecycleAware(minActiveState = minState, onStateActive = { original++ })
            LifecycleAwareEffect(minActiveState = minState) { improved++ }
        }
        moveTo(STARTED)

        minState = STARTED
        composeTestRule.waitForIdle()

        assertEquals("continua esperando RESUMED", 1, original)
        assertEquals("STARTED já basta", 2, improved)
    }

    @Test
    fun improved_restartsWhenKeyChanges() {
        var key by mutableIntStateOf(1)
        val runs = mutableListOf<Int>()
        setContent {
            val captured = key
            LifecycleAwareEffect(key = captured) { runs += captured }
        }

        key = 2
        composeTestRule.waitForIdle()

        assertEquals(listOf(1, 2), runs)
    }

    @Test
    fun improved_rejectsStatesThatNeverRun() {
        assertThrows(IllegalArgumentException::class.java) {
            composeTestRule.setContent { LifecycleAwareEffect(minActiveState = Lifecycle.State.INITIALIZED) {} }
        }
    }

    @Test
    fun collectors_holdChannelEffectsWhileStopped_andUseTheLatestLambda() {
        val originalChannel = Channel<Int>(Channel.UNLIMITED)
        val improvedChannel = Channel<Int>(Channel.UNLIMITED)
        val originalFlow = originalChannel.receiveAsFlow()
        val improvedFlow = improvedChannel.receiveAsFlow()
        var prefix by mutableStateOf("a")
        val original = mutableListOf<String>()
        val improved = mutableListOf<String>()
        setContent {
            val captured = prefix
            CollectEffect(originalFlow) { original += "$captured$it" }
            LifecycleAwareCollectEffect(improvedFlow) { improved += "$captured$it" }
        }

        moveTo(CREATED)
        listOf(originalChannel, improvedChannel).forEach {
            it.trySend(1)
            it.trySend(2)
        }
        prefix = "b"
        composeTestRule.waitForIdle()
        assertEquals(emptyList<String>(), original + improved)

        moveTo(STARTED)
        assertEquals(listOf("b1", "b2"), original)
        assertEquals(listOf("b1", "b2"), improved)
    }

    /** Envio e `onStop` na mesma passagem pela main thread, antes de o dispatcher do Compose retomar a coleta. */
    @Test
    fun effectSentRightBeforeStop_isLostByOriginal_andHandledByImproved() {
        val originalChannel = Channel<Int>(Channel.UNLIMITED)
        val improvedChannel = Channel<Int>(Channel.UNLIMITED)
        val originalFlow = originalChannel.receiveAsFlow()
        val improvedFlow = improvedChannel.receiveAsFlow()
        val original = mutableListOf<Int>()
        val improved = mutableListOf<Int>()
        setContent {
            CollectEffect(originalFlow) { original += it }
            LifecycleAwareCollectEffect(improvedFlow) { improved += it }
        }

        composeTestRule.runOnUiThread {
            originalChannel.trySend(1)
            improvedChannel.trySend(1)
            owner.registry.currentState = CREATED
        }
        composeTestRule.waitForIdle()
        moveTo(RESUMED)

        assertEquals(emptyList<Int>(), original)
        assertEquals(listOf(1), improved)
    }

    @Test
    fun tickSample_onlyTheAwareCounterStops() {
        composeTestRule.mainClock.autoAdvance = false
        moveTo(RESUMED)
        composeTestRule.setContent {
            CompositionLocalProvider(LocalLifecycleOwner provides owner) { TickCounters() }
        }
        composeTestRule.mainClock.advanceTimeBy(1_100)
        composeTestRule.onNodeWithText("ComponentLifecycleAware: 2").assertExists()

        composeTestRule.runOnUiThread { owner.registry.currentState = CREATED }
        composeTestRule.mainClock.advanceTimeBy(1_000)

        composeTestRule.onNodeWithText("ComponentLifecycleAware: 2").assertExists()
        composeTestRule.onNodeWithText("LaunchedEffect: 4").assertExists()
    }

    @Test
    fun collectEffectSample_channelDeliversLater_sharedFlowLoses() {
        composeTestRule.setContent { CollectEffectSample() }
        composeTestRule.onNodeWithText("Enviar efeito").performClick()
        composeTestRule.onNodeWithText("SharedFlow: [1]").assertIsDisplayed()

        composeTestRule.onNodeWithText("CREATED").performClick()
        composeTestRule.onNodeWithText("Enviar efeito").performClick()
        composeTestRule.onNodeWithText("Channel: [1]").assertIsDisplayed()

        composeTestRule.onNodeWithText("RESUMED").performClick()
        composeTestRule.onNodeWithText("Channel: [1, 2]").assertIsDisplayed()
        composeTestRule.onNodeWithText("SharedFlow: [1]").assertIsDisplayed()
    }
}
