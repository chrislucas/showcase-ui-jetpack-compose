package com.br.showcasejetpackcompose.feature.fabmenu.presentation.component

import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import com.br.showcasejetpackcompose.core.ui.ExpandableFabMenu

/**
 * Teste instrumentado (androidTest) do [StatefulExpandableFabMenuScreen].
 *
 * Tela stateful completa (Scaffold + TopAppBar + ExpandableFabMenu + overlay) que gerencia
 * internamente o estado `isMenuExpanded`. Roda em dispositivo/emulador real (AndroidJUnit4),
 * cenário ideal para validar o fluxo de ponta a ponta, incluindo Toast e overlay.
 */
@RunWith(AndroidJUnit4::class)
class StatefulExpandableFabMenuScreenUITest {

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
    fun givenScreen_whenLaunched_thenTopBarTitleAndContentAreDisplayed() {
        // GUIA:
        // - Verificar o título "Expandable Float menu " e o texto "Content goes here".
    }

    @Test
    fun givenScreen_whenLaunched_thenMenuStartsCollapsed() {
        // GUIA:
        // - Estado inicial isMenuExpanded = false: itens (Add/Refresh/Remove) não visíveis.
    }

    @Test
    fun givenCollapsedMenu_whenMainFabClicked_thenMenuExpandsAndShowsItems() {
        // GUIA:
        // - Clicar no FAB principal deve expandir e exibir os itens Add, Refresh e Remove.
    }

    @Test
    fun givenExpandedMenu_whenMainFabClickedAgain_thenMenuCollapses() {
        // GUIA:
        // - Clicar novamente deve recolher o menu (itens somem).
    }

    @Test
    fun givenExpandedMenu_whenOverlayClicked_thenMenuCollapses() {
        // GUIA:
        // - Com o menu expandido o BoxOverlay fica visível; clicar nele define isMenuExpanded = false.
    }

    @Test
    fun givenExpandedMenu_whenAddItemClicked_thenShowsAddToast() {
        // GUIA:
        // - Clicar em "Add" chama ctx.showToastMessage("Add clicked").
        // - Verificar o Toast em instrumentado (ex.: ShadowToast no Robolectric; em device,
        //   validar o efeito ou extrair a lógica para algo testável).
    }

    @Test
    fun givenExpandedMenu_whenRefreshOrRemoveClicked_thenCorrespondingToastIsShown() {
        // GUIA:
        // - Mesmo padrão para "Refresh clicked" e "Remove clicked".
    }
}
