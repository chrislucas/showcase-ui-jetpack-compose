package com.br.showcasejetpackcompose.core.navigation

import androidx.compose.ui.test.junit4.createComposeRule
import com.br.showcasejetpackcompose.core.designsystem.ShowcaseJetpackComposeTheme
import com.br.showcasejetpackcompose.core.ui.ExampleModel
import org.junit.Assume.assumeFalse
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.annotation.Config

/** Fumaça: todo exemplo do catálogo compõe sem lançar exceção. Um teste por exemplo. */
@RunWith(ParameterizedRobolectricTestRunner::class)
@Config(sdk = [34])
class CatalogSmokeTest(
    private val name: String,
    private val example: ExampleModel,
) {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun composes() {
        assumeFalse("depende de API gráfica nativa que o Robolectric não implementa", name in needsRealDevice)
        // Relógio manual: exemplos com animação infinita não travam o teste.
        composeTestRule.mainClock.autoAdvance = false
        composeTestRule.setContent {
            ShowcaseJetpackComposeTheme(dynamicColor = false) { example.content() }
        }
        composeTestRule.mainClock.advanceTimeBy(500)
        composeTestRule.waitForIdle()
    }

    companion object {
        /**
         * Exemplos que só rodam num aparelho/emulador: `android.graphics.MeshSpecification`
         * (API 34) não existe no Robolectric ("MeshSpecification construction failed").
         */
        private val needsRealDevice = setOf("graphics/meshgradient/Mesh Gradient Sample")

        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}")
        fun examples(): List<Array<Any>> = catalog.flatMap { category ->
            category.topics.flatMap { topic ->
                topic.examples.map { arrayOf<Any>("${category.id}/${topic.id}/${it.title}", it) }
            }
        }
    }
}
