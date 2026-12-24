package com.br.showcasejetpackcompose.core.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import com.br.showcasejetpackcompose.core.ui.FabMenuItem
import com.br.showcasejetpackcompose.core.ui.FabMenuItemComponent

/**
 * Teste instrumentado (androidTest) do [FabMenuItemComponent].
 *
 * Roda em dispositivo/emulador real com AndroidJUnit4 — ambiente mais próximo de produção.
 */
@RunWith(AndroidJUnit4::class)
class FabMenuItemComponentUITest {

    /**
     * Por que o composeRule é importante?
     * O [createComposeRule] cria e gerencia o host de composição do teste: fornece o
     * `setContent { }`, sincroniza automaticamente recomposições/animações/snapshots antes de
     * cada asserção (reduz flakiness), expõe os finders (onNodeWithTag) e as ações
     * (performClick) e isola a árvore de UI entre os testes.
     * A @get:Rule precisa ser pública; se for privada, o JUnit não consegue aplicá-la via
     * reflection e o campo fica nulo, gerando NullPointerException.
     */
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun givenFabMenuItemComponent_whenClicked_thenClickedIsTrue() {
        // Caso já implementado: clicar no mini FAB dispara onItemClick.
        var clicked = false
        val onItemClick = { clicked = true }
        val item = FabMenuItem(icon = Icons.Default.Add, label = "Add Item", onClick = onItemClick)

        composeRule.setContent {
            FabMenuItemComponent(item = item, onItemClick = onItemClick)
        }

        composeRule.onNodeWithTag("FabMenuItemComponent_${item.label}")
            .assertIsDisplayed()

        composeRule.onNodeWithTag("SmallFloatingActionButton_${item.label}")
            .assertIsDisplayed()
            .performClick()

        assertTrue(clicked)
    }

    @Test
    fun givenFabMenuItem_whenRendered_thenLabelTextIsDisplayed() {
        // GUIA:
        // - Montar o componente e verificar que o rótulo (item.label) é exibido via onNodeWithText.
    }

    @Test
    fun givenFabMenuItem_whenRendered_thenIconHasContentDescriptionEqualToLabel() {
        // GUIA:
        // - O Icon usa contentDescription = item.label. Verificar via onNodeWithContentDescription
        //   para garantir acessibilidade (leitor de tela).
    }

    @Test
    fun givenFabMenuItem_whenRendered_thenRowAndButtonUseExpectedTestTags() {
        // GUIA:
        // - Confirmar que existem os nós "FabMenuItemComponent_<label>" (Row) e
        //   "SmallFloatingActionButton_<label>" (mini FAB), garantindo a estabilidade das tags.
    }

    @Test
    fun givenItemOnClick_whenButtonClicked_thenOnItemClickIsInvokedNotItemOnClickDirectly() {
        // GUIA:
        // - Separar os callbacks: passar item.onClick distinto de onItemClick.
        // - O componente dispara APENAS o parâmetro onItemClick ao clicar no mini FAB;
        //   item.onClick não deve ser chamado diretamente por FabMenuItemComponent.
    }
}
