package com.br.showcasejetpackcompose.feature.fabmenu.presentation.component

import androidx.compose.ui.test.junit4.v2.createComposeRule
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Teste unitário (JVM) do [StatefulExpandableFabMenuScreen] rodando com Robolectric.
 *
 * Por que rodar com Robolectric (@RunWith(RobolectricTestRunner::class))?
 * Executa a tela de Compose na JVM sem emulador — rápido e barato no CI. Além disso, para
 * esta tela o Robolectric é vantajoso porque permite verificar o Toast via ShadowToast.
 * @Config(sdk = [34]) fixa o SDK emulado.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class StatefulExpandableFabMenuScreenTest {

    /**
     * Por que o composeRule é importante?
     * O [createComposeRule] gerencia o host de composição: `setContent { }`, sincronização de
     * recomposições/animações/snapshots antes de cada asserção (anti-flakiness), finders, ações
     * e isolamento entre testes.
     * A @get:Rule deve ser pública; privada causaria NullPointerException (reflection do JUnit).
     */
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun givenScreen_whenLaunched_thenTitleAndContentAreDisplayed() {
        // GUIA:
        // - Verificar título "Expandable Float menu " e texto "Content goes here".
    }

    @Test
    fun givenScreen_whenLaunched_thenMenuStartsCollapsed() {
        // GUIA:
        // - Estado inicial colapsado: itens não visíveis.
    }

    @Test
    fun givenCollapsedMenu_whenMainFabClicked_thenItemsBecomeVisible() {
        // GUIA:
        // - Clicar no FAB principal expande e exibe Add/Refresh/Remove.
    }

    @Test
    fun givenExpandedMenu_whenOverlayClicked_thenMenuCollapses() {
        // GUIA:
        // - Clicar no overlay recolhe o menu.
    }

    @Test
    fun givenExpandedMenu_whenAddItemClicked_thenAddToastIsShownViaShadowToast() {
        // GUIA:
        // - Clicar em "Add" e validar o texto do Toast com ShadowToast.getTextOfLatestToast().
    }
}
