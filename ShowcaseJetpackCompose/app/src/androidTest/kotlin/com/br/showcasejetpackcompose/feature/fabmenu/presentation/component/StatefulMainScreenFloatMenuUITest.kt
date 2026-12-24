package com.br.showcasejetpackcompose.feature.fabmenu.presentation.component

import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Teste instrumentado (androidTest) do [StatefulMainScreenExpandableFloatingMenu].
 *
 * Tela stateful completa que gerencia internamente `isMenuExpanded` e `showOverlayComponent`.
 * Combina Scaffold + TopAppBar + [ExpandableFloatingMenu] + [OverlayComponent]. Roda em
 * dispositivo/emulador real (AndroidJUnit4), ideal para validar o fluxo de ponta a ponta,
 * incluindo o overlay animado.
 */
@RunWith(AndroidJUnit4::class)
class StatefulMainScreenFloatMenuUITest {

    /**
     * Por que o composeRule é importante?
     * O [createComposeRule] provê o host de composição: `setContent { }`, sincronização
     * automática de recomposições/animações/snapshots antes de cada asserção (anti-flakiness),
     * finders, ações de interação e isolamento da árvore de UI entre testes.
     * Precisa ser pública (@get:Rule em `val` público); se privada, o JUnit não aplica a regra
     * via reflection e o campo fica nulo (NullPointerException).
     */
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun givenScreen_whenLaunched_thenTitleAndMainContentAreDisplayed() {
        // GUIA:
        // - Verificar o título "Expandable Float menu " e o texto "Main Screen Content".
    }

    @Test
    fun givenScreen_whenLaunched_thenMenuIsCollapsedAndOverlayIsHidden() {
        // GUIA:
        // - Estado inicial: itens ("Adicionar"/"Remover") ocultos e overlay ("Overlay Content")
        //   não exibido.
    }

    @Test
    fun givenCollapsedMenu_whenToggleFabClicked_thenMenuExpandsAndOverlayBecomesVisible() {
        // GUIA:
        // - Clicar no FAB "Toggle Menu": isMenuExpanded = true, showOverlayComponent = true.
        // - Verificar que "Adicionar"/"Remover" e "Overlay Content" aparecem.
    }

    @Test
    fun givenExpandedMenu_whenToggleFabClickedAgain_thenMenuCollapses() {
        // GUIA:
        // - Segundo clique no FAB recolhe o menu (itens somem).
        // - Atenção à lógica de showOverlayComponent no toggle (ver onToggleMenu da tela).
    }

    @Test
    fun givenOverlayVisible_whenOverlayClicked_thenOverlayIsDismissed() {
        // GUIA:
        // - Com o overlay visível, clicar nele define showOverlayComponent = false
        //   (OverlayComponent.onClick inverte o estado).
    }

    @Test
    fun givenExpandedMenu_whenItemClicked_thenItsOnClickIsInvoked() {
        // GUIA:
        // - Clicar em "Adicionar" ou "Remover" dispara o onClick do respectivo
        //   FloatingMenuItemModel (na tela, hoje são lambdas vazios — validar a chamada
        //   quando houver comportamento, ou injetar itens de teste).
    }

    @Test
    fun givenOverlay_whenVisible_thenOverlayContentTextIsDisplayed() {
        // GUIA:
        // - Verificar que o texto "Overlay Content" aparece quando o overlay está visível.
    }
}
