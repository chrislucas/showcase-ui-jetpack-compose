package com.br.showcasejetpackcompose.feature.fabmenu.presentation.component

import androidx.compose.ui.test.junit4.v2.createComposeRule
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Teste unitário (JVM) do [ExpandableFloatingMenu] rodando com Robolectric.
 *
 * Por que rodar com Robolectric (@RunWith(RobolectricTestRunner::class))?
 * Simula o framework Android na JVM, executando os testes de Compose UI sem emulador —
 * rápido e barato no CI. @Config(sdk = [34]) fixa o SDK emulado.
 * Nota: para animações, prefira asserções de estado (item visível/oculto) a valores
 * intermediários da animação.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ExpandableFloatingMenuTest {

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
    fun givenCollapsedMenu_whenRendered_thenItemsAreHidden() {
        // GUIA:
        // - isExpanded = false: itens não exibidos; apenas o FAB "Toggle Menu".
    }

    @Test
    fun givenExpandedMenu_whenRendered_thenAllItemLabelsAreDisplayed() {
        // GUIA:
        // - isExpanded = true: cada label do FloatingMenuItemModel é exibido.
    }

    @Test
    fun givenToggleFab_whenClicked_thenOnToggleMenuIsInvoked() {
        // GUIA:
        // - Clicar no FAB de toggle chama onToggleMenu.
    }

    @Test
    fun givenExpandedMenu_whenItemClicked_thenItemOnClickIsInvoked() {
        // GUIA:
        // - Clicar em um item dispara o onClick daquele item.
    }

    @Test
    fun givenEmptyItemsList_whenExpanded_thenOnlyToggleFabIsDisplayed() {
        // GUIA:
        // - Lista vazia: apenas o FAB de toggle.
    }
}
