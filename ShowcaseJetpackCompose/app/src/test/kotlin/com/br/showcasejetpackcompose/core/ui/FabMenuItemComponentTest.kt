package com.br.showcasejetpackcompose.core.ui

import androidx.compose.ui.test.junit4.v2.createComposeRule
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import com.br.showcasejetpackcompose.core.ui.FabMenuItem
import com.br.showcasejetpackcompose.core.ui.FabMenuItemComponent

/**
 * Teste unitário (JVM) do [FabMenuItemComponent] rodando com Robolectric.
 *
 * Por que rodar com Robolectric (@RunWith(RobolectricTestRunner::class))?
 * O Robolectric simula o framework Android na JVM, permitindo executar os testes de Compose
 * UI sem emulador/dispositivo — muito mais rápido e barato no CI. @Config(sdk = [34]) fixa a
 * versão de SDK emulada.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class FabMenuItemComponentTest {

    /**
     * Por que o composeRule é importante?
     * O [createComposeRule] gerencia o host de composição: fornece `setContent { }`, sincroniza
     * recomposições/animações/snapshots antes de cada asserção (anti-flakiness), expõe finders
     * e ações de interação e isola a árvore de UI entre testes.
     * A @get:Rule deve ser pública; se for privada o JUnit não a aplica (reflection) e o campo
     * fica nulo, causando NullPointerException.
     */
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun givenFabMenuItem_whenRendered_thenLabelTextIsDisplayed() {
        // GUIA:
        // - Montar FabMenuItemComponent com um FabMenuItem e verificar que o rótulo é exibido.
    }

    @Test
    fun givenFabMenuItem_whenRendered_thenIconHasContentDescriptionEqualToLabel() {
        // GUIA:
        // - Verificar contentDescription do Icon = item.label (acessibilidade).
    }

    @Test
    fun givenMiniFab_whenClicked_thenOnItemClickIsInvoked() {
        // GUIA:
        // - Clicar no nó "SmallFloatingActionButton_<label>" e verificar que onItemClick dispara.
    }

    @Test
    fun givenItemOnClick_whenButtonClicked_thenOnItemClickIsInvokedNotItemOnClickDirectly() {
        // GUIA:
        // - Com callbacks distintos, confirmar que o componente aciona o parâmetro onItemClick,
        //   e não item.onClick diretamente.
    }

    @Test
    fun givenComponent_whenRendered_thenExpectedTestTagsExist() {
        // GUIA:
        // - Confirmar presença dos nós com as tags "FabMenuItemComponent_<label>" e
        //   "SmallFloatingActionButton_<label>".
    }
}
