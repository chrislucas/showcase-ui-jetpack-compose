# Compose test cheatsheet

Pasta do código: [`feature/labs/composetestcheatsheet/`](../../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/composetestcheatsheet/)

## Objetivo

Reservar um lugar para percorrer a "cola" (cheat sheet) de testes de UI do Compose inteira: **finders, matchers, assertions, actions, `ComposeTestRule` e `AndroidComposeTestRule`**. Por enquanto o lab só tem a intenção escrita: os dois arquivos contêm o texto do pedido que o autor fez a um assistente e o link da conversa. Os nomes dos arquivos (`LoginForm`, `SmartHomeScreen`) indicam as duas telas que serviriam de alvo dos testes, mas nenhuma foi implementada.

## Como abrir

**Home → Laboratório → Compose test cheatsheet**. O tópico aparece só com as anotações; não há exemplo executável nem Activity.

## O que tem

Só anotações (sem exemplo executável ainda): [`LoginForm.kt`](../../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/composetestcheatsheet/presentation/component/LoginForm.kt), [`SmartHomeScreen.kt`](../../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/composetestcheatsheet/presentation/component/SmartHomeScreen.kt).

Registro no catálogo: [`ComposeTestCheatsheetTopic.kt`](../../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/composetestcheatsheet/presentation/catalog/ComposeTestCheatsheetTopic.kt) (`notes = listOf("LoginForm.kt", "SmartHomeScreen.kt")`).

## O que observar

Ainda não há o que rodar. Quando houver, o que o lab deve deixar visível:

1. **A árvore de semântica** que o teste enxerga (`printToLog`), na forma mesclada e não mesclada (`useUnmergedTree = true`).
2. **Um finder para cada situação**: por texto, por `testTag`, por `contentDescription`, por matcher composto (`hasText(…) and hasClickAction()`).
3. **Sincronização**: o que `waitForIdle()` espera sozinho e o que precisa de `waitUntil { }` ou de relógio manual (`mainClock.autoAdvance = false`).
4. **Regra de teste**: `createComposeRule()` para um composable isolado e `createAndroidComposeRule<…>()` quando o teste precisa da Activity. Os testes do projeto já usam a variante `androidx.compose.ui.test.junit4.v2.createComposeRule`.

## Pendências e ideias

- Os dois arquivos `.kt` não têm código: só um comentário com o pedido e um link de conversa privada (inacessível para outra pessoa). Trocar pelo plano em si, escrito nesta pasta.
- [`ComposeTestCheatsheetTopic.kt`](../../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/composetestcheatsheet/presentation/catalog/ComposeTestCheatsheetTopic.kt) importa `ExampleModel` sem usar.
- Próximos passos plausíveis: implementar `LoginForm` (campos, erro de validação, botão desabilitado) e `SmartHomeScreen` (lista rolável, switches, estado de carregamento); escrever um teste por linha da cola em `app/src/test/…/feature/labs/composetestcheatsheet/`; usar o relógio do lab [`clockview`](../clockview/README.md) como caso de sincronização.

## Perguntas relacionadas

[`../02_perguntas_e_respostas.md`](../02_perguntas_e_respostas.md): perguntas **8 a 12**.
