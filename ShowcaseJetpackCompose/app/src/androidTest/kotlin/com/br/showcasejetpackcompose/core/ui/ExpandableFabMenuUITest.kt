package com.br.showcasejetpackcompose.core.ui

import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import com.br.showcasejetpackcompose.core.ui.ExpandableFabMenu
import com.br.showcasejetpackcompose.core.ui.FabMenuItemComponent

/**
 * Teste instrumentado (androidTest) do [ExpandableFabMenu].
 *
 * Componente stateless controlado por `expanded` + `onExpandedChange`. Roda em
 * dispositivo/emulador real (AndroidJUnit4), ideal para validar as animações de
 * expand/collapse e a rotação do FAB em condições próximas de produção.
 */
@RunWith(AndroidJUnit4::class)
class ExpandableFabMenuUITest {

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
    fun givenCollapsedMenu_whenRendered_thenOnlyMainFabIsDisplayedAndItemsAreHidden() {
        // GUIA:
        // - expanded = false: apenas o FAB principal visível; itens (FabMenuItemComponent) ocultos.
        // - O FAB principal tem contentDescription "Open Menu" quando colapsado.
    }

    @Test
    fun givenExpandedMenu_whenRendered_thenAllItemsAreDisplayed() {
        // GUIA:
        // - expanded = true com uma lista de itens: verificar que cada item é exibido.
        // - O FAB principal tem contentDescription "Close Menu" quando expandido.
    }

    @Test
    fun givenCollapsedMenu_whenMainFabClicked_thenOnExpandedChangeInvokedWithTrue() {
        // GUIA:
        // - Clicar no FAB principal com expanded = false deve chamar onExpandedChange(true).
    }

    @Test
    fun givenExpandedMenu_whenMainFabClicked_thenOnExpandedChangeInvokedWithFalse() {
        // GUIA:
        // - Clicar no FAB principal com expanded = true deve chamar onExpandedChange(false).
    }

    @Test
    fun givenExpandedMenu_whenItemClicked_thenThatItemOnClickIsInvoked() {
        // GUIA:
        // - Clicar em um item específico deve disparar o item.onClick correspondente
        //   (o menu encaminha o clique via FabMenuItemComponent { item.onClick() }).
    }

    @Test
    fun givenExpandedState_whenMainFabRendered_thenIconIsRotated45Degrees() {
        // GUIA:
        // - Validar o feedback visual da rotação (0f colapsado, 45f expandido).
        // - Em instrumentado, a animação real ocorre; aguardar a estabilização antes de assert.
    }

    @Test
    fun givenEmptyItemsList_whenExpanded_thenOnlyMainFabIsDisplayed() {
        // GUIA:
        // - Lista vazia: nenhum item renderizado, apenas o FAB principal.
    }
}
