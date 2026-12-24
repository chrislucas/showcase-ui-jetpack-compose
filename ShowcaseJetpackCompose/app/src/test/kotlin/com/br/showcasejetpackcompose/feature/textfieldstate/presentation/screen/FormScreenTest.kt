package com.br.showcasejetpackcompose.feature.textfieldstate.presentation.screen

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.performTextReplacement
import com.br.showcasejetpackcompose.feature.textfieldstate.presentation.viewmodel.FormViewModel
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class FormScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val field get() = composeTestRule.onNode(hasSetTextAction())

    @Before
    fun setUp() {
        val viewModel = FormViewModel()
        composeTestRule.setContent { FormScreen(viewModel = viewModel) }
    }

    @Test
    fun givenShortName_whenRendered_thenFieldIsInError() {
        field.performTextReplacement("Ab")

        // O ViewModel valida numa corrotina (snapshotFlow): o resultado chega depois do texto.
        composeTestRule.waitForIdle()
        field.assert(SemanticsMatcher.keyIsDefined(SemanticsProperties.Error))
    }

    @Test
    fun givenValidName_whenRendered_thenFieldIsNotInError() {
        field.performTextReplacement("Abc")

        // O ViewModel valida numa corrotina (snapshotFlow): o resultado chega depois do texto.
        composeTestRule.waitForIdle()
        field.assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.Error))
    }
}
