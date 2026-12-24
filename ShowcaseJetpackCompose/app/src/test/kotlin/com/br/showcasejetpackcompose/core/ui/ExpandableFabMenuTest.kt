package com.br.showcasejetpackcompose.core.ui

import androidx.compose.ui.test.junit4.v2.createComposeRule
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import com.br.showcasejetpackcompose.core.ui.ExpandableFabMenu

/**
 * Teste unitário (JVM) do [ExpandableFabMenu] rodando com Robolectric.
 *
 * Por que rodar com Robolectric (@RunWith(RobolectricTestRunner::class))?
 * Simula o framework Android na JVM, executando os testes de Compose UI sem emulador —
 * rápido e adequado ao CI. @Config(sdk = [34]) fixa o SDK emulado.
 * Nota: animações baseadas em tempo real podem exigir controle do relógio de teste; prefira
 * asserções de estado (visível/oculto) a asserções sobre valores intermediários de animação.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ExpandableFabMenuTest {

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
        // - expanded = false: itens não exibidos; apenas o FAB principal ("Open Menu").
    }

    @Test
    fun givenExpandedMenu_whenRendered_thenAllItemsAreDisplayed() {
        // GUIA:
        // - expanded = true: cada item da lista é exibido; FAB principal ("Close Menu").
    }

    @Test
    fun givenMainFab_whenClicked_thenOnExpandedChangeIsInvokedWithToggledValue() {
        // GUIA:
        // - Clicar no FAB principal chama onExpandedChange(!expanded).
    }

    @Test
    fun givenExpandedMenu_whenItemClicked_thenItemOnClickIsInvoked() {
        // GUIA:
        // - Clicar em um item dispara o onClick daquele item.
    }

    @Test
    fun givenEmptyItemsList_whenExpanded_thenOnlyMainFabIsDisplayed() {
        // GUIA:
        // - Lista vazia: nenhum item; apenas o FAB principal.
    }
}
