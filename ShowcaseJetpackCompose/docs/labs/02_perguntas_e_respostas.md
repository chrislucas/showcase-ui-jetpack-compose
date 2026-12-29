# Laboratório — Perguntas e respostas (sênior → staff)

> Leia o [`README.md`](README.md) da categoria e o README do lab em questão antes (`docs/labs/<lab>/README.md`). Aqui não há GUIA nem teoria: cada pergunta aponta o exemplo do app que a demonstra (🛠️) ou diz que o lab ainda é só anotação.
> Etiquetas: **[Sênior]** domínio da API e das armadilhas · **[Staff]** design, escala (milhões de usuários), migração, observabilidade, influência na organização.
> Este documento não traz medições. Quando uma afirmação foi conferida rodando o projeto, ela está marcada com ✅; o resto vem da leitura do código e da documentação das APIs. O projeto usa Compose BOM 2026.11 (Compose 1.13), Kotlin 2.4 e `minSdk` 24.

## Índice

| # | Pergunta | Nível | Lab / exemplo |
|---|---|---|---|
| 1 | O que `stateIn(WhileSubscribed(5000))` faz no relógio? | Sênior | clockview / `ClockViewModel` |
| 2 | `collectAsStateWithLifecycle`: `STARTED` × `RESUMED` | Sênior | clockview / Simple Clock |
| 3 | Activity translúcida por cima: `onPause` ou `onStop`? | Sênior | clockview / Translucid Test |
| 4 | O comentário diz que tela dividida e diálogo derrubam para `STARTED`. Está certo? | Staff | clockview / Simple Clock |
| 5 | `repeatOnLifecycle` num `LaunchedEffect`: o que o componente próprio perde? | Sênior | clockview / Life Cycle Aware Clock |
| 6 | A tela só mostra `HH:mm`: `derivedStateOf` ou operador no fluxo? | Sênior | clockview / `ClockScreen` |
| 7 | Como testar o relógio, e o que no desenho atrapalha? | Staff | clockview / `ClockViewModel` |
| 8 | O que o teste de UI do Compose enxerga? Árvore mesclada × não mesclada | Sênior | composetestcheatsheet (anotação) |
| 9 | Finders, matchers, assertions e actions: como se encaixam? | Sênior | composetestcheatsheet (anotação) |
| 10 | `createComposeRule` × `createAndroidComposeRule` | Sênior | composetestcheatsheet (anotação) |
| 11 | O que `waitForIdle()` espera, e o que ele não vê? | Staff | composetestcheatsheet + clockview |
| 12 | `testTag`, texto ou semântica: qual a política para 40 times? | Staff | composetestcheatsheet (anotação) |
| 13 | Como `Modifier.blur` funciona e quanto custa? | Sênior | googlesnippets / Uniform Blur Image |
| 14 | `BlurredEdgeTreatment`: retângulo, forma ou sem recorte | Sênior | googlesnippets / Rectangle, Rounded, Unbounded |
| 15 | Como fazer um desfoque de movimento? | Sênior | googlesnippets / Directional Motion Blur Image |
| 16 | Desfoque progressivo num app com `minSdk` 24: o que você decide? | Staff | googlesnippets / Vertical Progressive Blur Image |
| 17 | O teste de fumaça passa, mas com `@GraphicsMode(NATIVE)` falha. O que isso ensina? | Staff | googlesnippets / exemplos progressivos |
| 18 | `RoundedPolygon` e `Morph`: como animar a troca de forma? | Sênior | googlesnippets (anotação) |
| 19 | Há telas vazias no catálogo e o CI está verde. Como evitar? | Staff | googlesnippets / Song List, Using Blur Scope |
| 20 | Como você animaria um gradiente de malha? | Sênior | liquidbackdrops (anotação) |
| 21 | Fundo animado contínuo em produção: o que precisa existir antes de lançar? | Staff | liquidbackdrops (anotação) |
| 22 | As três peças de um `Modifier.Node` e o papel do `equals` | Sênior | neonindication / Draw Modifier Node |
| 23 | "`Modifier.Node` substitui `drawBehind`" e "sem `drawContent()` o conteúdo fica por baixo": certo? | Sênior | neonindication / Draw Modifier Node |
| 24 | O lab se chama "neon indication" e não tem `Indication`. Como você chegaria lá? | Staff | neonindication + sonarindication |
| 25 | O que é uma `Indication` e por que `IndicationNodeFactory`? | Sênior | sonarindication / Sonar Button |
| 26 | Como uma animação dentro de um nó redesenha sem recompor? | Sênior | sonarindication / Sonar Button |
| 27 | `collect` × `collectLatest` nas interações: por que um sonar encurta e o outro não? | Staff | sonarindication / os dois exemplos |
| 28 | Code review: indicação de brilho | Staff | sonarindication + neonindication |
| 29 | Qual é a ordem de `Lifecycle.State`, e para que serve cada um? | Sênior | lifecycleaware / Lifecycle State Order |
| 30 | GPS numa tela: quem liga, quem desliga e em que estado? | Sênior | lifecycleaware / Location Map |
| 31 | `CollectEffect` com `Channel` ainda pode perder um efeito? | Staff | lifecycleaware / Collect Effect |
| 32 | O mapa sai da tela com a Activity ativa: quem o destrói? | Staff | lifecycleaware / Location Map |

---

## Clock view

### 1. [Sênior] O que `stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), initialValue)` faz no relógio?

**Resposta curta:** transforma um fluxo frio (o laço `while` que emite a hora e espera 1 s) num `StateFlow` quente, compartilhado, que só mantém o laço rodando enquanto alguém coleta. Quando o último coletor sai, o laço continua por mais 5 s e então é cancelado. O `StateFlow` guarda o último valor.

**Explicação aprofundada:** os 5 s existem por causa da mudança de configuração: numa rotação, a tela antiga para de coletar e a nova começa em milissegundos; o `ViewModel` sobrevive e o fluxo não reinicia. Com `WhileSubscribed(0)` o laço seria cancelado e recriado a cada rotação; com `Eagerly` ou `Lazily` ele rodaria com o app em segundo plano até o `ViewModel` morrer. Dois detalhes do lab: `initialValue` é calculado uma vez, na criação do `ViewModel` (a hora daquele instante); e, ao voltar depois de mais de 5 s, `value` ainda é a última hora emitida. O atraso não aparece por muito tempo porque a primeira coisa que o laço faz ao recomeçar é emitir.

**Follow-ups prováveis:**
- *O `while (currentCoroutineContext().isActive)` é necessário?* → não muda o comportamento: `delay` e `emit` já respeitam cancelamento. `while (true)` funcionaria igual.
- *E `replayExpirationMillis`?* → faria o `StateFlow` voltar ao `initialValue` depois de parado. Aqui pioraria: o valor inicial é a hora de criação do `ViewModel`.

**O que diferencia uma resposta staff:** dizer que `WhileSubscribed` só economiza alguma coisa se a UI de fato parar de coletar em segundo plano; a regra da equipe precisa cobrir os dois lados (como expor no `ViewModel` e como coletar na tela).

🛠️ Exemplo: `ClockViewModel` em [`ClockViewModel.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/clockview/presentation/viewmodel/ClockViewModel.kt). No app: Home → Laboratório → Clock view → Simple Clock.

---

### 2. [Sênior] `collectAsStateWithLifecycle`: qual a diferença para `collectAsState`, e quando trocar `STARTED` por `RESUMED`?

**Resposta curta:** `collectAsState` coleta enquanto o composable está na composição, mesmo com o app em segundo plano. `collectAsStateWithLifecycle` coleta só enquanto o ciclo de vida está em `minActiveState` ou acima (padrão `STARTED`) e cancela a coleta abaixo disso. `RESUMED` faz a tela parar de atualizar assim que recebe `onPause`, mesmo ainda visível.

**Explicação aprofundada:** o lab usa `RESUMED` de propósito, para ver o efeito: com a Activity translúcida por cima, a tela de trás continua visível e a hora fica congelada. O próprio comentário do código conclui que, para um relógio, `STARTED` é o indicado. `RESUMED` serve para trabalho que só faz sentido com a tela em primeiro plano e interagindo (câmera, sensores de alta frequência). O texto da tela mostra o estado atual porque `ClockScreen` lê `LocalLifecycleOwner.current.lifecycle.currentStateAsState()`.

**Follow-ups prováveis:**
- *A coleta cancelada perde valores?* → num `StateFlow`, não importa: ao voltar, o coletor recebe o valor atual. Para eventos únicos, sim; por isso eventos não devem depender desse canal sem uma estratégia.
- *Onde fica o custo se eu esquecer?* → o fluxo de origem (GPS, banco, rede) fica ativo em segundo plano, porque ainda há assinante.

**O que diferencia uma resposta staff:** tratar a visibilidade como requisito de produto: conteúdo visível com dado parado é um defeito, e é o que `RESUMED` produz em tela dividida em versões antigas, em picture-in-picture e atrás de janelas translúcidas.

🛠️ Exemplo: `SimpleClockComponent` em [`ClockComponent.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/clockview/presentation/component/ClockComponent.kt). No app: Home → Laboratório → Clock view → Simple Clock.

---

### 3. [Sênior] Uma Activity translúcida abre por cima da tela do relógio. A de trás recebe `onPause`, `onStop` ou os dois?

**Resposta curta:** só `onPause`. `onStop` é chamado quando a Activity deixa de estar visível; como a de cima é translúcida, a de trás continua visível e fica em `STARTED`. Se a de cima fosse opaca, a de trás receberia `onPause` e depois `onStop` (estado `CREATED`).

**Explicação aprofundada:** o que torna a janela translúcida é o tema, não o Compose: `TranslucidTestActivity` usa `Theme.TransparentTest` no manifesto, com `android:windowIsTranslucent = true` e fundo de janela transparente. O comentário em `Greeting` registra a segunda metade: o `Scaffold` pinta `colorScheme.background` por padrão e cobriria tudo, por isso o lab passa `containerColor = Color.Black.copy(alpha = 0.5f)`. Ao tocar em "Fechar", a Activity de cima termina e a de trás volta a `RESUMED`.

**Follow-ups prováveis:**
- *O que acontece com os dois relógios nesse momento?* → "Simple Clock" (`RESUMED`) congela; "Life Cycle Aware Clock" (`STARTED`) continua.
- *Em qual callback salvar um rascunho?* → em `onStop` (ou continuamente): `onPause` deve ser rápido porque a próxima Activity espera por ele; e `onStop` pode não ocorrer enquanto a Activity estiver só parcialmente coberta.

**O que diferencia uma resposta staff:** lembrar dos casos reais com o mesmo efeito: diálogo de permissão, telas de pagamento e de login de SDKs de terceiros costumam ser Activities translúcidas. Trabalho que para em `onPause` para nesses momentos.

🛠️ Exemplo: `TranslucidTestActivity` em [`TranslucidTestActivity.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/clockview/presentation/screen/TranslucidTestActivity.kt). No app: Home → Laboratório → Clock view → Simple Clock → botão "Click".

---

### 4. [Staff] O comentário de `SimpleClockComponent` diz que "diálogo do sistema, janela flutuante ou Split-Screen" levam a tela para `STARTED`, e que a coleta para "assim que a tela perde o foco de entrada". Você aprovaria esse texto?

**Resposta curta:** não como está. Ele mistura três coisas: ciclo de vida, foco de janela e visibilidade. O que rebaixa a Activity para `STARTED` é **outra Activity** assumir o primeiro plano sem cobri-la. Um diálogo do próprio Compose não faz isso, perder o foco de janela não faz isso, e a tela dividida deixou de fazer a partir do Android 10.

**Explicação aprofundada:**
- **Tela dividida**: desde o Android 10 (API 29) existe "multi-resume": todas as Activities visíveis em modo multijanela ficam em `RESUMED`. Antes, só a que tinha o foco. O comentário descreve o comportamento antigo.
- **Diálogo**: o diálogo de permissão é uma Activity do sistema, translúcida: a tela recebe `onPause`. Já `Dialog`/`AlertDialog` do Compose abrem outra janela da **mesma** Activity: o ciclo de vida não muda.
- **Foco de entrada**: abrir a cortina de notificações tira o foco da janela (`onWindowFocusChanged(false)`), mas não chama `onPause`. "Perder o foco" não é sinônimo de sair de `RESUMED`.

O lab prova só um desses casos (a Activity translúcida). Os outros são afirmações não testadas dentro de um comentário que parece documentação.

**Follow-ups prováveis:**
- *Então em que usar `RESUMED`?* → recurso exclusivo de quem está em primeiro plano. E, com multi-resume, até a câmera pede cuidado: existe `onTopResumedActivityChanged` para saber quem é a Activity "principal" entre as retomadas.
- *Como você corrigiria o texto?* → uma tabela "situação → callback → estado", com a versão do Android, e uma linha dizendo o que foi observado no aparelho e o que veio da documentação.

**O que diferencia uma resposta staff:** tratar comentário de código como artefato revisável. Um texto confiante e errado sobre ciclo de vida vira regra de equipe; a correção é ligar cada afirmação a um experimento do lab ou a uma fonte.

🛠️ Exemplo: `SimpleClockComponent` em [`ClockComponent.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/clockview/presentation/component/ClockComponent.kt). No app: Home → Laboratório → Clock view → Simple Clock (teste em tela dividida num aparelho com Android 10 ou superior).

---

### 5. [Sênior] `LifeCycleAwareClockComponent` coleta com `repeatOnLifecycle` dentro de um `LaunchedEffect`. O que essa versão perde em relação a `collectAsStateWithLifecycle`?

**Resposta curta:** nada de essencial no caso do relógio (o mecanismo por baixo é o mesmo), mas o componente genérico tem dois problemas: usa `LaunchedEffect(lifecycleOwner)` e captura `onStateActive` e `minActiveState` da primeira composição; e obriga quem usa a criar e alimentar o estado na mão.

**Explicação aprofundada:** `ComponentLifecycleAware` (em `core/common`) faz `LaunchedEffect(lifecycleOwner) { lifecycle.repeatOnLifecycle(minActiveState) { onStateActive() } }`. Se o chamador mudar `minActiveState` ou passar uma lambda que captura outro valor, o efeito não reinicia e continua com os antigos. No lab funciona porque a lambda só usa o `viewModel` e um `MutableState`, que não mudam. A correção é incluir `minActiveState` na chave e ler a lambda por `rememberUpdatedState`. O outro custo é o código do chamador: `var uiClock by remember { mutableStateOf(viewModel.clockFlow.value) }` mais um `collect { uiClock = it }` reproduzem à mão o que a função da biblioteca já entrega.

**Follow-ups prováveis:**
- *Por que `repeatOnLifecycle` e não `launchWhenStarted`?* → `launchWhen…` só suspende a corrotina; o fluxo de origem continua ativo. `repeatOnLifecycle` cancela e relança. As funções `launchWhen…` foram descontinuadas por isso.
- *Quando um efeito ligado ao ciclo de vida faz sentido?* → para efeitos que não são "coletar estado": iniciar e parar um player, registrar um listener. Para isso existem `LifecycleStartEffect` e `LifecycleResumeEffect`.

**O que diferencia uma resposta staff:** reconhecer o padrão "reimplementamos a biblioteca para entender" (ótimo num lab) e impedir que ele vaze para `core/` como utilitário oficial sem os cuidados com chaves.

🛠️ Exemplo: `LifeCycleAwareClockComponent` em [`ClockComponent.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/clockview/presentation/component/ClockComponent.kt). No app: Home → Laboratório → Clock view → Life Cycle Aware Clock.

---

### 6. [Sênior] O fluxo emite a cada segundo, mas a tela só mostra `HH:mm`. Onde você filtra: `derivedStateOf` na tela ou um operador no fluxo?

**Resposta curta:** no fluxo, com `map { … }.distinctUntilChanged()` antes do `stateIn`, se a regra "só minutos" é da tela inteira. `derivedStateOf` resolve na UI quando um estado que muda muito alimenta um valor que muda pouco e você quer que só os leitores do valor derivado recomponham.

**Explicação aprofundada:** o lab não usa `derivedStateOf` (há um tópico próprio em `feature/derivedstate`). Hoje `ClockScreen` recebe um `UiClock` novo a cada segundo e recompõe a cada segundo, o que é correto porque mostra segundos. Se mostrasse minutos: com `val minutes by remember { derivedStateOf { clock.currentHour.take(5) } }`, o composable que lê `clock` ainda seria invalidado a cada segundo se a leitura acontecesse no corpo dele; o ganho só existe quando a leitura do estado frequente fica **dentro** do bloco do `derivedStateOf` e o resto lê apenas o derivado. Um `StateFlow` já descarta valores iguais ao atual (`equals`); por isso, mapear para o texto de minutos antes do `stateIn` elimina 59 de cada 60 emissões na origem.

**Follow-ups prováveis:**
- *`derivedStateOf` × `remember(key)`?* → `remember(key)` recalcula quando a chave muda e exige recomposição para perceber; `derivedStateOf` observa as leituras de estado e só notifica quando o **resultado** muda.
- *Quando `derivedStateOf` atrapalha?* → quando o resultado muda tanto quanto a entrada: só acrescenta custo.

**O que diferencia uma resposta staff:** decidir pela camada: o que é regra de apresentação compartilhada fica no `ViewModel` (testável sem UI); `derivedStateOf` fica para estado que nasce na UI, como posição de rolagem.

🛠️ Exemplo: `ClockScreen` em [`ClockComponent.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/clockview/presentation/component/ClockComponent.kt). No app: Home → Laboratório → Clock view → Simple Clock.

---

### 7. [Staff] Como você testaria o `ClockViewModel`? O que no desenho atual atrapalha?

**Resposta curta:** com `runTest`, o dispatcher principal trocado por um de teste e uma fonte de tempo injetada: coleto o `StateFlow` (para ativar o `WhileSubscribed`), avanço o tempo virtual e comparo as emissões. Hoje não dá, porque o `ViewModel` chama `LocalTime.now()` direto: o valor emitido depende do relógio da máquina.

**Explicação aprofundada:** três problemas no arquivo:
1. **Tempo não injetado**: `getCurrentFormattedTime()` lê o relógio real. Receber `now: () -> LocalTime` (ou um `java.time.Clock`) no construtor resolve; a `FACTORY` passa o real.
2. **Atraso acumulado**: `emit` seguido de `delay(1000)` dá um período de 1 s mais o tempo de processar. O relógio escorrega aos poucos e, em algum momento, a tela pula um segundo. Esperar até a próxima virada de segundo (`delay(1000 - agoraEmMillis % 1000)`) corrige.
3. **Dependência invertida**: `UiClock` está em `presentation/component/ClockComponent.kt` e o `ViewModel` importa do pacote de componentes. O modelo de estado deveria ficar junto do `ViewModel`.

No teste: `Dispatchers.setMain(StandardTestDispatcher(testScheduler))`, coletar em `backgroundScope`, `advanceTimeBy(1_000)` e verificar o valor; depois cancelar a coleta, avançar 5 s e verificar que o laço parou (por exemplo, contando chamadas da fonte de tempo falsa).

**Follow-ups prováveis:**
- *Por que coletar em `backgroundScope`?* → o laço é infinito; uma coleta no escopo do teste impediria o `runTest` de terminar.
- *E os dois ramos por versão do Android?* → com `minSdk` 24, `java.time` exige o ramo `Build.VERSION_CODES.O` ou desugaring da biblioteca padrão. Com desugaring, o ramo de `Calendar` some.

**O que diferencia uma resposta staff:** transformar em regra verificável: nenhum `ViewModel` chama `now()` nem cria dispatcher; o projeto já tem testes de arquitetura com Konsist onde essa regra cabe.

🛠️ Exemplo: `ClockViewModel` em [`ClockViewModel.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/clockview/presentation/viewmodel/ClockViewModel.kt). No app: Home → Laboratório → Clock view.

---

## Compose test cheatsheet

> Este lab ainda é só anotação: os arquivos `LoginForm.kt` e `SmartHomeScreen.kt` guardam o pedido de um plano para explorar finders, matchers, assertions, actions e as regras de teste. As perguntas cobrem o que esse plano precisa demonstrar.

### 8. [Sênior] O que um teste de UI do Compose enxerga? Qual a diferença entre a árvore mesclada e a não mesclada?

**Resposta curta:** o teste não enxerga composables nem pixels: enxerga a **árvore de semântica**, a mesma estrutura que os serviços de acessibilidade usam. Cada nó tem propriedades (texto, papel, estado, ações). Por padrão os finders usam a árvore mesclada, em que um nó que agrupa os filhos (um botão, por exemplo) aparece como um nó só com os textos dos filhos.

**Explicação aprofundada:** um `Button { Text("Entrar") }` é, na árvore mesclada, um nó clicável com o texto "Entrar". Na não mesclada, o `Text` é um nó filho separado. `onNodeWithText("Entrar")` acha o botão na mesclada; para afirmar algo sobre o `Text` em si (ou sobre um ícone dentro do botão), passe `useUnmergedTree = true`. `composeTestRule.onRoot().printToLog("TAG")` imprime a árvore e é o primeiro passo quando um finder não acha o que você vê na tela.

**Follow-ups prováveis:**
- *O que entra na árvore?* → só o que declara semântica: `Text`, `clickable`, `toggleable`, `Modifier.semantics { }`, `testTag`. Uma `Box` com `background` não aparece.
- *Por que meu `testTag` no filho de um botão sumiu?* → ele existe na árvore não mesclada.

**O que diferencia uma resposta staff:** usar o fato de teste e acessibilidade lerem a mesma árvore: um componente difícil de localizar no teste costuma ser difícil para o leitor de tela.

🛠️ Exemplo: ainda não há. Anotações em [`LoginForm.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/composetestcheatsheet/presentation/component/LoginForm.kt). No app: Home → Laboratório → Compose test cheatsheet.

---

### 9. [Sênior] Finders, matchers, assertions e actions: como essas quatro famílias se encaixam?

**Resposta curta:** um **finder** escolhe nós (`onNodeWithText`, `onNodeWithTag`, `onNode(matcher)`, `onAllNodes(matcher)`); um **matcher** é a condição que o finder usa (`hasText`, `hasTestTag`, `hasClickAction`, `isEnabled()`), combinável com `and`, `or` e `!`; uma **assertion** verifica (`assertIsDisplayed`, `assertIsEnabled`, `assertTextEquals`, `assertCountEquals`); uma **action** age (`performClick`, `performTextInput`, `performScrollToNode`, `performTouchInput { }`).

**Explicação aprofundada:** os atalhos `onNodeWith…` são açúcar para `onNode(matcher)`. Os matchers hierárquicos (`hasParent`, `hasAnyAncestor`, `hasAnyDescendant`) e os seletores (`onChildren()`, `filterToOne(…)`) resolvem o caso "o botão Remover **deste** item". `onNode` falha se achar zero ou mais de um nó; `onAllNodes` devolve uma coleção. Para propriedades próprias, cria-se uma `SemanticsPropertyKey` e um `SemanticsMatcher.expectValue(key, valor)`.

**Follow-ups prováveis:**
- *`assertExists` × `assertIsDisplayed`?* → o primeiro só exige o nó na árvore; o segundo exige que esteja visível na tela (não cortado nem fora da área rolável).
- *Como clicar num item de uma `LazyColumn` que ainda não foi composto?* → `performScrollToNode(matcher)` no contêiner rolável antes; itens fora da tela não existem na árvore.

**O que diferencia uma resposta staff:** padronizar um vocabulário pequeno (meia dúzia de finders e um arquivo de matchers próprios do design system) em vez de cada time inventar o seu.

🛠️ Exemplo: ainda não há. Anotações em [`LoginForm.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/composetestcheatsheet/presentation/component/LoginForm.kt). No app: Home → Laboratório → Compose test cheatsheet.

---

### 10. [Sênior] `createComposeRule()` × `createAndroidComposeRule<A>()`: quando usar cada uma?

**Resposta curta:** `createComposeRule()` sobe uma Activity vazia e você chama `setContent { }` com o composable em teste: serve para componentes e telas isoladas. `createAndroidComposeRule<A>()` lança a **sua** Activity e dá acesso a ela (`activity`, `activityRule`): serve quando o teste depende de algo da Activity, como recursos de string, `Intent`, navegação ou injeção de dependência.

**Explicação aprofundada:** as duas implementam `ComposeTestRule` (finders, `mainClock`, `waitForIdle`, `waitUntil`). Existe ainda `createEmptyComposeRule()`, para quando você mesmo lança a Activity (com `ActivityScenario`, por exemplo). Os testes deste projeto importam `androidx.compose.ui.test.junit4.v2.createComposeRule`, tanto os de JVM com Robolectric quanto os instrumentados. As Activities do lab `clockview` são um bom alvo para `createAndroidComposeRule`: `SimpleClockComponentActivity` monta o `Scaffold` e o tema.

**Follow-ups prováveis:**
- *Dá para chamar `setContent` com `createAndroidComposeRule`?* → só se a Activity ainda não definiu conteúdo; uma Activity que já chama `setContent` no `onCreate` não aceita outro.
- *Como ler uma string de recurso no teste?* → `composeTestRule.activity.getString(R.string.…)`, em vez de copiar o texto.

**O que diferencia uma resposta staff:** manter a pirâmide: muitos testes de componente com `createComposeRule` na JVM, poucos testes de Activity, e deixar claro o que cada camada garante.

🛠️ Exemplo: ainda não há. Anotações em [`SmartHomeScreen.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/composetestcheatsheet/presentation/component/SmartHomeScreen.kt). No app: Home → Laboratório → Compose test cheatsheet.

---

### 11. [Staff] O que `waitForIdle()` espera, e o que ele não vê? Como você testaria a tela do relógio?

**Resposta curta:** ele espera o Compose ficar ocioso: sem recomposição, layout ou desenho pendentes, sem animação em andamento no relógio do teste e sem recurso de espera (`IdlingResource`) ocupado. Ele não sabe de trabalho fora do Compose: uma corrotina em `delay` no `viewModelScope`, uma chamada de rede, uma thread própria.

**Explicação aprofundada:** três ferramentas, da mais barata à mais cara:
1. **Relógio do teste** (`mainClock`): com `autoAdvance = false`, o teste avança o tempo das animações com `advanceTimeBy(ms)` ou `advanceTimeByFrame()`. É a saída para animação infinita, que nunca deixaria a tela ociosa. O `CatalogSmokeTest` deste projeto faz isso.
2. **`waitUntil(timeoutMillis) { condição }`**: espera uma condição da árvore, para trabalho assíncrono que você não controla.
3. **`registerIdlingResource`**: ensina a regra a esperar por um recurso externo.

No relógio do lab, a hora vem de um `delay(1000)` numa corrotina do `ViewModel`, não de uma animação do Compose: o `mainClock` não a controla. O teste estável injeta o tempo e o dispatcher (pergunta 7) ou testa `ClockScreen` direto, passando um `UiClock` fixo: a tela sem estado dispensa sincronização.

**Follow-ups prováveis:**
- *Por que não `Thread.sleep`?* → o teste fica lento e ainda assim instável; o tempo certo varia com a máquina.
- *`waitUntil` resolve tudo?* → esconde o problema: se a condição depende de tempo real, o teste herda a variação. Prefira controlar a fonte do tempo.

**O que diferencia uma resposta staff:** medir e atacar a instabilidade como métrica (taxa de falha por teste no CI) e exigir que telas recebam estado por parâmetro, o que elimina a maior parte da necessidade de sincronizar.

🛠️ Exemplo: `ClockScreen` em [`ClockComponent.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/clockview/presentation/component/ClockComponent.kt) (alvo do teste). No app: Home → Laboratório → Clock view → Simple Clock.

---

### 12. [Staff] `testTag`, texto ou propriedades de semântica: que política de localização você definiria para um app com 40 times?

**Resposta curta:** localizar pelo que o usuário percebe (texto, descrição, papel, estado) sempre que isso identifica o elemento sem ambiguidade; usar `testTag` para contêineres e itens sem identidade visível (uma lista, o card de uma transação) e para telas com texto traduzido ou dinâmico. As tags ficam em constantes compartilhadas entre produção e teste.

**Explicação aprofundada:** cada opção quebra de um jeito. Texto quebra com tradução e com mudança de redação; `testTag` não quebra, mas não prova que o elemento é utilizável (um botão sem rótulo acessível passa no teste). Combinar os dois dá o melhor resultado: `onNode(hasTestTag(Tags.Pagar) and hasClickAction() and isEnabled())`. Para os componentes do design system, vale publicar matchers prontos (`isPrimaryButton()`), para que os times não dependam da estrutura interna.

**Follow-ups prováveis:**
- *`testTag` vai para produção?* → vai, como propriedade de semântica. Com `testTagsAsResourceId = true` ela aparece como id de recurso para ferramentas externas (UiAutomator, automação de QA).
- *Como verificar acessibilidade junto?* → nos testes instrumentados, as checagens de acessibilidade automáticas da regra de teste; na JVM, afirmações sobre a árvore mesclada.

**O que diferencia uma resposta staff:** tratar a política como contrato entre o design system e os times, com exemplos executáveis (é o que este lab pretende ser) e uma regra de lint ou de arquitetura para o que for mecânico.

🛠️ Exemplo: ainda não há. Anotações em [`SmartHomeScreen.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/composetestcheatsheet/presentation/component/SmartHomeScreen.kt). No app: Home → Laboratório → Compose test cheatsheet.

---

## Google snippets

### 13. [Sênior] Como `Modifier.blur` funciona e quanto custa?

**Resposta curta:** ele desenha o conteúdo do composable numa camada gráfica separada e aplica nela um efeito de renderização de desfoque, executado pela GPU. O que é desfocado é o **próprio conteúdo** (imagem, texto, filhos), não o que está atrás dele. O custo cresce com a área da camada e com o raio.

**Explicação aprofundada:** a forma clássica, `Modifier.blur(radius, edgeTreatment)`, usa `RenderEffect` da plataforma, que existe a partir do Android 12 (API 31); a documentação dessa função diz que ela é ignorada em versões anteriores. O comentário de `UniformBlur.kt` registra o ponto da camada separada. Consequências práticas: animar o raio refaz o efeito a cada quadro; desfocar uma lista inteira enquanto ela rola é caro; e para "vidro fosco" (desfocar o que está atrás) essa função não basta, porque ela não lê o conteúdo de trás.

**Follow-ups prováveis:**
- *Posso animar o raio?* → pode, mas meça em aparelho de entrada. Muitas vezes desfocar uma vez e animar `alpha` entre a versão nítida e a desfocada dá o mesmo resultado visual.
- *O desfoque muda o tamanho do layout?* → não: é um efeito de desenho. O que muda é se o resultado é recortado nos limites (pergunta 14).

**O que diferencia uma resposta staff:** perguntar pelo piso de aparelhos antes de aprovar o design: o projeto tem `minSdk` 24 e nenhum dos exemplos trata as versões sem suporte.

🛠️ Exemplo: `UniformBlurImageComponent` em [`UniformBlur.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/googlesnippets/presentation/component/UniformBlur.kt). No app: Home → Laboratório → Google snippets → Uniform Blur Image.

---

### 14. [Sênior] Para que serve `BlurredEdgeTreatment`? Qual a diferença entre o padrão, uma forma e `Unbounded`?

**Resposta curta:** um desfoque espalha cada pixel para os vizinhos, então a borda do conteúdo "vaza" para fora e precisa de pixels que não existem. `BlurredEdgeTreatment` decide as duas coisas: se o resultado é recortado (e em que forma) e o que é amostrado além da borda.

**Explicação aprofundada:** segundo o comentário de `ProgressiveBlurControlEdgeClipping.kt`, que resume a documentação:
- `BlurredEdgeTreatment.Rectangle` (padrão): recorta no retângulo do conteúdo e repete os pixels da borda (`TileMode.Clamp`). A borda fica definida.
- `BlurredEdgeTreatment(shape)`: igual, mas recorta na forma dada (`RoundedCornerShape(16.dp)` no lab).
- `BlurredEdgeTreatment.Unbounded`: não recorta e amostra transparente fora dos limites (`TileMode.Decal`). A borda fica esfumada e o desfoque passa do limite do composable.

Os três exemplos usam a mesma imagem e o mesmo `BlurRadiusSpec.verticalGradient(0.dp, 6.dp)`; só muda o tratamento da borda.

**Follow-ups prováveis:**
- *Com `Unbounded`, o que vaza pode ser cortado por um pai?* → pode: um ancestral com `clip` ou `clipToBounds` corta o excesso.
- *Por que não aplicar `clip(shape)` antes do `blur`?* → recortar antes desfoca a borda já recortada (a borda da forma fica borrada); o tratamento de borda recorta **depois** do desfoque.

**O que diferencia uma resposta staff:** notar a duplicação no lab (`RoundedCornerShapeImagemComponent` é idêntico a `VerticalProgressiveBlurImageComponent`) e propor um único exemplo com seletor de tratamento, que mostra a diferença lado a lado.

🛠️ Exemplo: `RectangleImagemComponent`, `RoundedCornerShapeImagemComponent` e `UnboundedImagemComponent` em [`ProgressiveBlurControlEdgeClipping.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/googlesnippets/presentation/component/ProgressiveBlurControlEdgeClipping.kt). No app: Home → Laboratório → Google snippets → Rectangle Imagem / Rounded Corner Shape Imagem / Unbounded Imagem.

---

### 15. [Sênior] Como você faria um desfoque de movimento (motion blur) no Compose?

**Resposta curta:** com raios diferentes por eixo: `Modifier.blur(radiusX = 20.dp, radiusY = 5.dp, edgeTreatment = …)`. Desfocar mais num eixo que no outro dá a impressão de deslocamento naquele eixo.

**Explicação aprofundada:** é o que `DirectionalMotionBlurImageComponent` faz, com `BlurredEdgeTreatment.Unbounded` para a borda não ficar dura. Limite da técnica: os eixos são sempre X e Y do composable. Um desfoque na diagonal exige girar a camada (`graphicsLayer { rotationZ = … }`) ou um shader próprio. Para movimento de verdade, o raio deveria acompanhar a velocidade (da rolagem, por exemplo) e voltar a zero em repouso.

**Follow-ups prováveis:**
- *Onde ler a velocidade?* → num estado atualizado pela rolagem e lido o mais tarde possível, para não recompor a tela a cada quadro.
- *O exemplo usa `ContentScale.Crop` sem tamanho definido. Tem efeito?* → pouco: sem `size` ou `fillMaxSize` na `Image`, ela é medida pelo tamanho intrínseco do desenho (limitado pelo pai); `Crop` só faz diferença quando a área e a imagem têm proporções diferentes.

**O que diferencia uma resposta staff:** questionar o valor do efeito: desfoque de movimento contínuo custa GPU em toda rolagem; em geral só vale em transições curtas.

🛠️ Exemplo: `DirectionalMotionBlurImageComponent` em [`DirectionalMotionBlur.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/googlesnippets/presentation/component/DirectionalMotionBlur.kt). No app: Home → Laboratório → Google snippets → Directional Motion Blur Image.

---

### 16. [Staff] O design pede desfoque progressivo (nítido em cima, borrado embaixo) num app com `minSdk` 24. O que você decide antes de aceitar?

**Resposta curta:** três coisas: em quais versões do Android o efeito existe, o que aparece nas outras, e quem garante que o plano B continua legível. Só depois escolho a API.

**Explicação aprofundada:** o que o código do lab mostra: `Modifier.blur(blurRadiusSpec = BlurRadiusSpec.verticalGradient(startRadius = 0.dp, endRadius = 6.dp), edgeTreatment = …)`, com `BlurRadiusSpec` em `androidx.compose.ui.graphics.blur`. O comentário do arquivo lista outras fábricas (`horizontalGradient`, `linearGradient`, `radialGradient`, `uniform`, `shader`). O que se sabe com segurança sobre a plataforma: `RenderEffect` exige Android 12 (API 31) e `RuntimeShader` exige Android 13 (API 33); e, neste projeto, o caminho do desfoque progressivo passa por `RuntimeShader` (✅ é a classe que falta no teste da pergunta 17). O que o lab **não** verificou: o que essas APIs novas fazem em aparelhos abaixo dessas versões. Antes de prometer o efeito, rodar os exemplos em API 24, 30 e 32.

O plano B clássico não depende de desfoque: um degradê do fundo para transparente sobre a imagem (um `Brush.verticalGradient` desenhado por cima) dá a separação visual para o texto.

**Follow-ups prováveis:**
- *Onde fica o `if (Build.VERSION.SDK_INT >= …)`?* → dentro de um componente do design system (`ProgressiveBlurScrim`), não espalhado pelas telas.
- *E o texto por cima da parte borrada?* → o contraste tem de ser garantido nos dois caminhos; o desfoque sozinho não garante.

**O que diferencia uma resposta staff:** levar ao design a distribuição de versões da base de usuários e fechar o acordo "efeito completo a partir de X, degradê abaixo", com teste de captura de tela para os dois.

🛠️ Exemplo: `VerticalProgressiveBlurImageComponent` e `HorizontalProgressiveBlurImageComponent` em [`ProgressiveBlurImageComponent.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/googlesnippets/presentation/component/ProgressiveBlurImageComponent.kt). No app: Home → Laboratório → Google snippets → Vertical Progressive Blur Image.

---

### 17. [Staff] Os exemplos de blur progressivo passam no teste de fumaça do Robolectric, mas com `@GraphicsMode(NATIVE)` falham com `NoClassDefFoundError`. O que isso ensina sobre a estratégia de testes?

**Resposta curta:** que "compõe sem lançar exceção" e "desenha certo" são garantias diferentes. No modo gráfico legado do Robolectric o desenho não é executado de verdade; por isso o teste de fumaça passa. Ao ligar o desenho real na JVM, o caminho do efeito é exercitado e falta uma classe.

**Explicação aprofundada:** ✅ fato verificado neste projeto: os exemplos de blur progressivo do `googlesnippets` compõem no Robolectric em modo gráfico legado e falham com `@GraphicsMode(NATIVE)`, com `NoClassDefFoundError` em `LinearBlurPasses`, no caminho de `RuntimeShader`. A causa exata não foi investigada; o que o erro mostra é que esse caminho precisa de algo que o ambiente da JVM não ofereceu. O `CatalogSmokeTest` já tem um caso parecido: exclui o exemplo de gradiente de malha, que depende de `android.graphics.MeshSpecification`.

Consequência para a pirâmide: lógica e semântica na JVM; efeitos de GPU (desfoque, shaders, malhas) só em emulador ou aparelho, com teste de captura de tela. E a lista de exclusões da JVM precisa ser explícita e ter um teste instrumentado correspondente, senão o exemplo fica sem nenhuma cobertura.

**Follow-ups prováveis:**
- *Então desligo o teste de fumaça para esses exemplos?* → não: ele ainda pega erros de composição (recurso que não existe, estado mal inicializado). Só não diga que ele valida o efeito.
- *Como saber que o desfoque foi aplicado?* → comparando capturas de tela com referência, ou medindo nitidez em regiões da imagem (topo × base).

**O que diferencia uma resposta staff:** escrever, para cada tipo de teste, o que ele garante e o que não garante, e fazer o CI mostrar as exclusões em vez de escondê-las.

🛠️ Exemplo: `VerticalProgressiveBlurImageComponent` em [`ProgressiveBlurImageComponent.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/googlesnippets/presentation/component/ProgressiveBlurImageComponent.kt). No app: Home → Laboratório → Google snippets → Vertical Progressive Blur Image.

---

### 18. [Sênior] Como animar a transformação de uma forma em outra com a biblioteca `graphics-shapes`?

**Resposta curta:** criam-se dois `RoundedPolygon` (número de vértices, raio, arredondamento dos cantos), um `Morph(início, fim)` e, a cada quadro, pede-se ao `Morph` o caminho para um progresso entre 0 e 1. Esse caminho é desenhado ou usado como forma de recorte.

**Explicação aprofundada:** o lab só tem a anotação [`PolygonShapesAndMorphing.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/googlesnippets/presentation/component/PolygonShapesAndMorphing.kt), com o link do anúncio de novembro de 2026 (este documento não conferiu o que o anúncio traz de novo). O projeto já depende de `androidx.graphics:graphics-shapes:1.1.0` e usa `RoundedPolygon(…).toPath().asComposePath()` em `feature/shapes`. Para o morphing valem três cuidados:
- criar os polígonos e o `Morph` uma vez (`remember`): montar um `Morph` faz o casamento entre os pontos das duas formas, e isso não deve rodar a cada quadro;
- animar só o progresso e lê-lo na fase de desenho (`drawWithCache` + `onDrawBehind`, ou uma `Shape` própria), para não recompor;
- os polígonos costumam ser criados com raio 1 e escalados para o tamanho do composable com uma matriz.

**Follow-ups prováveis:**
- *Formas com números de vértices diferentes funcionam?* → sim, é o papel do `Morph`; o resultado visual depende de como os pontos são casados.
- *Como usar como recorte de uma imagem?* → uma `Shape` cujo `createOutline` devolve `Outline.Generic(caminho)`, aplicada com `clip` ou `graphicsLayer`.

**O que diferencia uma resposta staff:** limitar o conjunto de formas no design system e reutilizar os objetos, em vez de cada tela criar polígonos e `Morph` próprios.

🛠️ Exemplo: ainda não há neste lab. Anotação em [`PolygonShapesAndMorphing.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/googlesnippets/presentation/component/PolygonShapesAndMorphing.kt). No app: Home → Laboratório → Google snippets (anotações).

---

### 19. [Staff] O catálogo tem telas vazias (`SongListTopBottomBlurComponent`, `UsingBlurScopeComponent`, a Activity "Hello Android!") e o CI está verde. Como evitar isso num showcase que cresce?

**Resposta curta:** separando, no modelo do catálogo, "exemplo" de "anotação", e testando a diferença. O projeto já tem `notes` no `Topic` para arquivos só com comentário; os três casos estão registrados como exemplo ou Activity, e por isso aparecem como se funcionassem.

**Explicação aprofundada:** `SongListTopBottomBlurComponent` tem o corpo vazio; `UsingBlurScopeComponent` chama `Modifier.blur { }` com o bloco só de comentário, então mostra a imagem sem efeito; `GoogleSnippetsStudiesActivity` exibe o `Greeting("Android")` do modelo do Android Studio. O `CatalogSmokeTest` verifica que cada exemplo **compõe sem exceção**; um composable vazio passa. Três reforços baratos:
1. mover o que não está pronto para `notes` (é o que o catálogo já prevê);
2. um teste que exige de cada exemplo ao menos um nó de semântica além da raiz;
3. um estado explícito no modelo ("rascunho"), que a Home mostra com um selo e que o teste aceita vazio.

**Follow-ups prováveis:**
- *O teste de "ao menos um nó" não é frágil?* → pega o caso grosseiro (tela em branco). Um desenho puro em `Canvas` sem semântica precisaria de uma exceção declarada.
- *E os nomes `Greeting`/`GreetingPreview` públicos em dois arquivos?* → estão em pacotes diferentes e compilam, mas são sobras do modelo; funções públicas genéricas em arquivos de Activity poluem o autocompletar.

**O que diferencia uma resposta staff:** aceitar que um laboratório tem coisa inacabada e fazer o sistema dizer isso com honestidade, em vez de proibir o rascunho ou fingir que está pronto.

🛠️ Exemplo: `SongListTopBottomBlurComponent` em [`SongListTopBottomBlurExample.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/googlesnippets/presentation/component/SongListTopBottomBlurExample.kt) e `UsingBlurScopeComponent` em [`UsingBlurScopeComponent.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/googlesnippets/presentation/component/UsingBlurScopeComponent.kt). No app: Home → Laboratório → Google snippets → Song List Top Bottom Blur / Using Blur Scope.

---

## Liquid backdrops

> Este lab ainda é só anotação: [`LiquidBackdrops.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/liquidbackdrops/presentation/component/LiquidBackdrops.kt) guarda o título e o link de um artigo sobre gradientes de malha animados. As respostas abaixo falam do problema em geral, não do que o artigo propõe.

### 20. [Sênior] O que é um gradiente de malha e como você o animaria no Compose?

**Resposta curta:** é um gradiente definido por uma grade de pontos, cada um com posição e cor; as cores são interpoladas entre os pontos vizinhos, o que dá manchas orgânicas que um gradiente linear ou radial não produz. Para animar, movem-se os pontos (ou as cores) ao longo do tempo e redesenha-se.

**Explicação aprofundada:** o projeto tem um exemplo estático em `feature/meshgradient`: `MeshGradientPainter(rows, columns) { setVertex(linha, coluna, Offset(x, y), cor) }`, com coordenadas normalizadas de 0 a 1, aplicado com `Modifier.paint`. Há outros dois caminhos conhecidos: desenhar triângulos com cor por vértice no `Canvas` nativo (`drawVertices`) e escrever um shader AGSL (`RuntimeShader`, Android 13 ou superior). Qualquer que seja o caminho, a regra de desempenho é a mesma: o valor animado deve ser lido na fase de desenho. Se o tempo da animação for lido no corpo do composable, a tela recompõe a cada quadro.

**Follow-ups prováveis:**
- *De onde vem o "tempo"?* → de uma animação infinita (`rememberInfiniteTransition`) ou de um laço com `withFrameNanos`. Os dois param quando o composable sai da composição.
- *O `MeshGradientPainter` roda em qualquer versão?* → o que este projeto registra é que o exemplo depende de `android.graphics.MeshSpecification` (API 34) e por isso foi excluído do teste de fumaça na JVM. O comportamento abaixo disso não foi verificado aqui.

**O que diferencia uma resposta staff:** comparar os caminhos pelo que importa em produção (versões atendidas, custo por quadro, facilidade de testar), não pela beleza do resultado.

🛠️ Exemplo: ainda não há neste lab. Anotação em [`LiquidBackdrops.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/liquidbackdrops/presentation/component/LiquidBackdrops.kt). No app: Home → Laboratório → Liquid backdrops.

---

### 21. [Staff] O time de produto quer um fundo "líquido" animando o tempo todo na tela inicial. O que precisa existir antes de lançar?

**Resposta curta:** um orçamento de custo, um plano para quem não pode ou não quer a animação, e um interruptor remoto. Um fundo que anima sempre mantém a GPU desenhando todos os quadros enquanto a tela está aberta: o custo é bateria e aquecimento, não só fluidez.

**Explicação aprofundada:**
- **Quando parar**: a animação precisa seguir o ciclo de vida (parar abaixo de `STARTED`, como na pergunta 2) e, de preferência, parar ou desacelerar quando há conteúdo rolando por cima.
- **Reduzir movimento**: respeitar a configuração do sistema que desliga animações (escala de duração de animações em zero) e oferecer a versão estática.
- **Plano B por versão**: o projeto tem `minSdk` 24; as APIs de malha e de shader têm pisos mais altos (perguntas 16 e 20). O plano B é um gradiente estático com as mesmas cores.
- **Contraste**: texto sobre fundo que muda de cor precisa de uma camada de proteção (um véu semitransparente) para manter o contraste em todos os quadros.
- **Medição**: tempo de quadro com Macrobenchmark (`FrameTimingMetric`) em aparelho de entrada, antes e depois; em produção, acompanhar quadros lentos da tela inicial.
- **Lançamento**: atrás de uma flag remota, com grupo de controle, para comparar bateria e engajamento.

**Follow-ups prováveis:**
- *Dá para baixar a taxa de quadros só do fundo?* → dá para atualizar o valor animado com menos frequência (a cada dois ou três quadros) quando o movimento é lento; o olho não percebe.
- *E em modo de economia de bateria?* → versão estática.

**O que diferencia uma resposta staff:** transformar "ficou bonito" numa decisão com dono, número e reversão: quem responde pelo custo, qual o limite aceitável e como desligar sem publicar uma versão nova.

🛠️ Exemplo: ainda não há neste lab. Anotação em [`LiquidBackdrops.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/liquidbackdrops/presentation/component/LiquidBackdrops.kt). No app: Home → Laboratório → Liquid backdrops.

---

## Neon indication

### 22. [Sênior] Quais são as três peças de um modifier feito com `Modifier.Node`, e por que o `equals` do elemento importa?

**Resposta curta:** a função de extensão (`Modifier.circle(color)`), o **elemento** (`CircleElement : ModifierNodeElement<CircleNode>`, imutável, recriado a cada recomposição) e o **nó** (`CircleNode : Modifier.Node(), DrawModifierNode`, criado uma vez e mantido). A cada recomposição o Compose compara o elemento novo com o anterior por `equals`: se são iguais, não faz nada; se são diferentes, chama `update()` no nó existente.

**Explicação aprofundada:** por isso `CircleElement` é um `data class` e `CircleNode.color` é `var`: `update()` só copia o valor novo para o nó. Não é preciso pedir o redesenho à mão: por padrão, depois de um `update()` o nó é invalidado automaticamente (`shouldAutoInvalidate` é `true`). Quem desliga essa opção, para invalidar só o necessário, passa a chamar `invalidateDraw()` (ou o equivalente da fase) por conta própria. No lab a cor é fixa (`Color.Blue`), então só `create()` roda; trocar a cor por um estado mostra o caminho de `update()`.

**Follow-ups prováveis:**
- *E se o elemento não implementar `equals` direito?* → com igualdade por identidade, todo elemento novo é "diferente": `update()` roda em toda recomposição. Com um `equals` que ignora um campo, a mudança daquele campo nunca chega ao nó.
- *Para que serve `inspectableProperties()`?* → para o Layout Inspector. No lab está `name = "color"`; o nome deveria ser o do modifier (`"circle"`).

**O que diferencia uma resposta staff:** saber quando a API vale o esforço: para um desenho simples, `drawBehind { }` basta. O nó próprio se paga quando há estado, corrotina, mais de uma fase ou uso em listas longas.

🛠️ Exemplo: `DrawModifierNodeSample` em [`NeonBorderIndication.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/neonindication/presentation/component/NeonBorderIndication.kt). No app: Home → Laboratório → Neon indication → Draw Modifier Node.

---

### 23. [Sênior] O comentário do lab diz que `Modifier.Node` substitui "as antigas APIs como `drawBehind {}` / `composed {}`" e que, sem `drawContent()`, o conteúdo "ficaria por baixo/oculto". As duas afirmações estão certas?

**Resposta curta:** não. `drawBehind` não é uma API antiga: continua sendo a forma recomendada para desenho simples. O que `Modifier.Node` substitui é `Modifier.composed { }`. E, sem `drawContent()`, o conteúdo não fica "por baixo": ele não é desenhado.

**Explicação aprofundada:**
- `composed { }` cria um trecho de composição para cada uso do modifier, não é comparável por `equals` e custa mais em listas. Esse é o problema que a API de nós resolve. `drawBehind`, `drawWithContent` e `drawWithCache` são modifiers de desenho comuns e continuam válidos; a escolha entre eles e um nó próprio é de necessidade, não de idade.
- Num `DrawModifierNode`, `ContentDrawScope.draw()` assume o desenho daquele ponto da cadeia para baixo. `drawContent()` é a chamada que desenha o resto (os modifiers seguintes e os filhos). Se o nó não a chama, os filhos da `Box` continuam compostos, medidos e posicionados, e recebem toque, mas não aparecem. A ordem define a camada: `drawContent()` antes do `drawCircle` põe o círculo por cima; depois, por baixo.

No exemplo a `Box` está vazia, então a omissão não tem efeito visível. É uma armadilha latente para quem copiar o nó.

**Follow-ups prováveis:**
- *`drawBehind { }` equivale a quê?* → a desenhar e depois chamar `drawContent()`.
- *Quando omitir `drawContent()` de propósito?* → para esconder o conteúdo sob condição (um esqueleto de carregamento que substitui o desenho, por exemplo).

**O que diferencia uma resposta staff:** corrigir o comentário na origem. Texto didático dentro do código é lido como verdade por quem chega; uma generalização errada ("`drawBehind` é antigo") vira pedido de mudança em revisão de código de outros times.

🛠️ Exemplo: `CircleNode` em [`NeonBorderIndication.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/neonindication/presentation/component/NeonBorderIndication.kt). No app: Home → Laboratório → Neon indication → Draw Modifier Node.

---

### 24. [Staff] O lab se chama "neon indication" e o arquivo `NeonBorderIndication.kt`, mas o código desenha um círculo azul sem `Indication`. Como você levaria o `CircleNode` até uma indicação de borda neon para o design system?

**Resposta curta:** em três passos: trocar o elemento por um `IndicationNodeFactory` que recebe o `InteractionSource`; fazer o nó coletar as interações e animar um valor de intensidade; desenhar a borda com brilho em `draw()`, depois de `drawContent()`. O lab `sonarindication` já tem os dois primeiros passos prontos para copiar.

**Explicação aprofundada:**
- **Fábrica**: `data class NeonBorderIndication(val color: Color, val shape: Shape) : IndicationNodeFactory`, com `create(interactionSource)` devolvendo o nó. O `data class` dá o `equals` que a interface exige.
- **Estado**: no `onAttach`, `coroutineScope.launch { interactionSource.interactions.collectLatest { … } }`, animando um `Animatable` de 0 a 1 em `PressInteraction.Press` e de volta a 0 em `Release`/`Cancel`. Vale tratar foco e hover: uma indicação de design system serve teclado e mouse também.
- **Desenho**: `drawContent()` e, por cima, o contorno da forma em traços de larguras e opacidades diferentes para simular o brilho. A forma do contorno deve ser a do componente; calcular o `Outline` exige tamanho e direção do layout, e ele deve ser guardado e refeito só quando o tamanho muda.
- **Distribuição**: fornecer por `LocalIndication` no tema, para todos os `clickable` herdarem, em vez de passar componente a componente.

**Follow-ups prováveis:**
- *Brilho com desfoque de verdade?* → um desfoque real no traço depende de APIs com piso de versão (pergunta 13). Traços sobrepostos funcionam em qualquer versão.
- *Como testar?* → emitir `PressInteraction.Press` num `MutableInteractionSource` com o relógio do teste parado, avançar o tempo e comparar capturas; e um teste de que o conteúdo continua visível.

**O que diferencia uma resposta staff:** tratar a indicação como parte da acessibilidade: o estado de foco precisa ser visível e com contraste suficiente, e a animação precisa respeitar quem reduziu movimento no sistema.

🛠️ Exemplo: `CircleNode` em [`NeonBorderIndication.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/neonindication/presentation/component/NeonBorderIndication.kt) (ponto de partida) e `SonarIndication` em [`SonarIndication.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/sonarindication/presentation/component/SonarIndication.kt) (estrutura a copiar). No app: Home → Laboratório → Neon indication → Draw Modifier Node.

---

## Sonar indication

### 25. [Sênior] O que é uma `Indication` e por que implementar `IndicationNodeFactory`?

**Resposta curta:** `Indication` é o retorno visual de um componente às interações (pressionar, focar, passar o ponteiro); o ripple do Material é uma. Ela recebe um `InteractionSource`, o fluxo de eventos de interação do componente, e desenha em resposta. `IndicationNodeFactory` é a forma atual de criar uma: `create(interactionSource)` devolve um nó (`DelegatableNode`) que o `clickable` anexa à própria cadeia.

**Explicação aprofundada:** a forma anterior (`rememberUpdatedInstance`, que devolvia uma `IndicationInstance`) dependia de composição e foi descontinuada em favor da fábrica de nós. A interface exige `equals` e `hashCode`: é assim que o Compose decide se a indicação mudou e se precisa trocar o nó. `SonarIndication` é um `data class` com `color` e `maxRadiusPx`, então duas instâncias com os mesmos valores são iguais. O uso é `Modifier.clickable(interactionSource = …, indication = sonarIndication) { }`; para aplicar no app inteiro, fornece-se por `LocalIndication`.

**Follow-ups prováveis:**
- *Preciso criar o `MutableInteractionSource`?* → só se outro código também precisar observar as interações. Passando `null` com uma `IndicationNodeFactory`, o `clickable` cria o seu quando precisa.
- *E se a fábrica tiver uma lambda como propriedade?* → é o caso de `MultiColorSonarIndication` (`pressureProvider: () -> Float`): o `equals` gerado compara a lambda por instância. Funciona porque o exemplo guarda a fábrica em `remember`; sem isso, cada recomposição criaria uma indicação "diferente" e o nó seria trocado.

**O que diferencia uma resposta staff:** conhecer a história da migração (do ripple antigo para `ripple()` e `IndicationNodeFactory`) e planejá-la num design system: a indicação é um ponto único que afeta todos os componentes clicáveis.

🛠️ Exemplo: `SonarIndication` e `SonarButtonScreen` em [`SonarIndication.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/sonarindication/presentation/component/SonarIndication.kt). No app: Home → Laboratório → Sonar indication → Sonar Button.

---

### 26. [Sênior] A onda do sonar anima a cada quadro. Quantas recomposições isso causa, e por quê?

**Resposta curta:** nenhuma. O `Animatable` é um campo do nó, a corrotina que o anima roda no `coroutineScope` do nó e o valor é lido dentro de `ContentDrawScope.draw()`. Uma leitura de estado feita no desenho invalida só o desenho.

**Explicação aprofundada:** o caminho completo em `SonarNode`: `onAttach` lança uma corrotina no `coroutineScope` do nó (cancelada quando o nó é removido); ela coleta `interactionSource.interactions`; em `PressInteraction.Press` guarda `pressPosition` em `tapOffset`, faz `snapTo(0f)` e `animateTo(1f, tween(600, easing = LinearEasing))`. `draw()` lê `animationProgress.value`: o Compose registra essa leitura e, quando o valor muda, redesenha o nó. `tapOffset` é um `var` comum, não um estado; funciona porque ele só muda junto com o progresso, que é o que dispara o redesenho. Se algum dia `tapOffset` mudasse sozinho, seria preciso chamar `invalidateDraw()`.

O desenho em si: `drawContent()` primeiro, e a onda só quando o progresso está entre 0 e 1 (exclusive), com `alpha = 1f - progression`.

**Follow-ups prováveis:**
- *Posso usar `animateFloatAsState` no lugar?* → não dentro do nó: é uma função composable. No nó usa-se `Animatable` e corrotina.
- *Há algo estranho no desenho?* → a segunda onda aparece quando o progresso passa de 0,3, mas é normalizada a partir de 0,2: ela nasce já com 12,5% do raio, com um pequeno salto. E `currentRadius`/`alpha` são redeclarados dentro do `if`, encobrindo as variáveis de fora.

**O que diferencia uma resposta staff:** usar isso como critério de revisão: animação de alta frequência dentro de componente base não deve passar pela composição; o lugar dela é um nó ou uma leitura adiada (`graphicsLayer { }`, `drawBehind { }`).

🛠️ Exemplo: `SonarNode` em [`SonarIndication.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/sonarindication/presentation/component/SonarIndication.kt). No app: Home → Laboratório → Sonar indication → Sonar Button.

---

### 27. [Staff] Os dois sonares tratam `Press` e `Release` com o mesmo código, mas um usa `collectLatest` e o outro `collect`. O que muda na tela?

**Resposta curta:** com `collectLatest` (`SonarNode`), uma interação nova cancela o tratamento da anterior: ao soltar, a animação de 600 ms é interrompida e a onda termina em 300 ms. Com `collect` (`MultiColorScreenSonarNode`), o coletor fica suspenso dentro do `animateTo` de 800 ms; o `Release` só é tratado depois. O ramo "soltou antes do fim" nunca roda.

**Explicação aprofundada:** `animateTo` é uma função suspensa que só retorna quando a animação termina. Dentro de um `collect`, isso bloqueia o processamento da próxima interação. Em `MultiColorSonarIndication.kt`, quando o `Release` finalmente é tratado, `expansionProgress.value` já é 1: o `if (expansionProgress.value < 1f)` é falso e sobra só o `snapTo(0f)`. Dois efeitos visíveis: a onda sempre dura 800 ms, e toques rápidos em sequência entram em fila (a segunda onda só começa depois que a primeira acaba). O comentário do código descreve o comportamento pretendido, que é o do `collectLatest`.

`collectLatest` tem a sua própria armadilha: cancela o bloco a **qualquer** interação nova, inclusive foco, hover ou arrasto. `ParticleSonarNode` mostra o risco: só trata `Press`, mas, com `collectLatest`, o `Release` cancela a animação das partículas no meio. O arranjo mais seguro é filtrar antes (`filterIsInstance<PressInteraction>()`) e tratar os três casos.

**Follow-ups prováveis:**
- *E lançar uma corrotina por interação (`launch { animateTo }`)?* → também funciona, porque um `animateTo` novo no mesmo `Animatable` cancela o anterior. É o padrão quando há mais de um valor animado independente.
- *Como eu teria pego isso em teste?* → emitindo `Press` e `Release` com 100 ms de intervalo num `MutableInteractionSource`, com o relógio do teste parado, e verificando que depois de 400 ms a onda sumiu.

**O que diferencia uma resposta staff:** reconhecer a classe do problema (função suspensa longa dentro de um coletor) e procurá-la no resto do código: ela aparece igual em coletores de eventos de navegação e de mensagens na tela.

🛠️ Exemplo: `SonarNode` em [`SonarIndication.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/sonarindication/presentation/component/SonarIndication.kt) e `MultiColorScreenSonarNode` em [`MultiColorSonarIndication.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/sonarindication/presentation/component/MultiColorSonarIndication.kt). No app: Home → Laboratório → Sonar indication → Sonar Button e Multi Color Sonar (toque rápido, várias vezes).

---

### 28. [Staff] Code review: o que está errado?

O trecho junta, num componente só, problemas que aparecem nos labs `sonarindication` e `neonindication`.

```kotlin
class GlowIndication(val color: Color) : IndicationNodeFactory {
    override fun create(interactionSource: InteractionSource): DelegatableNode =
        GlowNode(interactionSource, color)

    override fun equals(other: Any?) = other === this
    override fun hashCode() = System.identityHashCode(this)
}

private class GlowNode(
    private val interactionSource: InteractionSource,
    private val color: Color,
) : Modifier.Node(), DrawModifierNode {
    private val progress = Animatable(0f)
    private var origin = Offset.Zero

    override fun onAttach() {
        coroutineScope.launch {
            interactionSource.interactions.collect { interaction ->
                when (interaction) {
                    is PressInteraction.Press -> {
                        origin = interaction.pressPosition
                        progress.snapTo(0f)
                        progress.animateTo(1f, tween(800, easing = LinearEasing))
                    }
                    is PressInteraction.Release, is PressInteraction.Cancel -> {
                        if (progress.value < 1f) progress.animateTo(1f, tween(300))
                        progress.snapTo(0f)
                    }
                }
            }
        }
    }

    override fun ContentDrawScope.draw() {
        val p = progress.value
        if (p > 0f && p < 1f) {
            drawCircle(
                color = color.copy(alpha = 1f - p),
                radius = 500f * p,
                center = origin,
                style = Stroke(width = 6f),
            )
        }
    }
}

@Composable
fun GlowButton(label: String, onClick: () -> Unit) {
    Box(
        Modifier
            .size(120.dp)
            .clip(CircleShape)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = GlowIndication(Color.Cyan),
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) { Text(label) }
}
```

**Problemas:**
1. **`equals` por identidade e fábrica criada no corpo do composable**: cada recomposição de `GlowButton` cria uma `GlowIndication` "diferente"; o `clickable` troca o nó e a animação em curso se perde. `SonarIndication` evita isso sendo `data class` e ficando em `remember` (pergunta 25).
2. **`collect` com `animateTo` suspenso dentro**: o `Release` só é tratado depois dos 800 ms; o ramo de 300 ms nunca roda e toques rápidos entram em fila. É o defeito de `MultiColorSonarIndication.kt` (pergunta 27).
3. **`draw()` não chama `drawContent()`**: o `Text` do botão não é desenhado. É a armadilha de `CircleNode` (pergunta 23).
4. **Medidas em pixels fixos** (`500f`, `6f`): a onda tem tamanho físico diferente em cada densidade de tela. `SonarIndication` (`maxRadiusPx`, `Stroke(width = 4f)`) tem o mesmo problema.
5. **`clip(CircleShape)` antes do `clickable` com um raio de 500 px**: a onda é cortada no círculo de 120 dp, e a maior parte da animação acontece fora da área visível. Ou o raio se limita ao tamanho do componente, ou o recorte sai (como em `MultiColorSonarScreen`).
6. **Sem `modifier` nem papel de botão**: quem usa o componente não consegue posicioná-lo, e o leitor de tela não o anuncia como botão.

**Versão corrigida:**

```kotlin
data class GlowIndication(
    val color: Color,
    val strokeWidth: Dp = 2.dp,
) : IndicationNodeFactory {
    override fun create(interactionSource: InteractionSource): DelegatableNode =
        GlowNode(interactionSource, color, strokeWidth)
}

private class GlowNode(
    private val interactionSource: InteractionSource,
    private val color: Color,
    private val strokeWidth: Dp,
) : Modifier.Node(), DrawModifierNode {
    private val progress = Animatable(0f)
    private var origin = Offset.Zero

    override fun onAttach() {
        coroutineScope.launch {
            interactionSource.interactions
                .filterIsInstance<PressInteraction>()
                .collectLatest { interaction ->
                    when (interaction) {
                        is PressInteraction.Press -> {
                            origin = interaction.pressPosition
                            progress.snapTo(0f)
                            progress.animateTo(1f, tween(800, easing = LinearEasing))
                        }
                        is PressInteraction.Release, is PressInteraction.Cancel -> {
                            if (progress.value < 1f) progress.animateTo(1f, tween(300))
                            progress.snapTo(0f)
                        }
                    }
                }
        }
    }

    override fun ContentDrawScope.draw() {
        drawContent()
        val p = progress.value
        if (p > 0f && p < 1f) {
            // Maior distância do toque até um canto: a onda termina na borda do componente.
            val maxRadius = hypot(
                max(origin.x, size.width - origin.x),
                max(origin.y, size.height - origin.y),
            )
            drawCircle(
                color = color.copy(alpha = 1f - p),
                radius = maxRadius * p,
                center = origin,
                style = Stroke(width = strokeWidth.toPx()),
            )
        }
    }
}

@Composable
fun GlowButton(label: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val indication = remember { GlowIndication(Color.Cyan) }
    Box(
        modifier
            .size(120.dp)
            .clip(CircleShape)
            .clickable(
                interactionSource = null,
                indication = indication,
                role = Role.Button,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) { Text(label) }
}
```

O cálculo de `maxRadius` é o mesmo de `MultiColorScreenSonarNode` sem o fator 1,2: ele mede o componente, não a tela (o comentário daquele arquivo promete "tela inteira", o que o código não faz).

🛠️ Exemplo: `SonarNode` em [`SonarIndication.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/sonarindication/presentation/component/SonarIndication.kt), `MultiColorScreenSonarNode` em [`MultiColorSonarIndication.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/sonarindication/presentation/component/MultiColorSonarIndication.kt) e `CircleNode` em [`NeonBorderIndication.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/neonindication/presentation/component/NeonBorderIndication.kt). No app: Home → Laboratório → Sonar indication.

---

## Lifecycle aware

### 29. [Sênior] Qual é a ordem de `Lifecycle.State`, e para que serve cada um?

**Resposta curta:** na comparação, `DESTROYED < INITIALIZED < CREATED < STARTED < RESUMED`. No tempo, `DESTROYED` é o último; na ordem do enum, é o menor, e é isso que faz `isAtLeast` responder certo depois da destruição.

**Explicação aprofundada:** cada estado combina com um tipo de trabalho. `INITIALIZED`: registrar contratos de resultado. `CREATED`: manter o que é caro de criar. `STARTED`: atualizar o que está visível. `RESUMED`: o que só vale em primeiro plano. `DESTROYED`: liberar. Não existe "STOPPED": `ON_STOP` leva a `CREATED`.

**Follow-ups prováveis:**
- *Posso passar qualquer um a `repeatOnLifecycle`?* → `INITIALIZED` lança `IllegalArgumentException`; com `DESTROYED`, o bloco nunca roda.
- *O que um observador recebe ao ser registrado com a tela em `RESUMED`?* → `ON_CREATE`, `ON_START` e `ON_RESUME`, em sequência, até alcançar o estado atual.

**O que diferencia uma resposta staff:** separar estado de evento e escolher o estado pela consequência de continuar trabalhando, e não por hábito.

🛠️ Exemplo: [`LifecycleStateOrderSample.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/lifecycleaware/presentation/component/LifecycleStateOrderSample.kt). No app: Home → Laboratório → Lifecycle aware → Lifecycle State Order.

---

### 30. [Sênior] Uma tela mostra a posição do usuário. Quem liga e quem desliga o GPS, e em que estado?

**Resposta curta:** o repositório expõe um `callbackFlow` que liga ao ser coletado e desliga no `awaitClose`. A tela coleta a partir de `STARTED`. O repositório não conhece `Lifecycle`, e a tela não conhece `LocationManager`.

**Explicação aprofundada:** coletar em `viewModelScope` manteria o GPS ligado em segundo plano, porque o `ViewModel` sobrevive ao `onStop`. No lab, `trackLocation()` é uma função suspensa chamada dentro de `ComponentLifecycleAware`: cancelar o bloco cancela a coleta e remove o registro. ✅ Em `CREATED`, o registro some de `dumpsys location`.

**Follow-ups prováveis:**
- *E `stateIn(WhileSubscribed(5000))`?* → também serve, e evita religar na rotação; o custo são até 5 s de GPS com a tela escondida.
- *E se precisar continuar em segundo plano?* → foreground service do tipo `location`, e não um componente de UI.

**O que diferencia uma resposta staff:** provar que desligou, com teste (contagem de registros) e com `dumpsys`, em vez de confiar na leitura do código.

🛠️ Exemplo: [`LocationManagerRepository.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/lifecycleaware/data/sensor/LocationManagerRepository.kt) e [`LocationMapScreen.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/lifecycleaware/presentation/screen/LocationMapScreen.kt). No app: Home → Laboratório → Lifecycle aware → Location Map.

---

### 31. [Staff] O `CollectEffect` usa `Channel` e `repeatOnLifecycle`. Ele ainda pode perder um efeito?

**Resposta curta:** pode. Entre o `Channel` entregar o item e a corrotina retomar, um `ON_STOP` cancela a coleta, e o item já saiu do canal.

**Explicação aprofundada:** `repeatOnLifecycle` observa o ciclo de vida em `Main.immediate`, mas lança o bloco no contexto de quem chamou. Num `LaunchedEffect`, é o dispatcher do Compose, que agenda a retomada. ✅ Enviar e parar na mesma passagem pela main thread perde o efeito na versão original. Coletar em `Dispatchers.Main.immediate` trata o envio na hora, desde que ele também venha da main thread.

**Follow-ups prováveis:**
- *Então `Main.immediate` resolve?* → reduz a janela. O que não pode se perder deve ser estado, marcado como consumido.
- *`SharedFlow` com `replay = 1`?* → troca perda por repetição: o efeito volta a cada novo coletor, inclusive na rotação.

**O que diferencia uma resposta staff:** transformar a suspeita num teste que falha antes da correção e deixar escrito o que continua sem garantia.

🛠️ Exemplo: [`ImprovedLifecycleEffects.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/lifecycleaware/presentation/component/ImprovedLifecycleEffects.kt) e [`CollectEffectSample.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/lifecycleaware/presentation/component/CollectEffectSample.kt). No app: Home → Laboratório → Lifecycle aware → Collect Effect.

---

### 32. [Staff] Um `MapView` fica dentro de um `if` e sai da tela com a Activity em `RESUMED`. Quem o destrói?

**Resposta curta:** ninguém, se você só repassar os eventos do `Lifecycle`: a Activity não mudou de estado. O `onDispose` precisa levar o mapa de `RESUMED` a `DESTROYED` passando por todos os degraus.

**Explicação aprofundada:** `LifecycleForwarder` guarda o último estado repassado, e `release()` usa `Lifecycle.Event.downFrom(state)` até acabar: `ON_PAUSE`, `ON_STOP`, `ON_DESTROY`. Se a Activity já destruiu o mapa, não há degrau a descer e nada se repete. ✅ Os dois casos têm teste em `LifecycleForwarderTest`. Como o repasse é uma lambda, a mesma classe serve ao MapLibre e ao Google Maps.

**Follow-ups prováveis:**
- *Por que não chamar só `onDestroy()`?* → o que `onStart()` ligou continua ligado (ver [`docs/maps`](../maps/02_perguntas_e_respostas.md), pergunta 3).
- *Precisa disso com `maps-compose`?* → não; a biblioteca cuida do ciclo de vida. Para um SDK que só oferece `View`, sim.

**O que diferencia uma resposta staff:** isolar a máquina de estados do SDK nativo, para testá-la na JVM, onde o mapa não roda.

🛠️ Exemplo: [`LifecycleForwarder.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/lifecycleaware/presentation/component/LifecycleForwarder.kt). No app: Home → Laboratório → Lifecycle aware → Location Map → Remover mapa.

---

**Pergunta-síntese para treinar em voz alta:** *"Desenhe a tela inicial de um app de música: um fundo animado em gradiente de malha, a capa do álbum com desfoque progressivo sob o título, um relógio de tempo de reprodução que atualiza a cada segundo e botões com uma indicação própria ao toque. O app atende do Android 7 em diante. Onde mora cada estado, o que para quando a tela é coberta por uma Activity translúcida, o que aparece nos aparelhos sem suporte aos efeitos, e que testes rodam na JVM e quais só rodam em aparelho?"*
