package com.br.showcasejetpackcompose.feature.securetextfield.presentation.component

import android.app.Application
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
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import com.br.showcasejetpackcompose.feature.securetextfield.presentation.viewmodel.BasicSecureTextFieldViewModel

/**
 * Teste unitário (JVM) do [StateBasedStatelessBasicSecureTextFieldRoute] rodando com Robolectric.
 *
 * O Route liga o [BasicSecureTextFieldViewModel] ao composable stateless. Por isso o ViewModel é
 * criado manualmente com um [SavedStateHandle] vazio e injetado no Route: assim o teste controla
 * e inspeciona o estado sem depender de Activity/ViewModelStoreOwner.
 *
 * Por que Robolectric (@RunWith(RobolectricTestRunner::class))?
 * Ele simula o framework Android na JVM, permitindo testar Compose UI sem emulador. @Config(sdk = [34])
 * fixa o SDK emulado.
 * `application = Application::class` evita subir o CustomApplication (que inicializa o MapLibre,
 * com código nativo que não roda na JVM) — este teste não depende dele.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = Application::class)
class StateBasedStatelessBasicSecureTextFieldTest {

    /**
     * O [createComposeRule] gerencia o host de composição (setContent, sincronização de
     * recomposições/snapshots antes de cada asserção). A regra precisa ser pública.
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

    // Obs.: o semantics do Compose sempre expõe o texto cru em EditableText (a máscara é feita
    // na renderização e pela flag Password para acessibilidade). Por isso a máscara é verificada
    // pelo modo de ofuscação que o Route entrega ao BasicSecureTextField.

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
