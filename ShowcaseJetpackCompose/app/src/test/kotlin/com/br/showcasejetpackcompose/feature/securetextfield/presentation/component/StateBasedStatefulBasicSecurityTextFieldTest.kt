package com.br.showcasejetpackcompose.feature.securetextfield.presentation.component

import android.app.Application
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.text.TextLayoutResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Teste unitário (JVM) do [StateBasedStatefulBasicSecurityTextField] rodando com Robolectric.
 *
 * Por que rodar com Robolectric (@RunWith(RobolectricTestRunner::class))?
 * Diferente do androidTest (que precisa de um emulador/dispositivo), o Robolectric
 * simula o framework Android dentro da JVM. Isso permite executar os mesmos testes de
 * Compose UI de forma muito mais rápida e barata no pipeline de CI, sem device conectado.
 * O @Config(sdk = [34], application = Application::class) fixa a versão de SDK que o Robolectric deve emular.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = Application::class)
class StateBasedStatefulBasicSecurityTextFieldTest {

    /**
     * Por que o composeRule é importante?
     * O [createComposeRule] cria e gerencia um host de composição (ComposeContentTestRule)
     * para o teste. Ele é responsável por:
     *  - fornecer o `setContent { }` onde o composable sob teste é montado;
     *  - sincronizar automaticamente com o Compose (recomposições, animações, snapshots)
     *    antes de cada asserção/interação, evitando testes "flaky";
     *  - expor os finders (onNodeWithTag/Text) e as ações (performClick/performTextInput);
     *  - instalar/desmontar a árvore de composição a cada teste (isolamento).
     * A anotação @get:Rule deve ser pública para o JUnit conseguir aplicá-la via reflection;
     * se for privada, o campo fica nulo e ocorre NullPointerException ao usar o composeRule.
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
        // - Montar StateBasedStatefulBasicSecurityTextField() via composeRule.setContent.
        // - Verificar que o campo seguro é exibido (assertIsDisplayed).
        // - Obs.: o componente ainda não possui testTag; considere adicionar um testTag no
        //   BasicSecureTextField para localizar o nó de forma estável.

        composeRule.setContent {

        }
    }

    @Test
    fun givenEmptyField_whenTextIsTyped_thenStateHoldsTheTypedValue() {
        // GUIA:
        // - Digitar um texto (performTextInput) no campo.
        // - Verificar que o TextFieldState passa a conter o valor digitado
        //   (o estado é mantido internamente por rememberTextFieldState).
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
        assertTrue(
            "Esperava só caracteres de máscara, mas veio: $shown",
            shown.all { it == MASK }
        )
    }

    @Test
    fun givenRevealLastTyped_whenNewCharTyped_thenOnlyLastCharIsTemporarilyVisible() {
        // RevealLastTyped só revela quando UM caracter é digitado por vez (como num teclado).
        composeRule.setContent {
            StateBasedStatefulBasicSecurityTextField()
        }
        val field = composeRule.onNodeWithTag("BasicSecureTextField")

        /*
            Digitacao letra por letra
         */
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
    fun givenShowPasswordTrue_whenRendered_thenTextIsFullyVisible() {
        // GUIA:
        // - Este componente é Stateful e não expõe o toggle externamente.
        // - Guia para caso o toggle seja promovido: quando showPassword = true
        //   (TextObfuscationMode.Visible), o texto deve ser exibido integralmente.

        composeRule.setContent {
            StateBasedStatefulBasicSecurityTextField()
        }
    }

    @Test
    fun givenMultipleRecompositions_whenStateChanges_thenTypedTextSurvives() {
        // GUIA:
        // - Forçar recomposição (ex.: alternar algum estado) e verificar que o texto
        //   digitado persiste, comprovando o uso correto de rememberTextFieldState.
    }
}

private const val MASK = '\u2022'
private const val REVEAL_TIMEOUT_MS = 2_000L
