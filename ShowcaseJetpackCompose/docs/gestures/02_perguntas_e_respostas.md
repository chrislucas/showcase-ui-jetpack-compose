# Gestures — Perguntas e respostas (sênior → staff)

> Leia o [`README.md`](README.md) da categoria antes: ele lista cada tópico, cada exemplo e o arquivo. Pratique no app (**Home → Gestures**): cada pergunta indica o exemplo que a demonstra, ou avisa quando o exemplo ainda não existe.
> Etiquetas: **[Sênior]** domínio da API e das armadilhas · **[Staff]** design, escala (milhões de usuários), migração, observabilidade, influência na organização.
> Vários exemplos têm defeitos reais (apontados nas perguntas 3, 6, 8, 9, 10 e 15). Eles ficam no código de propósito, como material de estudo: saber explicá-los vale mais do que decorar a API.

## Índice

| # | Pergunta | Nível | Exemplo |
|---|---|---|---|
| 1 | `clickable` × `pointerInput` + `detectTapGestures` | Sênior | `GestureExample` |
| 2 | Para que serve a chave do `pointerInput`? | Sênior | `GestureExample` |
| 3 | O detector de toque está no pai, mas tocar no filho funciona. Por quê? | Sênior | `GestureExample` |
| 4 | Por que o `onTap` atrasa quando existe `onDoubleTap`? | Sênior | `GestureExample` |
| 5 | Arrasto: `offset { }`, `consume()` e pai rolável | Sênior | `GestureExample` |
| 6 | Segurar e depois arrastar: dois gestos disputam o mesmo dedo | Staff | `GestureExample` |
| 7 | Passagens Initial, Main e Final; como observar sem consumir | Sênior | `MultiColorSonarScreen` (Laboratório) |
| 8 | O que é `InteractionSource` e o que faz `collectIsPressedAsState`? | Sênior | `CustomScaleClickableBox` |
| 9 | Coletar `interactions` dentro do `onClick`: o que acontece? | Sênior | `CustomScaleClickableBox` |
| 10 | `Modifier.scale(valor)` × `graphicsLayer { }` na animação de pressionar | Sênior | `CustomScaleClickableBox` |
| 11 | `indication = null`: o que você perde? | Staff | `CustomScaleClickableBox` |
| 12 | `combinedClickable` e menu de contexto com toque longo | Sênior | sem exemplo ainda |
| 13 | Gestos e acessibilidade: toque longo, toque duplo e arrasto | Staff | sem exemplo ainda |
| 14 | Como dar resposta háptica no Compose? | Sênior | sem exemplo ainda |
| 15 | Onde mora o estado do arrasto? | Staff | `GestureExample` |
| 16 | Como testar gestos sem aparelho? | Staff | `GestureExample`, `CustomScaleClickableBox` |
| 17 | Política de háptica num app com milhões de usuários | Staff | sem exemplo ainda |
| 18 | Code review: card com toque, toque longo e escala | Staff | `CustomScaleClickableBox`, `GestureExample` |

---

### 1. [Sênior] Quando usar `Modifier.clickable` e quando usar `pointerInput` com `detectTapGestures`?

**Resposta curta:** `clickable` é o componente completo de "clicar": trata toque, teclado e mouse, pede foco, publica semântica para leitores de tela (ação de clique, `role`, rótulo), emite interações (`InteractionSource`) e desenha a indicação (ripple). `pointerInput` + `detectTapGestures` só entende ponteiro: dá a posição do toque e eventos de toque duplo e longo, mas não entrega nada do resto. Use `clickable`/`combinedClickable` por padrão e desça para `pointerInput` quando precisar de algo que eles não dão (posição, gesto próprio).

**Explicação aprofundada:** no `GestureExample`, o toque é tratado por `detectTapGestures` no `Box` externo. Funciona com o dedo, mas o resultado é uma tela que o TalkBack (leitor de tela do Android) não consegue operar: não há ação de clique na árvore de semântica, não há foco para teclado, não há ripple. O `CustomScaleClickableBox` usa `clickable` e ganha tudo isso (e depois joga fora a indicação com `indication = null`; ver pergunta 11).

**Follow-ups prováveis:**
- *Preciso da posição do toque, mas quero acessibilidade.* → `pointerInput` para a posição e `Modifier.semantics { onClick(label) { …; true } }` para a ação acessível; ou `clickable` + `InteractionSource`, lendo `PressInteraction.Press.pressPosition`.
- *E toque duplo e longo com semântica?* → `combinedClickable` (pergunta 12).

**O que diferencia uma resposta staff:** tratar `pointerInput` cru em tela de produto como algo que exige justificativa em code review, porque cada uso é uma chance de esquecer acessibilidade e teclado.

🛠️ Exemplo: `GestureExample` em [`GestureExamples.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/gestures/presentation/component/GestureExamples.kt) (Home → Gestures → Gestures) e `CustomScaleClickableBox` em [`CustomScaleClickableBox.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/clickable/presentation/component/CustomScaleClickableBox.kt) (Home → Gestures → Clickable).

---

### 2. [Sênior] Para que serve a chave do `pointerInput`? `pointerInput(Unit)` no exemplo está certo?

**Resposta curta:** o bloco do `pointerInput` é uma coroutine que vive enquanto as chaves não mudam. Quando uma chave muda, a coroutine é cancelada e o bloco recomeça. Com `Unit`, o bloco nunca recomeça, então tudo o que ele capturou no início fica congelado. No exemplo está certo, porque os lambdas só escrevem em `MutableState` (`color`, `tapText`, `offset`): o objeto de estado é sempre o mesmo, só o valor muda.

**Explicação aprofundada:** o problema aparece quando o bloco captura um **valor** que vem por parâmetro: `pointerInput(Unit) { detectTapGestures { onClick(item) } }`. Se o composable recompõe com outro `item` (item reaproveitado numa lista, por exemplo), o gesto continua chamando o `item` antigo. Há duas saídas: passar o valor como chave (`pointerInput(item)`), o que reinicia o detector e cancela um gesto em andamento; ou manter `Unit` e ler o valor mais novo com `rememberUpdatedState`, o que não interrompe o gesto.

**Follow-ups prováveis:**
- *Qual das duas saídas escolher?* → `rememberUpdatedState` para callbacks (não faz sentido cancelar um arrasto porque o lambda mudou); chave para o que muda o **comportamento** do detector (ex.: `enabled`, orientação).
- *Lambda como chave é uma boa ideia?* → não: lambdas que capturam valores instáveis mudam a cada recomposição e o detector reiniciaria o tempo todo.

**O que diferencia uma resposta staff:** saber que esse bug não aparece em teste manual simples (só com dado que muda) e cobrir com um teste que troca o parâmetro e toca de novo.

🛠️ Exemplo: `GestureExample` em [`GestureExamples.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/gestures/presentation/component/GestureExamples.kt) (Home → Gestures → Gestures).

---

### 3. [Sênior] No `GestureExample`, o `detectTapGestures` está no `Box` de fora e o texto "Tap or drag me" está no quadrado de dentro. Tocar no quadrado muda a cor. E tocar fora dele?

**Resposta curta:** também muda. O detector de toque está no `Box` que ocupa a tela inteira (`fillMaxSize`), então qualquer ponto da área responde. O toque no quadrado funciona porque o filho (que só detecta arrasto) não consome o evento de "dedo desceu"; o evento continua disponível para o pai.

**Explicação aprofundada:** o Compose entrega cada evento de ponteiro a todos os nós que estão sob o dedo, do mais interno ao mais externo na passagem principal (pergunta 7). O `detectDragGestures` do quadrado espera o dedo passar da distância mínima de arrasto (*touch slop*) antes de consumir qualquer coisa. Num toque parado ele não consome nada, e o `detectTapGestures` do pai reconhece o toque. Quando o dedo se move além do *touch slop*, o filho consome o movimento e o detector do pai desiste do toque. Isso é um defeito do exemplo: o texto diz "toque em mim", mas o alvo de toque é a tela toda. O correto seria o detector de toque estar no mesmo nó do quadrado.

**Follow-ups prováveis:**
- *Como fazer só o quadrado responder ao toque?* → mover `detectTapGestures` para o quadrado. Os dois detectores podem ficar no mesmo `pointerInput`? Não em sequência: cada `detect*` suspende para sempre. Use dois `pointerInput` ou lance cada detector com `launch` dentro de um `coroutineScope`.
- *A ordem dos dois `pointerInput` no mesmo nó importa?* → sim: na passagem principal o modifier mais interno da cadeia (o que vem depois) recebe o evento primeiro.

**O que diferencia uma resposta staff:** descrever o comportamento a partir do mecanismo (quem recebe, quem consome, em que passagem) em vez de "testei e funcionou", e apontar o descompasso entre o que a tela promete e a área que responde.

🛠️ Exemplo: `GestureExample` em [`GestureExamples.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/gestures/presentation/component/GestureExamples.kt) (Home → Gestures → Gestures).

---

### 4. [Sênior] No `GestureExample`, o "Tapped!" aparece com um pequeno atraso depois de soltar o dedo. Por quê?

**Resposta curta:** porque o detector também tem `onDoubleTap`. Depois do primeiro toque ele precisa esperar o tempo de toque duplo para saber se vem um segundo toque. Só quando esse tempo passa ele chama `onTap`.

**Explicação aprofundada:** o tempo vem de `ViewConfiguration` (`doubleTapTimeoutMillis`), lido dentro do `pointerInput` por `viewConfiguration`. Sem `onDoubleTap`, o `onTap` dispara assim que o dedo sobe. É uma troca de produto: oferecer toque duplo deixa o toque simples mais lento. O mesmo vale para `combinedClickable` com `onDoubleClick`.

**Follow-ups prováveis:**
- *Como dar retorno imediato mesmo com toque duplo?* → use `onPress` (dispara no dedo descendo) para o retorno visual e deixe a ação para `onTap`.
- *E o toque longo, atrasa o toque simples?* → não: o toque longo é decidido enquanto o dedo ainda está na tela.

**O que diferencia uma resposta staff:** questionar se o toque duplo vale o custo (latência percebida em toda a tela, gesto que ninguém descobre sozinho, pior acessibilidade) antes de discutir a implementação.

🛠️ Exemplo: `GestureExample` em [`GestureExamples.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/gestures/presentation/component/GestureExamples.kt) (Home → Gestures → Gestures).

---

### 5. [Sênior] No arrasto do exemplo: por que `offset { }` com lambda, o que faz `change.consume()` e o que acontece se a tela estiver dentro de uma lista rolável?

**Resposta curta:** `offset { IntOffset(…) }` lê o estado na fase de Layout, então cada pixel de arrasto só reposiciona o quadrado, sem recompor. `consume()` marca o evento como "já usado" para que outros detectores (um pai rolável, por exemplo) não reajam ao mesmo movimento. Dentro de uma lista rolável, quem passar primeiro do *touch slop* e consumir leva o gesto.

**Explicação aprofundada:** o Compose tem três fases: Composition (o que mostrar), Layout (medir e posicionar) e Drawing (pintar). Um estado lido numa fase só refaz aquela fase e as seguintes. `Modifier.offset(x = valor.dp)` leria `offset` no corpo do composable e recomporia a cada evento de arrasto. Sobre o `consume()`: nas versões recentes do Compose o próprio `detectDragGestures` consome a mudança depois de chamar `onDrag`, então a chamada explícita do exemplo é redundante, mas inofensiva, e deixa a intenção visível. Consumir não "bloqueia" a entrega: os outros nós ainda recebem o evento, só que já marcado como consumido, e os detectores bem-comportados o ignoram.

**Follow-ups prováveis:**
- *Arrasto horizontal dentro de lista vertical?* → `detectHorizontalDragGestures` (ou `Modifier.draggable(orientation = Horizontal)`): o *touch slop* é medido só no eixo certo e a lista continua rolando na vertical.
- *`detectDragGestures` × `Modifier.draggable` × `anchoredDraggable`?* → o primeiro é livre em 2D; `draggable` é de um eixo, com estado e velocidade no fim; `anchoredDraggable` adiciona pontos de parada (âncoras), como em um *bottom sheet*.

**O que diferencia uma resposta staff:** citar o caso de disputa de gestos com o *back* preditivo e com gestos de borda do sistema, e a decisão de não colocar arrasto horizontal colado na borda da tela.

🛠️ Exemplo: `GestureExample` em [`GestureExamples.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/gestures/presentation/component/GestureExamples.kt) (Home → Gestures → Gestures).

---

### 6. [Staff] No `GestureExample`, se o usuário segura o dedo no quadrado e só depois arrasta, o que acontece? Como você desenharia a convivência de toque longo e arrasto?

**Resposta curta:** pelo código, os dois gestos disparam: enquanto o dedo está parado, o detector de toque do pai conta o tempo e chama `onLongPress` (quadrado vermelho, "Long Pressed!"); quando o dedo se move, o `detectDragGestures` do filho começa o arrasto. Nada coordena os dois detectores, porque estão em nós diferentes e cada um decide sozinho.

**Explicação aprofundada:** dois detectores independentes sobre o mesmo dedo só se coordenam por consumo de eventos, e toque parado não gera movimento para consumir. Se o produto quer "segurar para arrastar" (reordenar uma lista), o detector certo é `detectDragGesturesAfterLongPress`, que é um gesto só, com um único dono. Se quer "toque longo abre menu" **e** "arrastar move", é preciso decidir a regra (ex.: o arrasto cancela o menu) e implementá-la em um único detector ou em uma máquina de estados, não em dois `pointerInput` que não se conhecem.

**Follow-ups prováveis:**
- *Como escrever um detector próprio?* → `awaitEachGesture { val down = awaitFirstDown(); … }` com `awaitPointerEvent()`, `waitForUpOrCancellation()` e `withTimeoutOrNull(viewConfiguration.longPressTimeoutMillis)`.
- *Como o usuário descobre o gesto?* → não descobre sozinho: toda ação escondida em gesto precisa de um caminho visível (botão, menu) e de uma ação de acessibilidade (pergunta 13).

**O que diferencia uma resposta staff:** tratar conflito de gestos como especificação de produto (uma tabela "gesto → ação → quem vence") revisada com design, e manter os detectores compostos em um componente único do design system em vez de cada tela montar o seu.

🛠️ Exemplo: `GestureExample` em [`GestureExamples.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/gestures/presentation/component/GestureExamples.kt) (Home → Gestures → Gestures).

---

### 7. [Sênior] O que são as passagens Initial, Main e Final de um evento de ponteiro? Como observar um toque sem atrapalhar quem o trata?

**Resposta curta:** cada evento percorre a árvore três vezes. **Initial**: do ancestral para o descendente (o pai pode interceptar antes do filho). **Main**: do descendente para o ancestral (é a passagem padrão; o filho decide primeiro). **Final**: do ancestral para o descendente de novo (serve para saber o que foi consumido). Para só observar, leia os eventos e não chame `consume()`.

**Explicação aprofundada:** `awaitPointerEvent()` usa `PointerEventPass.Main` por padrão. O exemplo `MultiColorSonarScreen` (categoria Laboratório) faz exatamente "observar sem consumir": um `pointerInput` com `awaitPointerEventScope { while (true) { awaitPointerEvent() … } }` lê `pressure` do primeiro ponteiro e guarda num estado, enquanto o `clickable` do mesmo nó continua tratando o clique. Vale notar dois pontos desse código: ele depende da ordem em que os dois modifiers recebem o evento para que a pressão esteja atualizada quando a indicação a lê; e `pressure` só tem valor útil em aparelhos e ponteiros que informam pressão.

**Follow-ups prováveis:**
- *Quando usar a passagem Initial?* → quando o pai precisa decidir antes do filho, como um contêiner que intercepta o gesto para rolar ou para bloquear toques durante uma animação.
- *`consume()` impede o pai de receber?* → não. O pai recebe; `isConsumed` vem `true` e cabe a ele respeitar.

**O que diferencia uma resposta staff:** ligar o modelo de passagens a problemas reais de integração (mapa dentro de *pager*, carrossel dentro de lista, *bottom sheet* com conteúdo rolável) e saber que a solução padrão para rolagem aninhada é `NestedScrollConnection`, não interceptar ponteiro na mão.

🛠️ Exemplo: `MultiColorSonarScreen` em [`MultiColorSonarIndication.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/sonarindication/presentation/component/MultiColorSonarIndication.kt) (Home → Laboratório → Sonar indication).

---

### 8. [Sênior] O que é `InteractionSource` e o que faz `collectIsPressedAsState`?

**Resposta curta:** `InteractionSource` é um fluxo de eventos de interação de um componente: pressionar (`PressInteraction.Press`, `Release`, `Cancel`), foco, *hover* (ponteiro em cima) e arrasto. O componente (`clickable`) emite; quem quiser reage. `collectIsPressedAsState` coleta esse fluxo e devolve um `State<Boolean>` que é `true` enquanto houver um `Press` sem `Release`/`Cancel`.

**Explicação aprofundada:** no `CustomScaleClickableBox`, o mesmo `MutableInteractionSource` é passado ao `clickable` e observado com `collectIsPressedAsState`; o booleano alimenta `animateFloatAsState` (escala 1 → 0,92) e o texto. O `remember` em volta do `MutableInteractionSource()` é obrigatório: sem ele, cada recomposição criaria uma fonte nova e o estado de pressionado se perderia. Dois detalhes de comportamento que o entrevistador costuma cobrar: dentro de um contêiner rolável, o `clickable` atrasa um pouco a emissão do `Press` para não piscar o retorno visual quando o usuário só quer rolar; e num toque muito rápido o `Press` e o `Release` chegam quase juntos, então uma animação guiada por `isPressed` mal começa antes de voltar.

**Follow-ups prováveis:**
- *Por que as interações são eventos e não um booleano?* → porque pode haver várias ao mesmo tempo (pressionado **e** focado) e porque o evento carrega dados (`pressPosition`, e o `Release` aponta para o `Press` que encerra).
- *Posso emitir interações na mão?* → sim, `emit`/`tryEmit` no `MutableInteractionSource`; é assim que se testa uma indicação e que componentes próprios (com `pointerInput`) se integram ao ripple.
- *Preciso sempre criar o `InteractionSource`?* → não: passe `null` se você não vai observá-lo; o `clickable` cria um internamente quando precisa.

**O que diferencia uma resposta staff:** enxergar `InteractionSource` como o contrato que separa "o que o usuário está fazendo" de "como mostramos isso", o que permite trocar o retorno visual do app inteiro sem tocar nos componentes.

🛠️ Exemplo: `CustomScaleClickableBox` em [`CustomScaleClickableBox.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/clickable/presentation/component/CustomScaleClickableBox.kt) (Home → Gestures → Clickable).

---

### 9. [Sênior] No `CustomScaleClickableBox`, o `onClick` faz `coroutineScope.launch { interactionSource.interactions.collect { … } }`. O que acontece depois de dez cliques?

**Resposta curta:** ficam dez coletores vivos. `interactions` é um fluxo quente, que nunca termina; cada clique lança uma coroutine nova que coleta para sempre (até o composable sair da tela, quando o escopo do `rememberCoroutineScope` é cancelado). Cada interação passa a gerar dez linhas de log. E o primeiro `Press` nunca é registrado, porque a coleta só começa depois do primeiro clique.

**Explicação aprofundada:** o erro é confundir "reagir a um evento" com "começar a observar". Observar um fluxo é um efeito ligado ao ciclo de vida do composable, não uma resposta a clique. A forma correta é `LaunchedEffect(interactionSource) { interactionSource.interactions.collect { … } }`: uma única coleta, iniciada quando o composable entra na composição, cancelada quando sai, reiniciada se a fonte mudar. `rememberCoroutineScope` serve para lançar trabalho **finito** a partir de um callback (ex.: `scope.launch { listState.animateScrollToItem(0) }`).

**Follow-ups prováveis:**
- *Como você detectaria isso em produção?* → é difícil: não quebra nada visível. Aparece como trabalho duplicado crescente (logs, eventos de analytics em dobro). É um caso para revisão de código e lint, não para monitoramento.
- *Um fluxo quente perde eventos?* → o coletor só vê o que é emitido enquanto ele está coletando; por isso o primeiro `Press` do exemplo some.

**O que diferencia uma resposta staff:** generalizar a regra ("`collect` de fluxo infinito dentro de callback é sempre suspeito") e propor uma verificação automática para ela.

🛠️ Exemplo: `CustomScaleClickableBox` em [`CustomScaleClickableBox.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/clickable/presentation/component/CustomScaleClickableBox.kt) (Home → Gestures → Clickable).

---

### 10. [Sênior] A animação de pressionar usa `Modifier.scale(scale)`. Há algo a melhorar?

**Resposta curta:** sim. `scale` (o valor animado) é lido no corpo do composable, então cada quadro da animação recompõe o `CustomScaleClickableBox` inteiro. Trocar por `Modifier.graphicsLayer { scaleX = scale; scaleY = scale }` adia a leitura para a fase de desenho: a animação só atualiza a camada gráfica, sem recompor.

**Explicação aprofundada:** `Modifier.scale(valor)` recebe um número pronto; para entregar esse número, o composable precisa ler o estado durante a composição. A versão com lambda de `graphicsLayer` só lê quando a camada é atualizada. Outras melhorias no mesmo trecho: `tween(100)` recomeça do zero a cada inversão, enquanto `spring` preserva a velocidade quando o usuário solta no meio da animação (ver a categoria Animation); e falta o parâmetro `label` em `animateFloatAsState`, que identifica a animação nas ferramentas de inspeção. Um ponto a observar e não necessariamente corrigir: como `scale` vem antes de `clickable` na cadeia, a área de toque encolhe junto com o desenho durante o pressionar.

**Follow-ups prováveis:**
- *A recomposição aqui é um problema de verdade?* → neste exemplo, pouco: o escopo é pequeno. Vira problema quando o componente é um item de lista ou tem conteúdo caro. A resposta honesta é "meça" (contador de recomposições do Layout Inspector).
- *O `Text` que mostra "Pressionado" não recompõe de qualquer jeito?* → recompõe quando `isPressed` muda (duas vezes por toque), não a cada quadro.

**O que diferencia uma resposta staff:** não vender a troca como regra absoluta: explicar o mecanismo, dizer quando o ganho é real e como provar com medição.

🛠️ Exemplo: `CustomScaleClickableBox` em [`CustomScaleClickableBox.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/clickable/presentation/component/CustomScaleClickableBox.kt) (Home → Gestures → Clickable).

---

### 11. [Staff] O exemplo passa `indication = null` e faz o retorno visual "por fora", com escala. O que se perde e como você faria isso num design system?

**Resposta curta:** `Indication` é o desenho que mostra o estado de interação de um componente. Com `null`, some todo retorno que não seja o que você reimplementou: o exemplo trata "pressionado", mas quem navega por teclado ou controle não vê **foco**, e mouse não vê *hover*. E a escala fica presa a este composable: o próximo componente precisa copiar o código. Num design system, a escala deveria ser uma `Indication` própria, passada ao `clickable` ou fornecida ao app inteiro por `LocalIndication`.

**Explicação aprofundada:** a API atual para isso é `IndicationNodeFactory`: uma fábrica que recebe o `InteractionSource` e cria um nó de modifier (`Modifier.Node`) que coleta as interações e desenha. Um nó de desenho consegue aplicar escala ao conteúdo (`scale(…) { drawContent() }` dentro de `ContentDrawScope`), então "encolher ao pressionar" cabe numa indicação, junto com o tratamento de foco e *hover*. A categoria Modifiers tem os exemplos (`NeonBorderIndication`) e as perguntas sobre o mecanismo.

**Follow-ups prováveis:**
- *Como trocar o ripple do app todo?* → `CompositionLocalProvider(LocalIndication provides MinhaIndication)` na raiz do tema; todo `clickable` que não recebe `indication` explícita usa a do local.
- *`indication = null` é sempre errado?* → não: é legítimo quando o retorno vem de outro lugar (o componente pai já indica) ou quando o elemento não deve parecer clicável. O erro é remover sem substituir foco e *hover*.

**O que diferencia uma resposta staff:** defender uma regra para a organização ("`indication = null` fora do design system precisa de justificativa"), com a alternativa pronta, em vez de corrigir tela por tela.

🛠️ Exemplo: `CustomScaleClickableBox` em [`CustomScaleClickableBox.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/clickable/presentation/component/CustomScaleClickableBox.kt) (Home → Gestures → Clickable). Veja também [`../modifiers/02_perguntas_e_respostas.md`](../modifiers/02_perguntas_e_respostas.md).

---

### 12. [Sênior] Como você implementa "toque longo abre um menu de contexto"?

**Resposta curta:** com `Modifier.combinedClickable(onClick = …, onLongClick = …, onLongClickLabel = …)`. Ele faz o que o `clickable` faz (semântica, foco, indicação) e acrescenta toque longo e toque duplo. O `onLongClick` muda um estado (`menuAberto = true`) e um `DropdownMenu` ancorado no item lê esse estado.

**Explicação aprofundada:** a vantagem sobre `detectTapGestures(onLongPress = …)` é a semântica: o toque longo vira uma ação que o TalkBack anuncia e executa, com o rótulo de `onLongClickLabel`. Sobre háptica: nas versões recentes da Foundation o `combinedClickable` tem o parâmetro `hapticFeedbackEnabled`, que faz o aparelho vibrar no toque longo sem código seu; confira a assinatura na versão do projeto antes de chamar `performHapticFeedback` na mão, para não vibrar duas vezes. Se o menu precisa abrir na posição do dedo, aí sim é necessário guardar a posição (via `pointerInput` ou `PressInteraction.Press.pressPosition`).

**Follow-ups prováveis:**
- *E `onDoubleClick`?* → mesmo custo da pergunta 4: o clique simples passa a esperar o tempo de toque duplo.
- *Mouse e teclado?* → clique com botão direito e tecla de menu são o equivalente esperado do toque longo em telas grandes; vale tratar se o app roda em tablet/desktop.

**O que diferencia uma resposta staff:** lembrar que o menu de contexto não pode ser o único caminho para a ação (pergunta 13) e que o componente de item de lista do design system deveria oferecer isso pronto.

🛠️ Sem exemplo no app ainda: [`CombinedClickComponent.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/tapandpress/presentation/component/CombinedClickComponent.kt) só tem a anotação (Home → Gestures → Tap and press). Exemplo sugerido: um item de lista com `combinedClickable` que abre um `DropdownMenu` no toque longo e mostra, lado a lado, a versão com `detectTapGestures` para comparar no TalkBack.

---

### 13. [Staff] Um PR adiciona "deslizar para arquivar", "toque longo para selecionar" e "toque duplo para curtir". O que você exige em acessibilidade?

**Resposta curta:** que toda ação escondida em gesto tenha (1) uma ação de acessibilidade equivalente e (2) um caminho visível na tela. Gestos de arrasto, toque longo e toque duplo são difíceis ou impossíveis para quem usa leitor de tela, acionador externo (*switch*) ou tem limitação motora.

**Explicação aprofundada:** no Compose, isso se faz na semântica: `combinedClickable` já publica clique e toque longo com rótulo; para o resto, `Modifier.semantics { customActions = listOf(CustomAccessibilityAction("Arquivar") { arquivar(); true }) }`. O TalkBack lista essas ações no menu de ações do item. O `GestureExample` do app é o contraexemplo: tudo é `pointerInput`, não há uma única ação na árvore de semântica, e o quadrado não pode ser movido sem arrastar. As diretrizes de acessibilidade (WCAG, critério de gestos de ponteiro) pedem alternativa de toque simples para gestos baseados em trajetória.

**Follow-ups prováveis:**
- *Como validar?* → teste de UI com `assert(SemanticsMatcher.keyIsDefined(SemanticsActions.CustomActions))`/`OnLongClick`, e uma passada manual com TalkBack no fluxo.
- *E o tamanho do alvo?* → 48 dp no mínimo; `minimumInteractiveComponentSize()` do Material garante isso sem mudar o desenho.

**O que diferencia uma resposta staff:** transformar a exigência em contrato do componente (o item de lista do design system recebe `actions` e gera gesto **e** semântica a partir da mesma lista), para que seja impossível criar um sem o outro.

🛠️ Sem exemplo no app ainda. Exemplo sugerido: o mesmo item da pergunta 12 com `customActions`, e um teste que verifica as ações na árvore de semântica.

---

### 14. [Sênior] Como dar resposta háptica (vibração curta) a um evento no Compose?

**Resposta curta:** `val haptic = LocalHapticFeedback.current` e, no evento, `haptic.performHapticFeedback(HapticFeedbackType.LongPress)` (ou outro tipo). No Android isso delega para a háptica da `View`, que respeita a configuração do usuário e não pede a permissão `VIBRATE`.

**Explicação aprofundada:** `HapticFeedbackType` começou com poucos tipos (`LongPress`, `TextHandleMove`) e ganhou outros nas versões recentes (confirmação, rejeição, alternância, marcas de um seletor). Escolha o tipo pelo **significado** do evento, não pela sensação: o sistema e o fabricante mapeiam cada tipo para o efeito adequado ao aparelho. A API `Vibrator`/`VibrationEffect` é o nível abaixo: serve para padrões próprios, exige a permissão `VIBRATE` e deixa por sua conta respeitar as preferências do usuário e as diferenças de hardware.

**Follow-ups prováveis:**
- *Onde chamar?* → no callback do evento (toque longo reconhecido, item encaixou numa âncora, valor do seletor mudou). Nunca em função do corpo do composable: a recomposição pode repetir a chamada.
- *Háptica em arrasto contínuo?* → só em marcos discretos (passou de um limite, encaixou); vibração a cada pixel incomoda e gasta bateria.

**O que diferencia uma resposta staff:** ver háptica como linguagem do produto com poucas "palavras" bem definidas, e não como enfeite que cada tela usa como quer (pergunta 17).

🛠️ Sem exemplo no app ainda: [`HapticFeedbacks.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/haptics/presentation/component/HapticFeedbacks.kt) só tem a anotação (Home → Gestures → Haptics). Exemplo sugerido: uma grade de botões, um por `HapticFeedbackType` disponível, mais um seletor que vibra a cada passo.

---

### 15. [Staff] No `GestureExample`, a posição do quadrado é `remember { mutableStateOf(Offset.Zero) }`. Onde esse estado deveria morar e o que falta nele?

**Resposta curta:** a posição **durante** o arrasto é estado de UI: muda dezenas de vezes por segundo e só interessa ao desenho, então fica no composable (ou num *state holder* de UI), como está. O que falta: sobreviver à rotação e à morte do processo (`rememberSaveable` com um `Saver` para `Offset`) e ter limites, porque hoje o quadrado pode ser arrastado para fora da tela e não volta.

**Explicação aprofundada:** mandar cada evento de arrasto para o `ViewModel` coloca tráfego de alta frequência numa camada pensada para estado de tela e regra de negócio, e normalmente obriga a ler a posição na composição (recompondo a cada quadro). O desenho que escala é: o composable guarda a posição; o `ViewModel` recebe o **resultado** do gesto (`onDragEnd`: "soltou na lixeira", "posição final x, y" se isso for dado de negócio). Para os limites, o detector precisa conhecer o tamanho do contêiner (`onSizeChanged` no pai, ou `BoxWithConstraints`) e restringir com `coerceIn`. Guardar a posição em pixels também é uma decisão: ao restaurar em outra densidade ou tamanho de janela, a posição salva pode cair fora da tela; fração do contêiner é mais robusta.

**Follow-ups prováveis:**
- *E se a posição for dado de negócio (um quadro de notas adesivas)?* → mesma divisão: UI durante o gesto, persistência no fim, com a posição normalizada.
- *Como animar a volta quando solta fora do limite?* → `Animatable<Offset, …>` com `animateTo` em `onDragEnd` e `snapTo` durante o arrasto.

**O que diferencia uma resposta staff:** justificar a fronteira pelo custo (frequência do evento, fase em que o valor é lido, o que precisa sobreviver a quê) e não por dogma de arquitetura.

🛠️ Exemplo: `GestureExample` em [`GestureExamples.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/gestures/presentation/component/GestureExamples.kt) (Home → Gestures → Gestures).

---

### 16. [Staff] Como você testaria esses gestos sem aparelho e sem teste instável?

**Resposta curta:** teste de UI do Compose (na JVM com Robolectric ou instrumentado) com `performTouchInput`: `click()`, `doubleClick()`, `longClick()`, `swipe…()` e, para controle fino, `down()`, `moveBy()`, `up()`. Para o que depende de tempo (toque duplo, toque longo, animação), controlo o relógio de teste (`mainClock.autoAdvance = false` e `advanceTimeBy`). Para retorno visual, emito interações direto no `MutableInteractionSource`.

**Explicação aprofundada:** o que cada exemplo pede. `GestureExample`: verificar o texto depois de `click()` (lembrando que o `onTap` só chega após o tempo de toque duplo: o relógio precisa avançar), depois de `longClick()` e a posição depois de um arrasto (`assertPositionInRootIsEqualTo` ou os limites do nó). Para isso o exemplo precisaria de `testTag` no quadrado; hoje não tem. `CustomScaleClickableBox`: o teste que pegaria o defeito da pergunta 9 conta quantas vezes o efeito colateral acontece após vários cliques. Háptica: fornecer um `HapticFeedback` falso com `CompositionLocalProvider(LocalHapticFeedback provides fake)` e verificar as chamadas.

**Follow-ups prováveis:**
- *Por que não só teste instrumentado?* → custa emulador no CI e é mais lento; para lógica de gesto, a JVM basta. Instrumentado fica para integração e para o que depende do sistema.
- *De onde vem a instabilidade em teste de gesto?* → de tempo real (`Thread.sleep`, esperas implícitas) e de coordenadas que dependem do tamanho da tela. Relógio controlado e coordenadas relativas ao nó resolvem.

**O que diferencia uma resposta staff:** definir quais comportamentos de gesto são contrato do componente (e portanto têm teste no design system) e quais são detalhe da tela, e manter o tempo de execução desses testes baixo o bastante para rodar em todo PR.

🛠️ Exemplo: `GestureExample` em [`GestureExamples.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/gestures/presentation/component/GestureExamples.kt) e `CustomScaleClickableBox` em [`CustomScaleClickableBox.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/clickable/presentation/component/CustomScaleClickableBox.kt). O app ainda não tem testes para eles.

---

### 17. [Staff] Você é responsável pela háptica de um app com milhões de usuários e dezenas de times. Como organiza isso?

**Resposta curta:** defino um vocabulário pequeno de eventos com significado (confirmação, erro, seleção, limite atingido, toque longo), mapeio cada um para um tipo de háptica do sistema, e entrego isso dentro dos componentes do design system. As telas não chamam háptica direto: usam o componente, e a vibração certa vem junto.

**Explicação aprofundada:** os riscos em escala são: excesso (tudo vibra, o usuário desliga), inconsistência (a mesma ação vibra diferente em duas telas), e diferença entre aparelhos (motores de vibração variam muito; alguns aparelhos não têm). Usar os tipos do sistema, em vez de padrões próprios, transfere para o sistema e o fabricante a adaptação ao hardware e o respeito às preferências do usuário. Para o código, uma interface própria (`AppHaptics.confirm()`, `.reject()`) sobre `LocalHapticFeedback` permite trocar o mapeamento em um lugar só, desligar por configuração remota e testar com um falso.

**Follow-ups prováveis:**
- *Como saber se a háptica ajuda?* → experimento com grupo de controle em fluxos específicos (erro em formulário, confirmação de pagamento), olhando conclusão da tarefa e reclamações; não há métrica direta de "vibrou bem".
- *Quando não vibrar?* → em eventos frequentes ou iniciados pelo sistema (atualização de lista, chegada de dado), e em tudo o que acontece sem ação do usuário.

**O que diferencia uma resposta staff:** tratar o tema como produto com dono, diretriz escrita e revisão de design, e desenhar a API para que o caminho fácil seja o correto.

🛠️ Sem exemplo no app ainda (Home → Gestures → Haptics só tem anotação). Exemplo sugerido: uma interface `AppHaptics` fornecida por `CompositionLocal`, usada por dois componentes, com um teste que troca a implementação por um falso.

---

### 18. [Staff] Code review: o que está errado?

```kotlin
@Composable
fun FavoriteCard(item: Item, onOpen: (Item) -> Unit, onFavorite: (Item) -> Unit) {
    val interactionSource = MutableInteractionSource()
    val pressed by interactionSource.collectIsPressedAsState()
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    Box(
        Modifier
            .scale(if (pressed) 0.95f else 1f)
            .pointerInput(Unit) {
                detectTapGestures(
                    onTap = { onOpen(item) },
                    onLongPress = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onFavorite(item)
                    },
                )
            }
            .clickable(interactionSource = interactionSource, indication = null) {
                scope.launch {
                    interactionSource.interactions.collect { Log.d("Card", "$it") }
                }
                onOpen(item)
            },
    ) {
        Text(item.title)
    }
}
```

**Problemas:**
1. `MutableInteractionSource()` sem `remember`: cada recomposição cria uma fonte nova; o `clickable` e o `collectIsPressedAsState` são religados e o estado de pressionado se perde (pergunta 8).
2. `pointerInput(Unit)` capturando `item`, `onOpen` e `onFavorite`: se o card recompõe com outro item, o gesto continua usando o antigo (pergunta 2).
3. Dois tratadores de toque no mesmo nó. O `clickable` vem depois na cadeia, então recebe o evento primeiro na passagem principal e consome o "dedo desceu". O `detectTapGestures` espera um evento não consumido e não chega a começar: o toque longo nunca dispara (perguntas 3 e 7).
4. `collect` de um fluxo infinito dentro do `onClick`: um coletor a mais por clique, para sempre (pergunta 9).
5. `indication = null` sem substituto para foco e *hover*; o toque longo, mesmo se funcionasse, não existiria para o TalkBack (perguntas 11 e 13).
6. Menores: escala sem animação e lida na composição (pergunta 10); falta o parâmetro `modifier`.

**Versão corrigida:**

```kotlin
@Composable
fun FavoriteCard(
    item: Item,
    onOpen: (Item) -> Unit,
    onFavorite: (Item) -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 0.95f else 1f, label = "cardScale")

    Box(
        modifier
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .combinedClickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current, // mantém foco e hover
                role = Role.Button,
                onLongClickLabel = "Favoritar",
                onLongClick = { onFavorite(item) }, // háptica: ver hapticFeedbackEnabled
                onClick = { onOpen(item) },
            ),
    ) {
        Text(item.title)
    }
}
```

Um único dono para os gestos (`combinedClickable`), que lê `item` e os callbacks atuais porque é reconfigurado a cada recomposição; nada de coleta em callback (se o log for necessário, `LaunchedEffect(interactionSource)`); o toque longo vira ação de acessibilidade com rótulo. Num design system, a escala iria para uma `Indication` própria em vez de ficar no card.

🛠️ Exemplo: os problemas 4, 5 e 6 existem em `CustomScaleClickableBox` em [`CustomScaleClickableBox.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/clickable/presentation/component/CustomScaleClickableBox.kt) (Home → Gestures → Clickable); os problemas 2 e 3 são o lado perigoso do padrão usado em `GestureExample` em [`GestureExamples.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/gestures/presentation/component/GestureExamples.kt) (Home → Gestures → Gestures).

---

**Pergunta-síntese para treinar em voz alta:** *"Desenhe o item de uma caixa de entrada com 10 mil mensagens: tocar abre, toque longo entra em modo de seleção com vibração, deslizar arquiva, tudo dentro de uma lista rolável e de um pager horizontal. Que modifiers você usa e em que ordem, quem vence cada disputa de gesto, onde mora cada estado, como o TalkBack executa as três ações, e quais testes rodam em todo PR?"*
