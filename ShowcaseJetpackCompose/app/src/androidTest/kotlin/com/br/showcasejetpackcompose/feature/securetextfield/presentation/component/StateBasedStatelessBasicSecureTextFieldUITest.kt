package com.br.showcasejetpackcompose.feature.securetextfield.presentation.component

import androidx.compose.foundation.text.input.TextObfuscationMode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.lifecycle.SavedStateHandle
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import com.br.showcasejetpackcompose.feature.securetextfield.presentation.viewmodel.BasicSecureTextFieldViewModel

/**
 * Teste instrumentado (androidTest) do [StateBasedStatelessBasicSecureTextFieldRoute].
 *
 * Roda em dispositivo/emulador real (AndroidJUnit4), ambiente mais fiel à produção,
 * complementando o teste Robolectric da JVM. O ViewModel é criado manualmente com um
 * [SavedStateHandle] vazio e injetado no Route, para controlar e inspecionar o estado.
 */
@RunWith(AndroidJUnit4::class)
class StateBasedStatelessBasicSecureTextFieldUITest {

    /**
     * O [createComposeRule] provê o host de composição: `setContent { }`, sincronização
     * automática de recomposições/animações/snapshots antes de cada asserção (anti-flakiness),
     * finders e ações. Precisa ser pública (@get:Rule em `val` público).
     */
    @get:Rule
    val composeRule = createComposeRule()

    // contentDescription do ToggleIconLockPassword descreve a AÇÃO do clique:
    // senha oculta -> "Show password"; senha visível -> "Hide password".
    private val toggleWhenHidden = "Show password"
    private val toggleWhenVisible = "Hide password"
    private val clearText = "Clear text"

    private fun newViewModel(savedStateHandle: SavedStateHandle = SavedStateHandle()) =
        BasicSecureTextFieldViewModel(savedStateHandle)

    private fun setRoute(viewModel: BasicSecureTextFieldViewModel) {
        composeRule.setContent {
            StateBasedStatelessBasicSecureTextFieldRoute(viewModel = viewModel)
        }
    }

    private fun BasicSecureTextFieldViewModel.text(): String =
        basicSecureTextFieldUiState.value.textFieldState.text.toString()

    private fun BasicSecureTextFieldViewModel.isPasswordVisible(): Boolean =
        basicSecureTextFieldUiState.value.isPasswordVisible

    private fun secureField() = composeRule.onNode(hasSetTextAction())

    // ---------- Renderização inicial ----------

    @Test
    fun givenRoute_whenRendered_thenSecureFieldAndToggleAreDisplayed() {
        setRoute(newViewModel())

        secureField().assertIsDisplayed()
        composeRule.onNodeWithContentDescription(toggleWhenHidden).assertIsDisplayed()
    }

    @Test
    fun givenEmptyText_whenRendered_thenClearButtonIsNotDisplayed() {
        setRoute(newViewModel())

        composeRule.onNodeWithContentDescription(clearText).assertDoesNotExist()
    }

    @Test
    fun givenRoute_whenRendered_thenFieldIsMarkedAsPassword() {
        setRoute(newViewModel())

        val isPassword = secureField().fetchSemanticsNode().config
            .getOrNull(SemanticsProperties.Password)
        assertNotNull(isPassword)
    }

    // ---------- Digitação e botão de limpar ----------

    @Test
    fun givenUserTypes_whenTextChanges_thenViewModelStateIsUpdated() {
        val viewModel = newViewModel()
        setRoute(viewModel)

        secureField().performTextInput("abc123")

        composeRule.runOnIdle { assertEquals("abc123", viewModel.text()) }
    }

    @Test
    fun givenUserTypes_whenTextIsNotEmpty_thenClearButtonAppears() {
        setRoute(newViewModel())

        secureField().performTextInput("abc")

        composeRule.onNodeWithContentDescription(clearText).assertIsDisplayed()
    }

    @Test
    fun givenTextTyped_whenClearClicked_thenTextIsEmptyAndClearButtonDisappears() {
        val viewModel = newViewModel()
        setRoute(viewModel)
        secureField().performTextInput("abc")

        composeRule.onNodeWithContentDescription(clearText).performClick()

        composeRule.runOnIdle { assertEquals("", viewModel.text()) }
        composeRule.onNodeWithContentDescription(clearText).assertDoesNotExist()
    }

    @Test
    fun givenTextTyped_whenClearClicked_thenPasswordVisibilityIsPreserved() {
        val viewModel = newViewModel()
        setRoute(viewModel)
        secureField().performTextInput("abc")
        composeRule.onNodeWithContentDescription(toggleWhenHidden).performClick()

        composeRule.onNodeWithContentDescription(clearText).performClick()

        composeRule.runOnIdle { assertTrue(viewModel.isPasswordVisible()) }
    }

    // ---------- Visibilidade da senha ----------

    @Test
    fun givenPasswordHidden_whenToggleClicked_thenPasswordBecomesVisible() {
        val viewModel = newViewModel()
        setRoute(viewModel)

        composeRule.onNodeWithContentDescription(toggleWhenHidden).performClick()

        composeRule.runOnIdle { assertTrue(viewModel.isPasswordVisible()) }
        composeRule.onNodeWithContentDescription(toggleWhenVisible).assertIsDisplayed()
    }

    @Test
    fun givenPasswordVisible_whenToggleClickedAgain_thenPasswordIsHiddenAgain() {
        val viewModel = newViewModel()
        setRoute(viewModel)
        composeRule.onNodeWithContentDescription(toggleWhenHidden).performClick()

        composeRule.onNodeWithContentDescription(toggleWhenVisible).performClick()

        composeRule.runOnIdle { assertFalse(viewModel.isPasswordVisible()) }
        composeRule.onNodeWithContentDescription(toggleWhenHidden).assertIsDisplayed()
    }

    // Obs.: o semantics sempre expõe o texto cru em EditableText; a máscara é verificada pelo
    // modo de ofuscação entregue ao BasicSecureTextField.

    @Test
    fun givenPasswordHidden_whenRendered_thenObfuscationModeRevealsOnlyLastTyped() {
        val viewModel = newViewModel()
        setRoute(viewModel)

        composeRule.runOnIdle {
            assertEquals(
                TextObfuscationMode.RevealLastTyped,
                viewModel.basicSecureTextFieldUiState.value.textObfuscationMode
            )
        }
    }

    @Test
    fun givenPasswordHidden_whenToggleClicked_thenObfuscationModeIsVisible() {
        val viewModel = newViewModel()
        setRoute(viewModel)

        composeRule.onNodeWithContentDescription(toggleWhenHidden).performClick()

        composeRule.runOnIdle {
            assertEquals(
                TextObfuscationMode.Visible,
                viewModel.basicSecureTextFieldUiState.value.textObfuscationMode
            )
        }
    }

    // ---------- Persistência no SavedStateHandle ----------

    @Test
    fun givenSavedText_whenViewModelIsRecreated_thenTextIsRestoredAndPasswordIsHidden() {
        // Simula morte do processo: grava o estado do handle em um Bundle e recria o ViewModel.
        val firstHandle = SavedStateHandle()
        val firstViewModel = newViewModel(firstHandle)
        setRoute(firstViewModel)
        secureField().performTextInput("segredo")
        composeRule.onNodeWithContentDescription(toggleWhenHidden).performClick()

        val savedState = firstHandle.savedStateProvider().saveState()
        val restoredViewModel = newViewModel(SavedStateHandle.createHandle(savedState, null))

        assertEquals("segredo", restoredViewModel.text())
        // isPasswordVisible é propositalmente NÃO persistido (segurança): volta oculto.
        assertFalse(restoredViewModel.isPasswordVisible())
    }
}
