package com.br.showcasejetpackcompose.feature.fabmenu.presentation.component

import androidx.compose.ui.test.junit4.v2.createComposeRule
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Teste unitário (JVM) do [StatefulMainScreenExpandableFloatingMenu] rodando com Robolectric.
 *
 * Por que rodar com Robolectric (@RunWith(RobolectricTestRunner::class))?
 * Executa a tela de Compose na JVM sem emulador/dispositivo — rápido e barato no CI.
 * @Config(sdk = [34]) fixa o SDK emulado.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class StatefulMainScreenFloatMenuTest {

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
    fun givenScreen_whenLaunched_thenTitleAndMainContentAreDisplayed() {
        // GUIA:
        // - Verificar título "Expandable Float menu " e texto "Main Screen Content".
    }

    @Test
    fun givenScreen_whenLaunched_thenMenuCollapsedAndOverlayHidden() {
        // GUIA:
        // - Estado inicial: itens ocultos e "Overlay Content" não exibido.
    }

    @Test
    fun givenToggleFab_whenClicked_thenMenuExpandsAndOverlayBecomesVisible() {
        // GUIA:
        // - Clicar no FAB "Toggle Menu" expande o menu e exibe o overlay.
    }

    @Test
    fun givenOverlayVisible_whenOverlayClicked_thenOverlayIsDismissed() {
        // GUIA:
        // - Clicar no overlay esconde o "Overlay Content".
    }

    @Test
    fun givenExpandedMenu_whenToggleFabClickedAgain_thenMenuCollapses() {
        // GUIA:
        // - Segundo clique recolhe o menu (itens somem).
    }
}
