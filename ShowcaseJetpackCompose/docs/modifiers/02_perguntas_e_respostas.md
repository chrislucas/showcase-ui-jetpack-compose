# Modifiers — Perguntas e respostas (sênior → staff)

> Leia o [`README.md`](README.md) da categoria antes: ele lista cada tópico, cada exemplo e o arquivo. Pratique no app (**Home → Modifiers**): cada pergunta indica o exemplo que a demonstra. Algumas perguntas usam código da categoria Laboratório (**Home → Laboratório → Neon indication / Sonar indication**) e de [`ModifierExtension.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/core/common/ModifierExtension.kt).
> Etiquetas: **[Sênior]** domínio da API e das armadilhas · **[Staff]** design, escala (milhões de usuários), migração, observabilidade, influência na organização.
> Vários exemplos têm defeitos reais (perguntas 2, 6, 8, 11, 12, 13, 16, 17 e 20). Eles são material de estudo: saber explicá-los vale mais do que decorar a API.

## Índice

| # | Pergunta | Nível | Exemplo |
|---|---|---|---|
| 1 | Quais são as formas de criar um modifier próprio? | Sênior | `emphasisedPane`, `circle`, `ModifierExtension.kt` |
| 2 | Por que `composed { }` é desaconselhado? | Sênior | `emphasisedPane` |
| 3 | As três peças de um `Modifier.Node` | Sênior | `circle` / `CircleElement` / `CircleNode` |
| 4 | Por que o `ModifierNodeElement` precisa de `equals`/`hashCode`? | Sênior | `CircleElement`, `MultiColorSonarIndication` |
| 5 | `update()` e invalidação: quem manda redesenhar? | Staff | `CircleElement.update` |
| 6 | O `CircleNode` não chama `drawContent()`. E daí? | Sênior | `DrawModifierNodeSample` |
| 7 | O que é `Indication` e como se liga ao `InteractionSource`? | Sênior | `CustomIndicatorScreen` |
| 8 | Por que a fábrica de indicação é `data class` e fica num `remember`? | Sênior | `NeonBorderIndication`, `MultiColorSonarIndication` |
| 9 | Ciclo de vida do nó: `onAttach`, `coroutineScope`, `onDetach` | Sênior | `NeonBorderNode` |
| 10 | Como o desenho se atualiza sem recomposição? | Sênior | `NeonBorderNode.draw` |
| 11 | `collect` × `collectLatest` ao ouvir interações | Sênior | `NeonBorderNode`, `SonarNode`, `MultiColorScreenSonarNode` |
| 12 | Pixels fixos, raio e borda no `NeonBorderNode` | Staff | `NeonBorderNode.draw` |
| 13 | A indicação só trata "pressionado". O que falta? | Staff | `NeonBorderNode` |
| 14 | Como ler tema e `CompositionLocal` dentro de um nó? | Staff | `emphasisedPane` |
| 15 | Um nó com várias responsabilidades: `DelegatingNode` | Staff | `NeonBorderNode` (ponto de partida) |
| 16 | Modifier condicional e `@Composable` em fábrica de modifier | Sênior | `conditional`, `testTagAsResourceId` |
| 17 | Capturar um composable em imagem: `printable(graphicsLayer)` | Staff | `printable` |
| 18 | Como testar um modifier e uma indicação próprios? | Staff | `CustomIndicatorScreen`, `CircleElement` |
| 19 | Modifiers próprios num design system de 40 times | Staff | todos |
| 20 | Code review: `emphasisedPane` | Staff | `emphasisedPane` |

---

### 1. [Sênior] Quais são as formas de criar um modifier próprio e como você escolhe?

**Resposta curta:** três. (1) Uma função de extensão que encadeia modifiers existentes, quando não há estado nem comportamento novo. (2) Uma fábrica `@Composable` (`@Composable fun Modifier.x(): Modifier`), quando é preciso ler algo da composição (tema, `CompositionLocal`, `remember`). (3) `Modifier.Node`, quando o modifier tem comportamento próprio: desenha, mede, trata ponteiro, guarda estado ou roda coroutine. `Modifier.composed { }` é a quarta forma, antiga, hoje desaconselhada.

**Explicação aprofundada:** o app tem as quatro. `fillAdaptiveWidth` e `printable` (em `ModifierExtension.kt`) são encadeamento puro. `safeDrawing()` e `conditional` são fábricas `@Composable`. `Modifier.circle(color)` (Laboratório) é `Modifier.Node` completo. `emphasisedPane` usa `composed`. O critério prático: comece pelo mais simples; suba para `Modifier.Node` quando houver estado ou trabalho por instância. A fábrica `@Composable` tem duas limitações: só pode ser chamada dentro de composição, e lê os `CompositionLocal` do ponto onde a fábrica é **chamada**, não de onde o modifier é aplicado.

**Follow-ups prováveis:**
- *Por que não um composable-invólucro (`Box` com o comportamento) em vez de um modifier?* → o modifier não adiciona um nó de layout e compõe com qualquer elemento; o invólucro é melhor quando há conteúdo filho (slots) ou estrutura.
- *Como nomear?* → verbo/substantivo curto, como os da biblioteca; e o modifier sempre devolve `this.then(…)` para não descartar a cadeia recebida.

**O que diferencia uma resposta staff:** dizer qual forma é permitida onde (telas: só encadeamento; design system: `Modifier.Node`) e por quê.

🛠️ Exemplo: `emphasisedPane` em [`CustomModifiersExample.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/custommodifier/presentation/component/CustomModifiersExample.kt) (Home → Modifiers → Custom modifier); `Modifier.circle` em [`NeonBorderIndication.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/neonindication/presentation/component/NeonBorderIndication.kt) (Home → Laboratório → Neon indication); [`ModifierExtension.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/core/common/ModifierExtension.kt).

---

### 2. [Sênior] O `emphasisedPane` usa `composed { }`, e a própria tela recomenda "use `composed`". Essa recomendação ainda vale?

**Resposta curta:** não. `composed` foi a forma original de dar estado a um modifier, mas a documentação oficial hoje a desaconselha por desempenho e recomenda `Modifier.Node`. O texto da tela do exemplo está desatualizado.

**Explicação aprofundada:** o bloco de `composed` é um composable que roda para **cada** elemento que usa o modifier, no momento em que a cadeia é "materializada". Custos: cada uso cria um grupo na composição e executa os `remember` de dentro; o modifier resultante não pode ser comparado com o anterior (o lambda é opaco), então o Compose não consegue descobrir barato que "nada mudou"; e funções composable que devolvem valor não podem ser puladas. Com `Modifier.Node`, o elemento é um objeto comparável e o nó persiste entre recomposições. No `emphasisedPane`, o que realmente precisa da composição é pouco: `MaterialTheme.colorScheme` e `MaterialTheme.shapes`. O `remember { MutableInteractionSource() }` nem é necessário: `clickable` aceita `interactionSource = null` e cria a fonte quando precisa; e `ripple(…)` do Material 3 é uma função comum, não composable.

**Follow-ups prováveis:**
- *Qual a migração mais barata?* → transformar em fábrica `@Composable` (lê o tema e devolve a cadeia). Tira o `composed` sem escrever um nó.
- *E a migração completa?* → um nó que lê os valores do tema por `CompositionLocal` (pergunta 14).
- *`debugInspectorInfo` serve para quê?* → dá nome e propriedades ao modifier no Layout Inspector; só é avaliado quando a inspeção está ligada.

**O que diferencia uma resposta staff:** não mandar reescrever tudo: priorizar a migração dos `composed` usados em listas e componentes base, onde o custo se multiplica, e medir antes e depois.

🛠️ Exemplo: `emphasisedPane` em [`CustomModifiersExample.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/custommodifier/presentation/component/CustomModifiersExample.kt) (Home → Modifiers → Custom modifier).

---

### 3. [Sênior] Quais são as três peças de um modifier feito com `Modifier.Node` e o que cada uma faz?

**Resposta curta:** (1) a função de extensão (`Modifier.circle(color)`), que é a API pública; (2) o `ModifierNodeElement` (`CircleElement`), um objeto leve e imutável com a configuração, recriado a cada recomposição; (3) o `Modifier.Node` (`CircleNode`), o objeto de vida longa que guarda estado e faz o trabalho. O elemento cria o nó uma vez (`create()`) e depois só o atualiza (`update(node)`).

**Explicação aprofundada:** a cada recomposição o Compose compara a cadeia nova de elementos com a anterior. Elemento do mesmo tipo e **igual** (`equals`): nada acontece. Mesmo tipo e diferente: `update()` no nó existente. Tipo diferente ou posição nova: o nó antigo é descartado e outro é criado. O que o nó sabe fazer vem das interfaces que ele implementa: `DrawModifierNode` (desenhar), `LayoutModifierNode` (medir e posicionar), `PointerInputModifierNode`, `SemanticsModifierNode`, entre outras. O arquivo do Laboratório explica o ciclo em comentários; uma correção a esses comentários: `drawBehind` não é "API antiga" como `composed`. Ele já é implementado com `Modifier.Node` por dentro; o custo dele é outro (um lambda novo a cada recomposição faz o elemento ser considerado diferente).

**Follow-ups prováveis:**
- *Por que `color` é `var` no nó?* → porque `update()` troca o valor no nó existente em vez de criar outro.
- *O nome do arquivo ajuda?* → não: [`NeonBorderIndication.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/neonindication/presentation/component/NeonBorderIndication.kt) do Laboratório contém `CircleNode`/`CircleElement`, e a indicação neon de verdade está no tópico Indication. Vale renomear.

**O que diferencia uma resposta staff:** explicar o ganho pelo mecanismo (comparação barata de elementos, nó persistente, invalidação por fase) e não pela frase "é mais performático".

🛠️ Exemplo: `DrawModifierNodeSample` em [`NeonBorderIndication.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/neonindication/presentation/component/NeonBorderIndication.kt) (Home → Laboratório → Neon indication).

---

### 4. [Sênior] Por que o `ModifierNodeElement` precisa implementar `equals` e `hashCode`? O que acontece se um dos campos for um lambda?

**Resposta curta:** porque é com `equals` que o Compose decide se chama `update()`. `data class` gera os dois a partir dos campos. Um lambda só é igual a si mesmo (comparação por referência): se quem chama cria um lambda novo a cada recomposição, o elemento é sempre "diferente" e `update()` roda sempre.

**Explicação aprofundada:** `CircleElement(val color: Color)` é o caso bom: `Color` compara por valor. No Laboratório, `MultiColorSonarIndication` é uma `data class` com `pressureProvider: () -> Float` e `colorPalette: List<Color>`. Como é uma fábrica de indicação, o efeito é pior do que um `update()` a mais: se a fábrica mudar, o `clickable` troca o nó da indicação. O exemplo se protege guardando a fábrica em `remember(colorPalette)`. Para elementos com lambda, o padrão da própria biblioteca é: comparar o lambda por referência, aceitar o `update()`, e fazer dele uma operação barata (só trocar a referência guardada no nó, sem reiniciar nada).

**Follow-ups prováveis:**
- *E se `update()` reinicia uma coroutine?* → aí um lambda instável reinicia o trabalho a cada recomposição. Guarde o lambda num campo e leia o valor atual na hora de usar.
- *`hashCode` é usado para quê?* → coerência com `equals`; não implemente um sem o outro.

**O que diferencia uma resposta staff:** conectar com estabilidade de parâmetros: um modifier com lambda instável num item de lista é um custo que só aparece medindo, e a API do componente deve dificultar esse uso.

🛠️ Exemplo: `CircleElement` em [`NeonBorderIndication.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/neonindication/presentation/component/NeonBorderIndication.kt) (Home → Laboratório → Neon indication) e `MultiColorSonarIndication` em [`MultiColorSonarIndication.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/sonarindication/presentation/component/MultiColorSonarIndication.kt) (Home → Laboratório → Sonar indication).

---

### 5. [Staff] Em `CircleElement.update`, o código só faz `node.color = color`. Quem manda redesenhar? Quando você controlaria isso na mão?

**Resposta curta:** o próprio Compose. Todo `Modifier.Node` tem a propriedade `shouldAutoInvalidate`, que por padrão é `true`: depois de `update()`, o nó é invalidado automaticamente nas fases correspondentes às interfaces que implementa (desenho, para um `DrawModifierNode`). Para controlar na mão, sobrescreva `shouldAutoInvalidate` para `false` e chame `invalidateDraw()`, `invalidateMeasurement()` etc. só quando o que mudou exige.

**Explicação aprofundada:** a invalidação automática é correta e simples, mas pode ser larga demais. Um nó que implementa layout **e** desenho, com dez propriedades, é remedido e redesenhado quando qualquer uma muda, mesmo que só a cor tenha mudado. Com controle manual, `update()` compara campo a campo e invalida só a fase afetada. Há um terceiro caminho, que não passa por `update()`: receber o valor como lambda ou `State` e lê-lo dentro de `draw()`. A leitura é observada, e a mudança invalida só o desenho, sem recomposição nem `update()` (pergunta 10).

**Follow-ups prováveis:**
- *Risco do controle manual?* → esquecer uma invalidação: o nó fica com o valor novo e o desenho antigo. Precisa de teste por propriedade.
- *E estado lido fora de `draw`/`measure` (em `onAttach`, por exemplo)?* → não é observado sozinho; use `ObserverModifierNode` com `observeReads { }` e reaja em `onObservedReadsChanged()`.

**O que diferencia uma resposta staff:** só propor invalidação manual com evidência (um componente base muito usado, medição mostrando remedição desnecessária), porque ela troca simplicidade por um tipo de bug silencioso.

🛠️ Exemplo: `CircleElement` em [`NeonBorderIndication.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/neonindication/presentation/component/NeonBorderIndication.kt) (Home → Laboratório → Neon indication).

---

### 6. [Sênior] O `CircleNode.draw()` desenha o círculo e não chama `drawContent()`. O que acontece com o conteúdo do `Box`?

**Resposta curta:** não é desenhado. Num `DrawModifierNode`, o nó recebe a responsabilidade de desenhar tudo o que vem depois dele na cadeia e os filhos; `drawContent()` é a chamada que passa a vez adiante. Sem ela, o conteúdo continua medido, posicionado e tocável, mas invisível.

**Explicação aprofundada:** a posição de `drawContent()` define a ordem das camadas: desenhar e depois chamar `drawContent()` põe o desenho **atrás** do conteúdo (é o que `drawBehind` faz); chamar primeiro e desenhar depois põe **por cima** (é o que as indicações do app fazem: `NeonBorderNode`, `SonarNode`). No exemplo do Laboratório o `Box` está vazio, então nada some na tela; o comentário do arquivo avisa do comportamento, mas diz que o conteúdo "ficaria por baixo", quando na verdade ele não é desenhado. Outro detalhe do mesmo arquivo: em `inspectableProperties`, `name = "color"` deveria ser o nome do modifier (`"circle"`); `name` identifica o modifier no Layout Inspector, e as propriedades vão em `properties[…]`.

**Follow-ups prováveis:**
- *Posso chamar `drawContent()` duas vezes?* → pode: o conteúdo é desenhado duas vezes (útil para efeitos como reflexo), com o custo correspondente.
- *Posso transformar o conteúdo?* → sim: `scale(0.9f) { this@draw.drawContent() }`, `clipPath`, `translate`. É assim que uma indicação consegue "encolher" o componente.

**O que diferencia uma resposta staff:** lembrar que conteúdo invisível continua na árvore de semântica: o leitor de tela anuncia algo que ninguém vê.

🛠️ Exemplo: `DrawModifierNodeSample` em [`NeonBorderIndication.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/neonindication/presentation/component/NeonBorderIndication.kt) (Home → Laboratório → Neon indication).

---

### 7. [Sênior] O que é uma `Indication` e como ela se relaciona com o `InteractionSource`?

**Resposta curta:** `InteractionSource` é o fluxo de eventos de interação de um componente (pressionou, soltou, ganhou foco, ponteiro em cima). `Indication` é quem transforma esses eventos em desenho. O `clickable` emite as interações e aplica a indicação; os dois são independentes, então dá para trocar o visual sem tocar no comportamento. O ripple do Material é uma `Indication`.

**Explicação aprofundada:** a API atual é `IndicationNodeFactory`, com um método: `create(interactionSource): DelegatableNode`. O nó devolvido é anexado ao componente e fica responsável por coletar as interações e desenhar. A API anterior (`Indication.rememberUpdatedInstance`, com `IndicationInstance`) era composable, rodava na composição de cada componente clicável e está depreciada. Com a fábrica de nós, o `clickable` pode até adiar a criação do nó para a primeira interação. No `CustomIndicatorScreen`, `NeonBorderIndication` cria um `NeonBorderNode`, que anima um progresso de 0 a 1 ao pressionar e desenha uma borda e uma película por cima do conteúdo.

**Follow-ups prováveis:**
- *De onde vem a indicação quando não passo nenhuma?* → de `LocalIndication`. O `MaterialTheme` fornece o ripple ali.
- *Preciso criar o `MutableInteractionSource` para usar uma indicação própria?* → não: `clickable(interactionSource = null, indication = minhaIndication)` funciona; o exemplo cria um sem necessidade.

**O que diferencia uma resposta staff:** ver a dupla `InteractionSource` + `Indication` como ponto de extensão do design system: a identidade visual de "tocar" definida em um lugar, aplicada a todo componente interativo.

🛠️ Exemplo: `CustomIndicatorScreen` em [`IndicationNodeFactory.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/indication/presentation/component/IndicationNodeFactory.kt) (Home → Modifiers → Indication).

---

### 8. [Sênior] Por que `NeonBorderIndication` é uma `data class` e por que a tela a guarda em `remember`?

**Resposta curta:** `IndicationNodeFactory` exige `equals` e `hashCode`: o `clickable` compara a fábrica nova com a anterior e, se forem diferentes, descarta o nó da indicação e cria outro (perdendo uma animação em andamento). `data class` com campos de valor (`Color`, `Float`) resolve a comparação. O `remember` evita criar um objeto a cada recomposição; com `equals` correto ele é economia de alocação, não requisito.

**Explicação aprofundada:** onde o `remember` vira requisito: `MultiColorSonarIndication` (Laboratório) tem um campo lambda, `pressureProvider`. Lambdas comparam por referência, então duas fábricas criadas em recomposições diferentes nunca são iguais. Sem o `remember(colorPalette)` do exemplo, cada recomposição da tela trocaria o nó da indicação. E a tela recompõe com frequência: `liveInputStrength` é escrito a cada evento de ponteiro. O exemplo escapa porque o estado só é lido dentro do lambda `{ liveInputStrength }`, chamado pelo nó fora da composição. É uma construção frágil: basta alguém mostrar a pressão num `Text` para a tela recompor a cada evento.

**Follow-ups prováveis:**
- *`object` em vez de `data class`?* → ótimo para indicação sem parâmetros: igualdade por identidade e zero alocação.
- *A paleta padrão está duplicada na fábrica e na tela.* → sim; um valor padrão único evitaria divergência.

**O que diferencia uma resposta staff:** desenhar a fábrica para que o uso ingênuo seja seguro: parâmetros de valor, sem lambdas; se um valor dinâmico for necessário, recebê-lo por um objeto estável.

🛠️ Exemplo: `NeonBorderIndication` em [`IndicationNodeFactory.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/indication/presentation/component/IndicationNodeFactory.kt) (Home → Modifiers → Indication) e `MultiColorSonarScreen` em [`MultiColorSonarIndication.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/sonarindication/presentation/component/MultiColorSonarIndication.kt) (Home → Laboratório → Sonar indication).

---

### 9. [Sênior] No `NeonBorderNode`, a coleta de interações é lançada em `onAttach()` com `coroutineScope.launch`. Por que ali, e quem cancela?

**Resposta curta:** `onAttach()` é chamado quando o nó entra na árvore de UI; a partir daí `coroutineScope` está disponível. Esse escopo pertence ao nó e é cancelado quando ele é desanexado (`onDetach()`), então a coleta termina sozinha quando o componente sai da tela. Não é preciso guardar o `Job` nem cancelar na mão.

**Explicação aprofundada:** é o equivalente, para nós, do `LaunchedEffect` na composição. Usar `coroutineScope` antes do `onAttach` (no construtor ou em `init`) é erro: o nó ainda não está anexado. Dois cuidados: estado que deve sumir junto com o nó precisa ser reiniciado em `onDetach()`, porque o mesmo objeto de nó pode ser anexado de novo; e em listas com reaproveitamento de itens existe `onReset()`, chamado quando o nó é reutilizado para outro conteúdo, para devolver o nó ao estado inicial. O `NeonBorderNode` não trata nenhum dos dois: um nó reaproveitado no meio de uma animação começaria com o progresso da anterior.

**Follow-ups prováveis:**
- *Posso lançar a coroutine em `update()`?* → pode, mas cada `update()` lançaria outra; guarde o `Job` e cancele o anterior, ou estruture para que `onAttach` baste.
- *Em que thread roda?* → no contexto da composição (thread principal, com o relógio de quadros que as animações usam).

**O que diferencia uma resposta staff:** conhecer o ciclo completo (anexar, atualizar, reiniciar, desanexar) e saber que os bugs de reaproveitamento só aparecem em listas longas, então precisam de teste dedicado.

🛠️ Exemplo: `NeonBorderNode` em [`IndicationNodeFactory.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/indication/presentation/component/IndicationNodeFactory.kt) (Home → Modifiers → Indication).

---

### 10. [Sênior] O `NeonBorderNode` anima com um `Animatable` guardado no nó e lê `animatedProgress.value` dentro de `draw()`. Quantas recomposições a animação causa?

**Resposta curta:** nenhuma. O valor do `Animatable` é um estado observável; como ele é lido dentro de `draw()`, o Compose registra que **o desenho** daquele nó depende dele. Cada quadro da animação invalida só a fase de desenho. A composição e o layout não são refeitos.

**Explicação aprofundada:** é a regra geral das fases aplicada a um nó: um estado lido numa fase invalida aquela fase e as seguintes. Compare com o `CustomScaleClickableBox` (categoria Gestures), que faz o mesmo efeito de pressionar com `animateFloatAsState` + `Modifier.scale(valor)`: lá o valor é lido no corpo do composable e cada quadro recompõe. O `Animatable` dentro do nó também resolve a interrupção: uma nova chamada a `animateTo` cancela a anterior e parte do valor atual. Nos nós de sonar do Laboratório há variáveis comuns (`tapOffset`, `capturedPressure`) lidas em `draw()`: elas não são observáveis e só "funcionam" porque mudam junto com o `Animatable`, que provoca o redesenho.

**Follow-ups prováveis:**
- *E se eu precisar redesenhar por causa de uma variável comum?* → chame `invalidateDraw()` depois de alterá-la, ou torne-a um estado (`mutableStateOf`).
- *Desenhar a cada quadro custa?* → custa o desenho; por isso `draw()` deve evitar alocação (criar `Stroke`, `Path`, listas) a cada chamada. O `NeonBorderNode` cria `CornerRadius` e `Stroke` em toda chamada; dá para guardá-los em campos.

**O que diferencia uma resposta staff:** separar os três custos (recomposição, layout, desenho) e dizer qual medir com qual ferramenta, em vez de tratar "sem recomposição" como sinônimo de "de graça".

🛠️ Exemplo: `NeonBorderNode` em [`IndicationNodeFactory.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/indication/presentation/component/IndicationNodeFactory.kt) (Home → Modifiers → Indication).

---

### 11. [Sênior] `NeonBorderNode` e `SonarNode` usam `collectLatest` para ouvir as interações; `MultiColorScreenSonarNode` usa `collect`. Que diferença isso faz?

**Resposta curta:** com `collectLatest`, a chegada de uma interação nova cancela o tratamento da anterior: o `Release` interrompe a animação iniciada no `Press`. Com `collect`, as interações são tratadas em fila: enquanto o bloco do `Press` está suspenso dentro de `animateTo` (800 ms), o `Release` espera. No `MultiColorScreenSonarNode`, isso torna inalcançável o trecho "se soltou antes do fim, complete em 300 ms": quando o `Release` é finalmente tratado, o progresso já é 1.

**Explicação aprofundada:** é um defeito real do exemplo: o comentário descreve um comportamento que o código não tem. Toques rápidos em sequência também ficam enfileirados, cada um esperando o sonar anterior terminar. (Outras divergências no mesmo arquivo: o comentário fala em tween de 1000 ms e o código usa 800; a descrição diz "a partir do centro do componente" e "tela inteira", mas o código usa a posição do toque e calcula o raio pelo tamanho do próprio componente.) O `collectLatest` do `NeonBorderNode` tem o efeito oposto, que também merece atenção: num toque muito rápido o `Release` cancela o aparecimento quase no início, e a borda mal é vista. O ripple do Material trata esse caso garantindo que a entrada seja percebida antes de sair.

**Follow-ups prováveis:**
- *Como garantir uma duração mínima visível?* → não cancelar a entrada: no `Release`, lançar uma coroutine que espera a entrada terminar (ou um tempo mínimo) e só então anima a saída.
- *E vários toques ao mesmo tempo?* → o `Release` carrega a referência ao `Press` que encerra; uma indicação robusta mantém um conjunto de pressionamentos ativos em vez de um booleano.

**O que diferencia uma resposta staff:** ler o código de coroutine pelo comportamento no tempo (o que está suspenso, o que está na fila, o que é cancelado) e pedir um teste com relógio controlado que fixe o comportamento do toque rápido.

🛠️ Exemplo: `NeonBorderNode` em [`IndicationNodeFactory.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/indication/presentation/component/IndicationNodeFactory.kt) (Home → Modifiers → Indication); `SonarNode` em [`SonarIndication.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/sonarindication/presentation/component/SonarIndication.kt) e `MultiColorScreenSonarNode` em [`MultiColorSonarIndication.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/sonarindication/presentation/component/MultiColorSonarIndication.kt) (Home → Laboratório → Sonar indication).

---

### 12. [Staff] Revise o `draw()` do `NeonBorderNode`: `CornerRadius(24f, 24f)`, `strokeWidthPx = 8f`, e o componente recortado com `RoundedCornerShape(12.dp)`. O que está errado?

**Resposta curta:** três coisas. (1) As medidas estão em pixels fixos, então a borda fica mais fina e o canto menos arredondado em telas de maior densidade. (2) O raio do desenho (24 px) não tem relação com a forma do componente (12 dp): só coincidem numa densidade específica. (3) Um traço (`Stroke`) é centrado na linha do contorno; desenhado no limite do componente, metade da espessura cai para fora e é cortada pelo `clip`.

**Explicação aprofundada:** dentro de `draw()` o nó tem acesso à densidade (o escopo de desenho é um `Density`), então `2.dp.toPx()` funciona; a fábrica deveria receber `Dp`, não pixels. Para a forma, a indicação deveria receber o mesmo `Shape` do componente e desenhar o contorno gerado por ele (`shape.createOutline(size, layoutDirection, density)`), o que cobre também formas que não são retângulo arredondado. Para o traço, basta recuar o retângulo em metade da espessura (`inset(strokeWidth / 2)`). Os sonares do Laboratório repetem o problema de pixels (`maxRadiusPx = 300f`, `Stroke(width = 4f)`); o `SonarNode` ainda declara `currentRadius` e `alpha` duas vezes em escopos aninhados, de modo que a variável interna esconde a externa, o que torna a leitura do terceiro efeito enganosa.

**Follow-ups prováveis:**
- *Como isso passa despercebido?* → o autor testa num aparelho só. Testes de captura de tela em duas densidades pegam.
- *A indicação deveria recortar a si mesma?* → depende do contrato: o ripple do Material tem a opção de ser limitado (`bounded`) ou não. O importante é a indicação não depender de um `clip` externo para ficar correta.

**O que diferencia uma resposta staff:** transformar os três achados em regra de API do design system: medidas em `Dp`, forma vinda do tema, e teste visual por densidade como requisito para componente base.

🛠️ Exemplo: `NeonBorderNode` em [`IndicationNodeFactory.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/indication/presentation/component/IndicationNodeFactory.kt) (Home → Modifiers → Indication).

---

### 13. [Staff] O `NeonBorderNode` só reage a `PressInteraction`. Qual é o problema para acessibilidade e para outros tipos de entrada?

**Resposta curta:** quem usa teclado, controle ou acionador externo navega por **foco**, e a indicação não desenha nada quando o componente recebe foco: a pessoa não sabe onde está. O mesmo vale para *hover* com mouse ou caneta. Substituir o ripple por uma indicação que só trata toque é uma regressão de acessibilidade.

**Explicação aprofundada:** o `InteractionSource` também emite `FocusInteraction.Focus`/`Unfocus`, `HoverInteraction.Enter`/`Exit` e `DragInteraction`. Uma indicação completa mantém o conjunto de interações ativas e decide o desenho por prioridade (o Material sobrepõe camadas de estado com opacidades diferentes para pressionado, foco, *hover* e arrasto). No `NeonBorderNode` bastaria tratar `Focus` como "borda acesa de forma permanente". Além disso, o exemplo deixa o `Box` clicável sem `role` e com o texto "Clique aqui": o leitor de tela anuncia que é clicável, mas não que é um botão.

**Follow-ups prováveis:**
- *Como testar foco sem teclado físico?* → em teste de UI, `requestFocus()` no nó (ou emitir `FocusInteraction.Focus` na fonte) e capturar a imagem.
- *E quem desativa animações no sistema?* → as animações do Compose respeitam a escala de duração do sistema; com a escala em zero, a borda aparece e some sem transição, o que é o comportamento desejado.

**O que diferencia uma resposta staff:** incluir os estados de foco e *hover* na definição de pronto de qualquer componente interativo, com revisão em tablet/ChromeOS com teclado, onde o problema aparece primeiro.

🛠️ Exemplo: `NeonBorderNode` em [`IndicationNodeFactory.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/indication/presentation/component/IndicationNodeFactory.kt) (Home → Modifiers → Indication).

---

### 14. [Staff] O `emphasisedPane` usa `composed` para ler `MaterialTheme`. Como um `Modifier.Node` lê valores do tema ou de outro `CompositionLocal`?

**Resposta curta:** o nó implementa `CompositionLocalConsumerModifierNode` e chama `currentValueOf(MeuLocal)`. O valor é lido no ponto da árvore onde o modifier está **aplicado**. Lido dentro de `draw()` ou `measure()`, a leitura é observada e o nó é invalidado quando o valor muda.

**Explicação aprofundada:** isso resolve a diferença sutil das fábricas `@Composable`, que leem o local onde a função é chamada (um modifier criado num lugar e aplicado em outro pega o tema errado). Para leituras fora de desenho e layout, combine com `ObserverModifierNode`: `observeReads { cor = currentValueOf(…) }` e reaja em `onObservedReadsChanged()`. Um limite prático: o nó precisa de acesso ao `CompositionLocal` em si. Num design system próprio, os locais do tema são seus e isso é simples; para valores de bibliotecas que não expõem o local publicamente, a saída é resolver o valor na borda (uma fábrica `@Composable` fina que lê o tema e passa valores comuns ao elemento) ou passar um provedor (`() -> Color`). É o desenho que o ripple do Material segue: a fábrica não é composable e a cor é resolvida depois, dentro do nó.

**Follow-ups prováveis:**
- *Posso chamar `currentValueOf` no construtor do nó?* → não: só com o nó anexado.
- *E densidade e direção do layout?* → `requireDensity()` e `requireLayoutDirection()` estão disponíveis para qualquer nó anexado, sem `CompositionLocal`.

**O que diferencia uma resposta staff:** escolher conscientemente entre "valor resolvido por quem chama" (API explícita, fácil de testar) e "nó lê do ambiente" (API curta, comportamento implícito) e documentar a escolha no design system.

🛠️ Exemplo: `emphasisedPane` em [`CustomModifiersExample.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/custommodifier/presentation/component/CustomModifiersExample.kt) (Home → Modifiers → Custom modifier) é o ponto de partida; a versão com nó ainda não existe no app.

---

### 15. [Staff] Você precisa de um modifier que desenha, trata ponteiro e publica semântica. Um nó só ou três modifiers encadeados?

**Resposta curta:** se as três partes compartilham estado e só fazem sentido juntas, um nó só: ou uma classe que implementa as várias interfaces (`DrawModifierNode`, `PointerInputModifierNode`, `SemanticsModifierNode`), ou um `DelegatingNode` que agrega nós menores com `delegate(…)`. Se são independentes, modifiers separados encadeados são mais simples e reutilizáveis.

**Explicação aprofundada:** `DelegatingNode` é composição de nós: o nó externo aparece uma vez na cadeia e repassa o trabalho aos delegados, que podem ser adicionados e removidos em tempo de execução (`delegate`/`undelegate`). É assim que o `clickable` da Foundation é montado, e é por isso que `IndicationNodeFactory.create` devolve um `DelegatableNode`: o `clickable` delega para o nó da indicação. Vantagens sobre encadear: um elemento só para comparar, estado compartilhado sem expor nada, e a ordem interna deixa de depender de quem usa. O custo é a complexidade de um componente maior.

**Follow-ups prováveis:**
- *Onde isso melhoraria o app?* → no `emphasisedPane`: recorte, fundo, clique e semântica são cinco modifiers encadeados cuja ordem está errada (pergunta 20). Como nó único, a ordem seria problema do componente, não de cada uso.
- *Delegar custa mais do que encadear?* → menos elementos na cadeia de cada componente; a diferença só importa em componentes usados em massa.

**O que diferencia uma resposta staff:** decidir pela fronteira de responsabilidade e pelo que precisa ser impossível de usar errado, não pela contagem de linhas.

🛠️ Exemplo: `NeonBorderNode` em [`IndicationNodeFactory.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/indication/presentation/component/IndicationNodeFactory.kt) (Home → Modifiers → Indication) é o nó que o `clickable` recebe por delegação. O app ainda não tem um `DelegatingNode` próprio.

---

### 16. [Sênior] Revise `Modifier.conditional(condition, ifTrue, ifFalse)` e as outras extensões de `ModifierExtension.kt`. O que você comentaria?

**Resposta curta:** (1) `conditional` muda a **estrutura** da cadeia quando a condição muda: os nós do ramo antigo são descartados e os do novo são criados, perdendo estado (uma animação, o estado de pressionado). (2) Várias funções estão marcadas `@Composable` sem chamar nada composable (`testTagAsResourceId`, `fillAdaptiveSize`, `fillAdaptiveWidth`), o que só restringe onde podem ser usadas. (3) Nenhuma está em uso fora do arquivo, exceto `safeDrawing()`.

**Explicação aprofundada:** para alternar aparência, é melhor manter a cadeia fixa e variar o **parâmetro** (`alpha`, cor, `enabled = false` no `clickable`) do que incluir e remover modifiers. `conditional` é aceitável para condições que não mudam durante a vida do componente. As funções de área segura (`safeDrawing()`, `safeBottomDrawing()`…) precisam mesmo ser `@Composable`, porque `WindowInsets.safeDrawing` é lido na composição; ainda assim, `Modifier.safeDrawing()` tem o mesmo nome da propriedade `WindowInsets.safeDrawing`, o que confunde, e a Foundation já oferece `Modifier.safeDrawingPadding()` para o caso completo. Em `testTagAsResourceId`, `testTagsAsResourceId = true` é uma propriedade que vale para a subárvore: o usual é ligá-la uma vez na raiz da tela, não em cada elemento.

**Follow-ups prováveis:**
- *`then(ifTrue(Modifier))` está correto?* → sim: o bloco recebe um `Modifier` vazio e o resultado é concatenado à cadeia atual, preservando o que veio antes.
- *Por que `@Composable` sem necessidade incomoda?* → impede o uso fora de composição (num `remember`, numa constante) e sugere ao leitor que há leitura de estado.

**O que diferencia uma resposta staff:** tratar um arquivo "Extensions" compartilhado como API pública: cada função precisa de dono, uso real e teste, ou deve sair.

🛠️ Exemplo: [`ModifierExtension.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/core/common/ModifierExtension.kt) (código de apoio em `core/common`; não aparece na galeria).

---

### 17. [Staff] Como funciona `Modifier.printable(graphicsLayer)`, usado para capturar um composable em imagem?

**Resposta curta:** o modifier intercepta o desenho do conteúdo, grava-o numa `GraphicsLayer` (`graphicsLayer.record { drawContent() }`) e em seguida desenha essa camada na tela (`drawLayer(graphicsLayer)`), para o composable continuar visível. Depois, quem tem a referência da camada chama `graphicsLayer.toImageBitmap()`, que é uma função suspensa, e obtém a imagem.

**Explicação aprofundada:** a camada vem de `rememberGraphicsLayer()` no composable. A ordem importa: só entra na captura o que vem **depois** de `printable` na cadeia e o conteúdo; um `background` antes dele fica de fora. Uma observação sobre a implementação: ela usa `drawWithCache { onDrawWithContent { … } }`, mas nada é criado no bloco de cache. `drawWithCache` existe para guardar objetos caros entre desenhos; aqui `drawWithContent { … }` faria o mesmo com menos cerimônia. Limites que aparecem em produção: a captura reflete o que foi desenhado no último quadro (conteúdo de lista que está fora da tela não foi composto nem desenhado), imagens grandes custam memória, e a conversão e a compressão para arquivo devem sair da thread principal.

**Follow-ups prováveis:**
- *Como capturar um conteúdo maior que a tela?* → medi-lo sem limite de altura (o comentário do arquivo sugere `wrapContentHeight(unbounded = true)`) ou compor o conteúdo num destino próprio para exportação.
- *E conteúdo sensível?* → a captura dentro do app ignora a proteção de tela do sistema (`FLAG_SECURE` vale para capturas externas); decidir o que pode ser exportado é regra de produto.

**O que diferencia uma resposta staff:** pensar no fluxo inteiro: memória em aparelho de entrada, tamanho máximo de imagem, cancelamento se o usuário sair, e o que é registrado sobre exportações de dado sensível.

🛠️ Exemplo: `printable` em [`ModifierExtension.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/core/common/ModifierExtension.kt) (sem uso no app ainda; um exemplo natural seria um card com botão "compartilhar como imagem").

---

### 18. [Staff] Como você testaria uma indicação e um modifier de desenho próprios?

**Resposta curta:** em três níveis. (1) Comportamento: num teste de UI, criar um `MutableInteractionSource`, emitir `PressInteraction.Press`/`Release` na mão e avançar o relógio de teste (`mainClock.autoAdvance = false`, `advanceTimeBy`) até pontos conhecidos da animação. (2) Visual: capturar a imagem do nó (`captureToImage()` ou uma biblioteca de teste de captura de tela) nesses pontos e comparar com a referência. (3) Contrato do elemento: testes simples de `equals` e de `update` do `ModifierNodeElement`.

**Explicação aprofundada:** emitir interações direto na fonte separa o teste do visual do teste do gesto: não depende de coordenadas nem de tempos de toque. Casos que valem um teste nos exemplos do app: toque rápido (o `Release` logo após o `Press`: a borda chega a aparecer? pergunta 11); a mesma captura em duas densidades (pergunta 12); foco (pergunta 13); `CircleElement(Blue) == CircleElement(Blue)` e a troca de cor refletida na imagem. As propriedades de inspeção também são testáveis, e um teste teria pegado o `name = "color"` do `CircleElement`. Hoje não há testes para esses arquivos.

**Follow-ups prováveis:**
- *Captura de tela na JVM ou no aparelho?* → na JVM (Robolectric com renderização nativa, ou ferramentas como Paparazzi/Roborazzi) para rodar em todo PR; no aparelho quando o efeito depende de GPU ou de versão do sistema.
- *Como evitar testes de imagem frágeis?* → congelar o relógio, fixar densidade, fonte e tema, e capturar o componente isolado, não a tela.

**O que diferencia uma resposta staff:** definir o que é contrato (estados, tempos, medidas em `Dp`) e portanto testado, e montar a infraestrutura de referência visual uma vez para todos os times.

🛠️ Exemplo: `CustomIndicatorScreen` em [`IndicationNodeFactory.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/indication/presentation/component/IndicationNodeFactory.kt) (Home → Modifiers → Indication) e `CircleElement` em [`NeonBorderIndication.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/neonindication/presentation/component/NeonBorderIndication.kt) (Home → Laboratório → Neon indication).

---

### 19. [Staff] Como você organizaria modifiers e indicações próprios num design system usado por 40 times?

**Resposta curta:** poucos modifiers públicos, com contrato claro, implementados com `Modifier.Node`; o visual de interação definido uma vez e distribuído por `LocalIndication` no tema; componentes prontos (card clicável, item de lista) em vez de receitas de encadeamento; e verificações automáticas para o que não deve ser feito nas telas.

**Explicação aprofundada:** pontos concretos. **API:** parâmetros em `Dp` e tipos do tema, nunca pixels nem lambdas instáveis; nós e elementos `private`/`internal`, só a extensão é pública (no app, `NeonBorderNode` é uma classe pública sem necessidade; os nós de sonar já são `private`). **Ordem:** quando a ordem importa (recorte, fundo, clique, espaçamento), ela fica dentro do componente, não na mão de quem usa. **Verificação:** regras de lint ou de arquitetura para `composed`, `indication = null` e `pointerInput` fora do design system. **Evolução:** modifier público é API binária; mudança de comportamento precisa de versão e nota de migração. **Medição:** componentes base com orçamento de recomposição e de tempo de quadro verificados em benchmark.

**Follow-ups prováveis:**
- *Como migrar 300 usos de `composed`?* → manter a assinatura pública e trocar a implementação por baixo; onde a assinatura precisa mudar, depreciar com `ReplaceWith` e migrar por módulo.
- *Como saber se os times estão usando?* → contagem de usos por módulo (análise estática) e das exceções às regras, acompanhadas ao longo do tempo.

**O que diferencia uma resposta staff:** falar de adoção e governança (quem aprova um modifier novo, como se deprecia, como se mede) tanto quanto de implementação.

🛠️ Exemplo: todos os da categoria; os contrastes mais úteis são `emphasisedPane` em [`CustomModifiersExample.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/custommodifier/presentation/component/CustomModifiersExample.kt) (receita frágil) e `NeonBorderIndication` em [`IndicationNodeFactory.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/indication/presentation/component/IndicationNodeFactory.kt) (ponto de extensão).

---

### 20. [Staff] Code review: o que está errado no `emphasisedPane`?

Trecho real do app:

```kotlin
fun Modifier.emphasisedPane(
    onClickLabel: String,
    accent: Color = Color.Unspecified,
    onClick: () -> Unit,
): Modifier = composed(
    inspectorInfo = debugInspectorInfo {
        name = "emphasisedPane"
        properties["accent"] = accent
    },
) {
    val interaction = remember { MutableInteractionSource() }
    val ripple = ripple(color = accent.takeUnless { it == Color.Unspecified } ?: MaterialTheme.colorScheme.primary)
    val paneColor = accent.takeUnless { it == Color.Unspecified }
        ?: MaterialTheme.colorScheme.secondaryContainer
    this
        .clip(MaterialTheme.shapes.medium)
        .background(color = paneColor.copy(alpha = 0.45f))
        .padding(12.dp)
        .semantics(mergeDescendants = true) {
            contentDescription = onClickLabel
            role = Role.Button
        }
        .clip(MaterialTheme.shapes.medium)
        .clickable(
            interactionSource = interaction,
            indication = ripple,
            onClickLabel = onClickLabel,
            onClick = onClick,
            role = Role.Button,
        )
}
```

**Problemas:**
1. **`clickable` depois de `padding`:** a faixa de 12 dp em volta do conteúdo é pintada como parte do painel, mas não responde ao toque, e o ripple cobre só a área interna. Um painel que parece um botão inteiro clica só no miolo.
2. **Dois `clip`:** o segundo existe para arredondar o ripple da área interna; é sintoma do problema 1. Com a ordem certa, um recorte basta (e cada recorte é uma camada gráfica a mais).
3. **Semântica duplicada e com o texto errado:** `onClickLabel` descreve a **ação** (o TalkBack o usa em "toque duas vezes para…"), mas aqui também vira `contentDescription`, que descreve o **conteúdo** e tende a tomar o lugar do texto visível na leitura. Além disso, `role` é declarado duas vezes e há dois nós que mesclam descendentes (`semantics(mergeDescendants = true)` e o próprio `clickable`, que já mescla).
4. **`composed`:** desaconselhado (pergunta 2). O `remember { MutableInteractionSource() }` é dispensável (`interactionSource = null`), e `ripple(…)` não é composable.
5. **Menores:** `accent.takeUnless { it == Color.Unspecified } ?: x` é `accent.takeOrElse { x }`; `inspectorInfo` omite `onClickLabel`; a cor do texto fica por conta de quem chama (os exemplos usam `onSecondaryContainer` mesmo quando `accent` muda o fundo, sem garantia de contraste).

**Versão corrigida** (fábrica `@Composable`; o passo seguinte seria um nó, pergunta 14):

```kotlin
@Composable
fun Modifier.emphasisedPane(
    onClickLabel: String,
    accent: Color = Color.Unspecified,
    onClick: () -> Unit,
): Modifier {
    val shape = MaterialTheme.shapes.medium
    val rippleColor = accent.takeOrElse { MaterialTheme.colorScheme.primary }
    val paneColor = accent.takeOrElse { MaterialTheme.colorScheme.secondaryContainer }
    return this
        .clip(shape)                                   // um recorte: vale para fundo, ripple e toque
        .background(paneColor.copy(alpha = 0.45f))
        .clickable(                                    // antes do padding: o painel inteiro clica
            interactionSource = null,
            indication = ripple(color = rippleColor),
            onClickLabel = onClickLabel,               // rótulo da ação; o conteúdo vem do texto filho
            role = Role.Button,
            onClick = onClick,
        )
        .padding(12.dp)
}
```

O `clickable` já mescla a semântica dos filhos, então o leitor de tela anuncia o texto do painel, "botão" e a ação com o rótulo. O que continua em aberto e deveria ser decidido no design system: a cor do conteúdo em função de `accent`, e se isso deveria ser um componente (`EmphasisedPane { … }`, que pode fornecer `LocalContentColor`) em vez de um modifier.

🛠️ Exemplo: `emphasisedPane` e `CustomModifiersExample` em [`CustomModifiersExample.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/custommodifier/presentation/component/CustomModifiersExample.kt) (Home → Modifiers → Custom modifier). Para ver o problema 1 no app: toque na borda do painel, perto do limite, e observe que não há ripple.

---

**Pergunta-síntese para treinar em voz alta:** *"O design pede trocar o ripple de todo o app por um efeito próprio da marca: borda que acende ao pressionar, anel de foco para teclado e leve escurecimento no hover, respeitando a forma de cada componente. São 40 times e centenas de telas. Como você implementa (fábrica, nó, onde ficam as animações, como lê tema e forma), como distribui sem que cada tela mude, o que acontece com quem usa `indication = null` ou `composed`, e que testes e medições garantem que não houve regressão de acessibilidade nem de desempenho?"*
