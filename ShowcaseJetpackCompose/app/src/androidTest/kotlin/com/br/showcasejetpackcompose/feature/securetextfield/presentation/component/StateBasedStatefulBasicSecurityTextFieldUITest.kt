package com.br.showcasejetpackcompose.feature.securetextfield.presentation.component

import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.text.TextLayoutResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Teste instrumentado (androidTest) do [StateBasedStatefulBasicSecurityTextField].
 *
 * Roda em um dispositivo/emulador real com o runner AndroidJUnit4. É o ambiente mais
 * fiel ao comportamento de produção (renderização, IME/teclado, animações reais),
 * complementando o teste Robolectric que roda na JVM.
 */
@RunWith(AndroidJUnit4::class)
class StateBasedStatefulBasicSecurityTextFieldUITest {

    /**
     * Por que o composeRule é importante?
     * O [createComposeRule] provê o host de composição do teste: oferece o `setContent { }`,
     * sincroniza automaticamente as recomposições/animações/snapshots antes de cada asserção
     * (reduzindo flakiness), expõe os finders e as ações de interação e garante o isolamento
     * da árvore de UI entre os testes.
     * A regra precisa ser pública (@get:Rule em `val` público) para o JUnit aplicá-la por
     * reflection; se for privada, o campo fica nulo e gera NullPointerException.
     */
    @get:Rule
    val composeRule = createComposeRule()

    /**
     * Texto REALMENTE desenhado pelo campo (já ofuscado), lido do TextLayoutResult.
     * O semantics (EditableText/assertTextEquals) sempre expõe o texto cru, então não serve
     * para verificar a máscara.
     */
    private fun displayedText(): String {
        val results = mutableListOf<TextLayoutResult>()
        val node = composeRule.onNodeWithTag("BasicSecureTextField").fetchSemanticsNode()
        composeRule.runOnUiThread {
            node.config[SemanticsActions.GetTextLayoutResult].action?.invoke(results)
        }
        return results.first().layoutInput.text.text
    }

    @Test
    fun givenTextField_whenRendered_thenSecureFieldIsDisplayed() {
        // GUIA:
        // - Montar o componente e verificar que o campo seguro é exibido.
        // - Sem testTag no componente: avaliar adicionar um para localização estável.
        composeRule.setContent {
            StateBasedStatefulBasicSecurityTextField()
        }

        composeRule.onNodeWithTag("StateBasedStatefulBasicSecurityTextField")
            .assertExists()
            .assertIsDisplayed()
    }

    @Test
    fun givenEmptyField_whenTextIsTyped_thenStateHoldsTheTypedValue() {
        // GUIA:
        // - performTextInput de uma senha e validar que o TextFieldState guarda o valor.
        composeRule.setContent {
            StateBasedStatefulBasicSecurityTextField()
        }

        composeRule.onNodeWithTag("BasicSecureTextField")
            .assertExists()
            .assertIsDisplayed()
            .performTextInput("MySecretPassword")

        composeRule.onNodeWithTag("BasicSecureTextField")
            .assertTextEquals("MySecretPassword")
    }

    @Test
    fun givenTextTyped_whenObfuscationIsActive_thenCharactersAreMaskedNotPlainText() {
        // Com RevealLastTyped (padrão), inserir várias letras de uma vez não revela nenhuma:
        // o que é desenhado são só os caracteres de máscara, nunca a senha em texto puro.
        composeRule.setContent {
            StateBasedStatefulBasicSecurityTextField()
        }
        val password = "MySecretPassword"

        composeRule.onNodeWithTag("BasicSecureTextField").performTextInput(password)

        val shown = displayedText()
        assertNotEquals(password, shown)
        assertFalse(shown.contains(password))
        assertEquals(password.length, shown.length)
        assertTrue("Esperava só caracteres de máscara, mas veio: $shown", shown.all { it == MASK })
    }

    @Test
    fun givenRevealLastTyped_whenNewCharTyped_thenOnlyLastCharIsTemporarilyVisible() {
        // RevealLastTyped só revela quando UM caractere é digitado por vez (como num teclado).
        composeRule.setContent {
            StateBasedStatefulBasicSecurityTextField()
        }
        val field = composeRule.onNodeWithTag("BasicSecureTextField")

        field.performTextInput("a")
        assertEquals("a", displayedText())

        field.performTextInput("b")
        // O anterior volta a ser mascarado e apenas o último fica visível.
        assertEquals("${MASK}b", displayedText())

        // Passado o tempo de revelação, o último também é ofuscado.
        composeRule.mainClock.advanceTimeBy(REVEAL_TIMEOUT_MS)
        assertEquals("$MASK$MASK", displayedText())
    }

    @Test
    fun givenRealKeyboard_whenImeActionTriggered_thenFieldBehavesCorrectly() {
        // O campo não define ImeAction/onKeyboardAction (usa o padrão do BasicSecureTextField),
        // então a "ação" do teclado (Enter) não deve fazer nada além de manter o campo coerente:
        // continua focado, não insere quebra de linha (campo é single-line) e não altera o texto.
        composeRule.setContent {
            StateBasedStatefulBasicSecurityTextField()
        }
        val field = composeRule.onNodeWithTag("BasicSecureTextField")

        // clica no campo
        field.performClick()
        // confirma o fogo
        field.assertIsFocused()
        // digita a senha
        field.performTextInput("MySecretPassword")
        // pressiona o enter com performKeyInput
        field.performKeyInput { pressKey(Key.Enter) }
        // confirma o foco
        field.assertIsFocused()
        // confirma se o texto digita é o que consta no componente
        field.assertTextEquals("MySecretPassword")
        // sem quebra de linha
        assertFalse(displayedText().contains("\n"))
    }
}

private const val MASK = '\u2022'
private const val REVEAL_TIMEOUT_MS = 2_000L
