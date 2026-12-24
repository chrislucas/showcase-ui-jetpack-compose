package com.br.showcasejetpackcompose.feature.fabmenu.presentation.component

import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Teste instrumentado (androidTest) do [ExpandableFloatingMenu].
 *
 * Componente `internal` stateless controlado por `isExpanded` + `onToggleMenu`, com itens do
 * tipo [FloatingMenuItemModel] renderizados por `FloatingMenuItem`. Roda em dispositivo/emulador
 * real (AndroidJUnit4) — bom para validar as animações de expand/collapse e a rotação do FAB.
 *
 * Observação: os itens (`FloatingMenuItem`) NÃO possuem testTag; use onNodeWithText(label) ou
 * onNodeWithContentDescription(label) para localizá-los. O FAB de toggle usa
 * contentDescription = "Toggle Menu".
 */
@RunWith(AndroidJUnit4::class)
class ExpandableFloatingMenuUITest {

    /**
     * Por que o composeRule é importante?
     * O [createComposeRule] fornece o host de composição: `setContent { }`, sincronização
     * automática de recomposições/animações/snapshots antes de cada asserção (anti-flakiness),
     * finders, ações de interação e isolamento da árvore de UI entre testes.
     * Precisa ser pública (@get:Rule em `val` público); se privada, o JUnit não aplica a regra
     * via reflection e o campo fica nulo (NullPointerException).
     */
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun givenCollapsedMenu_whenRendered_thenOnlyToggleFabIsDisplayed() {
        // GUIA:
        // - isExpanded = false: itens ocultos; apenas o FAB "Toggle Menu" visível.
    }

    @Test
    fun givenExpandedMenu_whenRendered_thenAllItemLabelsAreDisplayed() {
        // GUIA:
        // - isExpanded = true: cada label (ex.: "Adicionar", "Remover") é exibido.
    }

    @Test
    fun givenMenu_whenToggleFabClicked_thenOnToggleMenuIsInvoked() {
        // GUIA:
        // - Clicar no FAB "Toggle Menu" chama onToggleMenu (independe de estar expandido ou não).
    }

    @Test
    fun givenExpandedMenu_whenItemClicked_thenThatItemOnClickIsInvoked() {
        // GUIA:
        // - Clicar no mini FAB de um item dispara o onClick daquele FloatingMenuItemModel.
    }

    @Test
    fun givenExpandedState_whenToggleFabRendered_thenIconIsRotated45Degrees() {
        // GUIA:
        // - Validar a rotação do ícone do FAB (0f colapsado -> 45f expandido).
    }

    @Test
    fun givenEmptyItemsList_whenExpanded_thenOnlyToggleFabIsDisplayed() {
        // GUIA:
        // - Lista vazia: nenhum item renderizado; apenas o FAB de toggle.
    }

    @Test
    fun givenEachItem_whenRendered_thenIconContentDescriptionEqualsLabel() {
        // GUIA:
        // - FloatingMenuItem define contentDescription = label no Icon (acessibilidade).
    }
}
