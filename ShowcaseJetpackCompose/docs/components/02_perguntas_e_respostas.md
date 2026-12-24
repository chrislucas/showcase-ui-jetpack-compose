# Components (Material 3) — Perguntas e respostas (sênior → staff)

> Leia o [`README.md`](README.md) da categoria antes: ele lista cada exemplo e o arquivo. Pratique no app (**Home → Components** → tópico): cada pergunta indica o exemplo que a demonstra.
> Etiquetas: **[Sênior]** domínio da API e das armadilhas · **[Staff]** design, escala (milhões de usuários), migração, observabilidade, influência na organização.
> Versões do projeto: Compose BOM 2026.11 (Material 3 1.5), Kotlin 2.4, Navigation 3. Não há números medidos neste documento: onde o texto diz "⚠️ no exemplo", é um defeito lido no código do app, bom material para treinar code review.

## Índice

| # | Pergunta | Nível | Exemplo |
|---|---|---|---|
| 1 | Onde mora o estado de um `Checkbox` ou `Switch`? | Sênior | `CheckboxExample`, `SwitchExample` |
| 2 | Linha "texto + checkbox": como fazer a linha inteira ser o controle? | Sênior | `CheckboxExample` |
| 3 | Como montar um grupo de `RadioButton` acessível? | Sênior | `RadioButtonExample` |
| 4 | `contentDescription` com o estado dentro do texto: qual o problema? | Staff | `SwitchExample`, `DividerExample` |
| 5 | `Slider`: `onValueChange` × `onValueChangeFinished` e `steps` | Sênior | `SliderExample` |
| 6 | Os quatro tipos de chip e quem guarda o `selected` | Sênior | `ChipsExample` |
| 7 | Cinco botões e três cards: como escolher? | Sênior | `ButtonsExample`, `CardsExample` |
| 8 | Por que `progress` é uma lambda? | Sênior | `ProgressIndicatorExample` |
| 9 | Tooltip plain × rich e o `TooltipState` | Sênior | `TooltipExample` |
| 10 | Carrossel: `LazyRow`, `HorizontalPager` ou o carousel do Material 3? | Sênior | `CarouselExample` |
| 11 | O `DatePicker` devolve o dia anterior. Por quê? | Sênior | `DatePickerExample` |
| 12 | Como fazer o "Cancelar" de um picker realmente cancelar? | Sênior | `DatePickerExample`, `TimePickerExample` |
| 13 | Diálogo aberto e o sistema mata o processo: o que volta? | Staff | `DialogExample`, `MenusExample` |
| 14 | `AlertDialog`: quem controla a visibilidade? | Sênior | `DialogExample` |
| 15 | Diálogo como estado local, estado do ViewModel ou destino de navegação? | Staff | `DialogExample` |
| 16 | `ModalBottomSheet`: por que `hide()` e depois tirar da composição? | Sênior | `ModalBottomSheetComponent`, `PartialBottomSheetComponent` |
| 17 | Formulário num bottom sheet, com teclado e em paisagem | Staff | anotações em `bottomsheet/` |
| 18 | O `DropdownMenu` abriu no lugar errado. Por quê? | Sênior | `MenusExample` |
| 19 | Menu de FAB expansível: stateless × stateful | Sênior | `ExpandableFabMenu`, `ExpandableFloatingMenu` |
| 20 | Vinte e cinco testes verdes que não testam nada | Staff | testes de `fabmenu/` |
| 21 | Modal × dismissible × permanent drawer | Sênior | `ModalDrawerControlBehavior` e outros |
| 22 | Navegação adaptativa: barra, rail ou drawer? | Staff | `ResponsiveApp` |
| 23 | Drawer ou barra inferior com Navigation 3: quem sabe o item selecionado? | Staff | anotações em `navigationdrawer/`, `bottomnavigation/`, `navigationrail/` |
| 24 | `stringResource`, `pluralStringResource` e `dimensionResource` | Sênior | `ResourcesExample` |
| 25 | Como o ViewModel entrega texto para a UI sem `Context`? | Staff | sem exemplo no app ainda |
| 26 | Design system em escala: embrulhar o Material 3 ou usar direto? | Staff | toda a categoria |
| 27 | Code review: formulário de entrega | Staff | combina 2, 4, 11, 12 e 13 |

---

### 1. [Sênior] Onde deve morar o estado de um `Checkbox` ou de um `Switch`?

**Resposta curta:** os componentes do Material 3 são controlados: recebem o valor (`checked`) e avisam a intenção de mudar (`onCheckedChange`), sem guardar nada. Quem guarda é o chamador. A regra é subir o estado (state hoisting) até o ponto mais baixo que precisa dele: `remember` se é só visual e descartável, `rememberSaveable` se precisa sobreviver a rotação e morte de processo, ViewModel se é dado de negócio.

**Explicação aprofundada:** em `CheckboxExample` e `SwitchExample` tudo é `remember { mutableStateOf(...) }`. Isso basta para demonstrar o componente, mas tem dois efeitos observáveis no app. Primeiro, girar o aparelho recria a Activity e zera a seleção. Segundo, os exemplos ficam dentro de um `HorizontalPager` (`core/ui/ExampleGallery.kt`): quando a página sai da janela do pager, ela é descartada e o `remember` vai junto; `rememberSaveable` sobreviveria, porque layouts lazy guardam o estado salvável de cada item. Experimente: marque o checkbox, deslize algumas páginas e volte. O único estado salvável da categoria está em `MenusExample` (`selectedIndex` com `rememberSaveable`).

**Follow-ups prováveis:**
- *Se eu passar `checked = true` fixo e um `onCheckedChange` que não muda nada?* → o controle não muda: ele só desenha o valor recebido. É o caso do `FilterChip(selected = true, onClick = { })` em `ChipsExample`.
- *`onCheckedChange = null` serve para quê?* → tira a interação do componente (ele vira só desenho). Usa-se quando o clique é tratado pelo pai (pergunta 2) ou em controles de leitura.
- *Preferência do usuário (ex.: notificações) fica onde?* → no ViewModel, vinda de um repositório (DataStore). O `Switch` mostra o valor do `StateFlow`; o clique vira um evento.

**O que diferencia uma resposta staff:** separar três perguntas que costumam vir misturadas: quem é o dono do valor, o que precisa sobreviver a quê (recomposição, rotação, morte de processo, fechar o app) e quem pode mudar o valor além do usuário (sincronização, política remota). Só depois escolher a API.

🛠️ Exemplo: `CheckboxExample` em [`CheckboxExample.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/checkbox/presentation/component/CheckboxExample.kt) e `SwitchExample` em [`SwitchExample.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/switchcomponent/presentation/component/SwitchExample.kt). No app: Home → Components → Checkbox / Switch.

---

### 2. [Sênior] Numa linha "texto + checkbox", como fazer a linha inteira ser o controle?

**Resposta curta:** coloque `Modifier.toggleable(value, role = Role.Checkbox, onValueChange)` na `Row` e passe `onCheckedChange = null` ao `Checkbox`. A linha vira um único nó: alvo de toque grande, um foco só no leitor de tela, com papel, estado e ação de clique.

**Explicação aprofundada:** ⚠️ no exemplo, a primeira linha de `CheckboxExample` faz o contrário. A `Row` recebe `semantics(mergeDescendants = true)` com um `contentDescription` escrito à mão, e os filhos recebem `clearAndSetSemantics { }`. Esse modifier apaga toda a semântica do `Checkbox`: papel, estado marcado/desmarcado e a ação de clique. Sobra uma linha que o TalkBack lê como texto puro; serviços que procuram controles (Switch Access, Voice Access) não encontram nenhum. Além disso, tocar no texto não marca nada: só o quadrado responde. Com `toggleable` na linha, o próprio framework expõe o estado, e a descrição manual some.

```kotlin
Row(
  Modifier
    .fillMaxWidth()
    .toggleable(value = newsletter, role = Role.Checkbox, onValueChange = { newsletter = it })
    .padding(horizontal = 16.dp, vertical = 12.dp),
  verticalAlignment = Alignment.CenterVertically,
) {
  Checkbox(checked = newsletter, onCheckedChange = null)
  Text("Receber atualizações", Modifier.padding(start = 16.dp))
}
```

**Follow-ups prováveis:**
- *Por que `onCheckedChange = null`?* → com dois cliques (linha e checkbox) haveria dois nós focáveis para a mesma ação. Com `null`, o `Checkbox` também deixa de reservar o alvo mínimo de 48 dp, então o espaçamento passa a ser responsabilidade da linha.
- *Como testar?* → `onNodeWithText("Receber atualizações").assertIsToggleable().assertIsOff().performClick().assertIsOn()`. No código atual do exemplo, `assertIsToggleable()` falharia: é um bom teste de regressão.

**O que diferencia uma resposta staff:** transformar o padrão em componente do design system (`LabeledCheckbox`, `SwitchRow`) para que ninguém precise lembrar da combinação, e proteger com o teste acima.

🛠️ Exemplo: `CheckboxExample` em [`CheckboxExample.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/checkbox/presentation/component/CheckboxExample.kt). No app: Home → Components → Checkbox.

---

### 3. [Sênior] Como montar um grupo de `RadioButton` acessível?

**Resposta curta:** `Modifier.selectableGroup()` no contêiner, `Modifier.selectable(selected, role = Role.RadioButton, onClick)` em cada linha e `RadioButton(selected, onClick = null)` dentro. O grupo informa que só uma opção vale por vez; a linha é o alvo de toque; o botão é só desenho.

**Explicação aprofundada:** `RadioButtonExample` usa exatamente essa estrutura, e é o exemplo de seleção mais correto da categoria. O que sobra nele é ruído: a linha ganha um `contentDescription` com "Opção 1 de 3. Selecionada." (o estado de seleção já vem de `selectable`, e a posição no grupo é informação que o `selectableGroup` dá ao serviço de acessibilidade, então o usuário tende a ouvir duas vezes); os filhos têm `clearAndSetSemantics { }` sem necessidade, porque `selectable` já mescla os descendentes; e o título usa `contentDescription = "Título: …"` quando o certo é marcar como cabeçalho com `semantics { heading() }`, que permite navegar por títulos.

**Follow-ups prováveis:**
- *`selectable` × `toggleable`?* → `selectable` é "um entre vários" (rádio, aba, item de menu); `toggleable` é liga/desliga independente (checkbox, switch).
- *Guardar índice ou valor?* → valor (um id ou enum). Índice quebra se a lista mudar de ordem; no exemplo é `mutableIntStateOf(0)` porque a lista é fixa.
- *E `SegmentedButton`?* → mesma semântica para 2 a 5 opções curtas lado a lado; rádio serve para listas verticais.

**O que diferencia uma resposta staff:** saber conferir o que o leitor de tela realmente recebe (Layout Inspector na árvore de semântica, ou `printToLog` num teste) em vez de escrever descrições "por garantia".

🛠️ Exemplo: `RadioButtonExample` em [`RadioButtonExample.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/radiobutton/presentation/component/RadioButtonExample.kt). No app: Home → Components → Radio button.

---

### 4. [Staff] Um PR enche a tela de `contentDescription` com o estado dentro do texto ("Interruptor ligado"). Você aprova?

**Resposta curta:** não. O componente do Material 3 já publica papel e estado; a descrição manual duplica a fala, congela o idioma num texto fixo e, quando troca o rótulo visível, quebra o controle por voz. `contentDescription` é para o que não tem texto (ícones, imagens). Para o resto, use as propriedades certas: `stateDescription`, `heading()`, `liveRegion`, `role`.

**Explicação aprofundada:** a categoria inteira tem esse padrão, o que a torna um bom estudo de caso:
- **Fala duplicada.** Em `SwitchExample`, o segundo `Switch` tem `contentDescription = "Ligado."` e o próprio componente já anuncia o estado.
- **Dois focos para uma informação.** Na primeira linha de `SwitchExample`, a `Row` tem `semantics(mergeDescendants = true)`, mas o `Switch` de dentro continua sendo um nó próprio (ele mesmo mescla descendentes, então não é absorvido pelo pai): o TalkBack para na linha e depois no interruptor.
- **Rótulo falado diferente do visível.** Em `DialogExample`, o botão mostra "OK" e fala "Dispensar diálogo"; o título mostra "Apagar?" e fala "Confirmar exclusão irreversível". Quem usa Voice Access diz o que vê. A regra de acessibilidade é que o nome acessível contenha o texto visível (WCAG 2.5.3, "Label in Name").
- **Elemento decorativo anunciado.** Em `DividerExample`, as linhas divisórias têm descrição ("Linha divisória horizontal"): cada uma vira uma parada inútil no leitor de tela.
- **Instrução de gesto na descrição.** Em `CarouselExample`: "Deslize com dois dedos ou use barras". O serviço de acessibilidade já explica como rolar.
- **Texto fixo no código.** As frases estão no Kotlin, algumas em português de Portugal ("activadas", "Controlo", "ecrã") dentro de um app em português do Brasil. Texto falado é texto de produto: vai para `strings.xml` e passa por tradução.

**Follow-ups prováveis:**
- *Quando escrever estado à mão?* → quando o padrão não comunica o sentido: `stateDescription = "Silenciado"` num switch de som é melhor que "desligado".
- *Como achar isso em escala?* → Accessibility Scanner e TalkBack manual nas telas críticas; em teste, asserções de semântica (`assertIsToggleable`, `assertIsSelected`, `assertContentDescriptionEquals`) e as checagens automáticas do artefato `ui-test-junit4-accessibility` em teste instrumentado.

**O que diferencia uma resposta staff:** tratar como problema de sistema, não de PR: os componentes do design system já saem com a semântica certa, existe uma regra de revisão curta ("descrição só onde não há texto"), e a métrica é cobertura de telas auditadas, não quantidade de `contentDescription`.

🛠️ Exemplo: `SwitchExample` em [`SwitchExample.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/switchcomponent/presentation/component/SwitchExample.kt) e `DividerExample` em [`DividerExample.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/divider/presentation/component/DividerExample.kt). No app: Home → Components → Switch / Divider.

---

### 5. [Sênior] No `Slider`, qual a diferença entre `onValueChange` e `onValueChangeFinished`? E o que `steps` conta?

**Resposta curta:** `onValueChange` dispara a cada movimento do polegar; `onValueChangeFinished` dispara uma vez, quando o usuário solta. O primeiro atualiza o estado de UI; o segundo é o ponto de gravar, chamar rede ou registrar analytics. `steps` é o número de paradas **entre** as pontas: `steps = 9` em `0f..1f` dá 11 valores (0%, 10%, … 100%).

**Explicação aprofundada:** `SliderExample` só usa `onValueChange`, o que é suficiente para estado local. O erro comum em produção é mandar cada valor intermediário para o ViewModel e de lá para o repositório. Outros detalhes do exemplo: o rótulo usa `(value * 100).toInt()`, que trunca (um valor como 0,29999 vira 29%); `roundToInt()` é o correto. E o `contentDescription` com "Valor N por cento" repete o que o `Slider` já publica: ele expõe o intervalo e o valor atual como informação de progresso e aceita a ação de definir valor, que é o que o leitor de tela usa.

**Follow-ups prováveis:**
- *`RangeSlider` guarda o quê?* → um `ClosedFloatingPointRange<Float>`; no exemplo, `mutableStateOf(0.2f..0.8f)`.
- *Como testar sem arrastar?* → `performSemanticsAction(SemanticsActions.SetProgress) { it(0.5f) }` e conferir o estado.
- *Existe versão com state holder?* → sim, há sobrecargas que recebem `SliderState`/`RangeSliderState`, úteis para personalizar `thumb` e `track`.

**O que diferencia uma resposta staff:** pensar no que o valor aciona. Brilho pode aplicar a cada movimento; limite de gasto, só no fim, com confirmação e possibilidade de desfazer.

🛠️ Exemplo: `SliderExample` em [`SliderExample.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/slider/presentation/component/SliderExample.kt). No app: Home → Components → Slider.

---

### 6. [Sênior] Quais são os tipos de chip do Material 3 e quem guarda o `selected`?

**Resposta curta:** `AssistChip` (atalho para uma ação), `FilterChip` (liga/desliga um filtro), `InputChip` (representa algo que o usuário inseriu, como um contato, e costuma ter remover) e `SuggestionChip` (sugestão gerada, como resposta rápida). Só `FilterChip` e `InputChip` têm `selected`, e o valor é do chamador.

**Explicação aprofundada:** `ChipsExample` mostra os quatro, mas estáticos: `FilterChip(selected = true, onClick = { })` nunca desmarca (pergunta 1) e o `InputChip` não tem ícone de remover. Num filtro real, o estado é um conjunto de ids selecionados (`Set<FilterId>`) no ViewModel, porque muda o resultado de uma busca; o chip só reflete `id in selecionados`. O exemplo acerta num detalhe: `leadingIcon` com `Modifier.size(AssistChipDefaults.IconSize)` e `contentDescription = null`, já que o texto do chip descreve a ação.

**Follow-ups prováveis:**
- *Muitos chips numa linha?* → `LazyRow` para rolagem horizontal ou `FlowRow` para quebrar em linhas; decida pelo número de filtros e pela importância de ver todos.
- *Chip × botão?* → chip é contextual e aparece em conjunto; botão é a ação da tela.

**O que diferencia uma resposta staff:** discutir o contrato com o backend (filtros vêm do servidor? a seleção entra na URL/deep link?) e como restaurar a seleção ao voltar para a tela.

🛠️ Exemplo: `ChipsExample` em [`ChipsExample.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/chip/presentation/component/ChipsExample.kt). No app: Home → Components → Chip.

---

### 7. [Sênior] O Material 3 tem cinco botões e três cards. Como você escolhe?

**Resposta curta:** por ênfase. `Button` (preenchido) para a ação principal da tela, uma só; `FilledTonalButton` para ações secundárias importantes; `ElevatedButton` quando precisa destacar sobre um fundo colorido; `OutlinedButton` para alternativas; `TextButton` para o menos importante (diálogos, "cancelar"). Nos cards: `Card` (preenchido), `ElevatedCard` (sombra) e `OutlinedCard` (borda) mudam só a separação visual do fundo.

**Explicação aprofundada:** `ButtonsExample` e `CardsExample` são catálogos visuais. O que um entrevistador explora a partir deles:
- **Card clicável.** Existe uma sobrecarga `Card(onClick = …)`. Ela cuida de ripple recortado na forma, papel e foco. `Card(Modifier.clickable { })` deixa o ripple fora da forma.
- **Slots.** O conteúdo do botão é um `RowScope`: ícone + texto é só colocar os dois.
- **Alvo de toque.** Os componentes interativos do Material reservam 48 dp mesmo quando o desenho é menor.
- **API do exemplo.** `ButtonsExample` recebe `modifier: Modifier = Modifier` e aplica na raiz; `CardsExample` não recebe, então quem usa não consegue posicionar. A regra de API do Compose é: todo composable que emite UI aceita um `modifier`.
- **Teste.** [`ButtonsExampleTest.kt`](../../app/src/test/kotlin/com/br/showcasejetpackcompose/feature/button/presentation/component/ButtonsExampleTest.kt) é o teste real da categoria: confere que cada botão aparece e tem ação de clique (`assertHasClickAction`).

**Follow-ups prováveis:**
- *Dois botões preenchidos na mesma tela?* → sinal de hierarquia mal resolvida; um vira tonal ou outlined.
- *Botão com carregamento?* → estado explícito (`enabled = false` + indicador no slot), nunca esconder o botão: o layout não pode pular.

**O que diferencia uma resposta staff:** o design system expõe poucas variantes com nomes de intenção (`PrimaryButton`, `DestructiveButton`) em vez de liberar os cinco para cada tela decidir.

🛠️ Exemplo: `ButtonsExample` em [`ButtonsExample.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/button/presentation/component/ButtonsExample.kt) e `CardsExample` em [`CardsExample.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/card/presentation/component/CardsExample.kt). No app: Home → Components → Button / Card.

---

### 8. [Sênior] Por que `LinearProgressIndicator` recebe `progress = { valor }` (uma lambda) e não um `Float`?

**Resposta curta:** para adiar a leitura do estado. Com a lambda, quem lê o valor é o indicador, na hora de desenhar; o composable que o chama não precisa recompor a cada frame de uma animação. A versão com `Float` foi descontinuada por isso.

**Explicação aprofundada:** ⚠️ no exemplo, `ProgressIndicatorExample` passa `progress = { animated }`, mas lê `animated` em mais três lugares do corpo: no `Text` ("Linear definido (N%)") e nos dois `contentDescription`. Uma única leitura no corpo basta para recompor a função inteira a cada frame da animação: o ganho da lambda desaparece. É o mesmo mecanismo de `offset { }` × `offset()`. Para manter o ganho, isole o texto do percentual num composable pequeno que lê o valor sozinho, ou mostre o valor alvo (`progressTarget`), que só muda quando o usuário mexe. As descrições podem sair: o indicador determinado já publica o progresso para acessibilidade.

**Follow-ups prováveis:**
- *Determinado × indeterminado?* → determinado quando você sabe a fração; indeterminado quando não sabe. Não invente fração para parecer preciso.
- *Como avisar o leitor de tela que o carregamento terminou?* → o conteúdo que chega pode ser anunciado com `liveRegion`; evite anunciar cada percentual.
- *Indicador some rápido demais e pisca?* → atraso mínimo antes de mostrar e tempo mínimo de exibição; é regra de produto, não do componente.

**O que diferencia uma resposta staff:** conectar com a origem do dado: progresso vem de um `Flow` (upload, download); a UI coleta com `collectAsStateWithLifecycle` e a decisão "skeleton × spinner × barra" é padronizada por tipo de espera.

🛠️ Exemplo: `ProgressIndicatorExample` em [`ProgressIndicatorExample.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/progressindicator/presentation/component/ProgressIndicatorExample.kt). No app: Home → Components → Progress indicator.

---

### 9. [Sênior] Qual a diferença entre tooltip plain e rich, e como o `TooltipState` funciona?

**Resposta curta:** plain é um rótulo curto para um ícone, some sozinho. Rich tem título, texto e pode ter ações; costuma ser persistente (fica até o usuário dispensar). `TooltipBox` envolve o elemento âncora; `TooltipState.show()` é uma função `suspend` que só retorna quando o tooltip fecha, por isso é chamada dentro de um `CoroutineScope`.

**Explicação aprofundada:** `TooltipExample` cria dois estados (`rememberTooltipState(isPersistent = false)` e `= true`) e abre cada um com `scope.launch { state.show() }` no clique. Por padrão o `TooltipBox` também abre com toque longo ou com o mouse parado sobre a âncora. ⚠️ No exemplo há três pontos:
1. O slot `tooltip` recebe um `Text` e uma `Column` soltos. O conteúdo deveria estar dentro de `PlainTooltip { }` e `RichTooltip(title = …) { }` (funções de `TooltipScope`), que dão o contêiner, a forma, as cores e o espaçamento do Material. Sem eles, o texto aparece sem fundo.
2. O arquivo usa `TooltipDefaults.rememberPlainTooltipPositionProvider()` e `rememberRichTooltipPositionProvider()`. No Material 3 1.5 a primeira está marcada como descontinuada em favor de `rememberTooltipPositionProvider(…)`.
3. Tooltip não substitui `contentDescription`: o `IconButton` precisa de descrição mesmo com tooltip. O exemplo coloca a descrição no `IconButton` e `null` no `Icon`, o que funciona.

**Follow-ups prováveis:**
- *Dois tooltips abertos ao mesmo tempo?* → não: os estados compartilham um mutex por padrão; abrir um fecha o outro.
- *Tooltip faz sentido em celular?* → pouco, porque toque longo é difícil de descobrir. Ganha valor com mouse e teclado (tablet, desktop, ChromeOS).
- *Conteúdo essencial em tooltip?* → nunca; tooltip é reforço.

**O que diferencia uma resposta staff:** incluir tooltip na política de componentes com ícone sem texto (todo `IconButton` do design system recebe um rótulo obrigatório, usado como descrição e como tooltip).

🛠️ Exemplo: `TooltipExample` em [`TooltipExample.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/tooltip/presentation/component/TooltipExample.kt). No app: Home → Components → Tooltip.

---

### 10. [Sênior] Para um carrossel, você usa `LazyRow`, `HorizontalPager` ou o carousel do Material 3?

**Resposta curta:** depende do comportamento. `LazyRow` é rolagem livre de itens; `HorizontalPager` é uma página por vez, com encaixe; os carousels do Material 3 (`HorizontalMultiBrowseCarousel`, `HorizontalUncontainedCarousel`, `HorizontalCenteredHeroCarousel`, com `rememberCarouselState`) dão o visual do Material em que os itens das bordas encolhem.

**Explicação aprofundada:** `CarouselExample` escolhe `LazyRow` e explica no KDoc: evitar um `HorizontalPager` dentro do pager da galeria. O motivo é rolagem aninhada na mesma direção: o filho consome o gesto primeiro e só repassa ao pai quando chega ao fim, o que confunde quem quer trocar de página. Um `LazyRow` tem o mesmo comportamento, só que sem encaixe. ⚠️ No exemplo: `itemsIndexed(pages, key = { i, _ -> i })` usa o índice como chave, o que equivale a não ter chave; a chave deve ser um id estável do item, para que estado e animações acompanhem o item quando a lista muda. A segunda faixa (`RowScrollStrip`) usa `Row` + `horizontalScroll`: compõe todos os itens de uma vez, aceitável para 8, ruim para centenas.

**Follow-ups prováveis:**
- *Como dar encaixe a um `LazyRow`?* → `flingBehavior = rememberSnapFlingBehavior(lazyListState)`.
- *Carrossel automático?* → evite; se o produto exigir, pause ao tocar e respeite a configuração de remover animações.
- *Acessibilidade?* → cada card como um nó (o exemplo mescla o card com "item N de M"); o contêiner não precisa de instrução de gesto.

**O que diferencia uma resposta staff:** perguntar pelo conteúdo antes do componente: imagens remotas pedem pré-carregamento, tamanho fixo de item para evitar salto de layout e métrica de quantos itens o usuário realmente vê.

🛠️ Exemplo: `CarouselExample` em [`CarouselExample.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/carousel/presentation/component/CarouselExample.kt). No app: Home → Components → Carousel.

---

### 11. [Sênior] Usuários no Brasil escolhem dia 10 no `DatePicker` e a tela mostra dia 9. O que aconteceu?

**Resposta curta:** `DatePickerState.selectedDateMillis` é o início do dia escolhido **em UTC**. Formatar esse número com o fuso do aparelho (UTC−3 no Brasil) volta três horas e cai no dia anterior. A correção é interpretar e formatar em UTC, ou converter para uma data sem hora.

**Explicação aprofundada:** ⚠️ no exemplo, `DatePickerExample` faz `SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date(it))`. O `SimpleDateFormat` usa o fuso padrão do aparelho, então o erro aparece em qualquer fuso a oeste de UTC e fica invisível em quem testa a leste. Há mais dois problemas na mesma linha: o formatador é criado duas vezes a cada recomposição (uma para o texto, outra para o `contentDescription`) e o padrão `dd/MM/yyyy` é fixo, ignorando o formato do idioma do usuário.

```kotlin
val formatter = remember {
  DateFormat.getDateInstance(DateFormat.MEDIUM).apply { timeZone = TimeZone.getTimeZone("UTC") }
}
val label = state.selectedDateMillis?.let { formatter.format(Date(it)) } ?: "Nenhuma data selecionada"
```

Com `java.time` (API 26+ ou desugaring; o projeto tem `minSdk = 24`): `Instant.ofEpochMilli(ms).atZone(ZoneOffset.UTC).toLocalDate()`.

**Follow-ups prováveis:**
- *O que mandar para o backend?* → uma data sem hora (`2026-12-10`), não um instante. "Data de nascimento" não tem fuso.
- *Como restringir datas?* → `selectableDates` em `rememberDatePickerState` (por exemplo, só dias futuros).
- *Como pegar esse bug em teste?* → teste de unidade da função de formatação com o fuso padrão fixado em `America/Sao_Paulo`.

**O que diferencia uma resposta staff:** tratar como classe de bug (instante × data civil), criar um tipo de domínio para datas sem hora e rodar a suíte em mais de um fuso no CI.

🛠️ Exemplo: `DatePickerExample` em [`DatePickerExample.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/datepicker/presentation/component/DatePickerExample.kt). No app: Home → Components → Date picker.

---

### 12. [Sênior] Como fazer o botão "Cancelar" de um picker realmente cancelar?

**Resposta curta:** separando o **rascunho** (o que o usuário mexe dentro do diálogo) do **valor confirmado** (o que a tela usa). O estado do picker é o rascunho; só o "OK" copia para o valor confirmado. "Cancelar" e tocar fora descartam o rascunho.

**Explicação aprofundada:** ⚠️ nos dois exemplos, "OK" e "Cancelar" executam o mesmo código (`show = false`), e a tela lê direto do estado do picker (`state.selectedDateMillis`, `state.hour`). Resultado: a escolha vale assim que o usuário toca, e cancelar não desfaz. Uma forma simples de corrigir é criar o estado do picker **dentro** do `if (show)`, iniciado com o valor confirmado. Ao fechar, o estado sai da composição e o rascunho some.

```kotlin
var confirmed by rememberSaveable { mutableStateOf<Long?>(null) }
var show by rememberSaveable { mutableStateOf(false) }

if (show) {
  val draft = rememberDatePickerState(initialSelectedDateMillis = confirmed)
  DatePickerDialog(
    onDismissRequest = { show = false },
    confirmButton = { TextButton(onClick = { confirmed = draft.selectedDateMillis; show = false }) { Text("OK") } },
    dismissButton = { TextButton(onClick = { show = false }) { Text("Cancelar") } },
  ) { DatePicker(state = draft) }
}
```

Sobre o `TimePickerExample`:
- Ele hospeda o `TimePicker` no slot `text` de um `AlertDialog`. O Material 3 1.5 tem um `TimePickerDialog` próprio, com largura adequada e um slot `modeToggleButton` para alternar entre relógio e digitação (`TimeInput`); em paisagem o relógio dentro de um `AlertDialog` costuma não caber.
- `is24Hour = true` está fixo. O padrão do parâmetro já segue a preferência do sistema; fixar ignora quem usa 12 horas.
- O bloco `if (Build.VERSION.SDK_INT >= O)` com `LocalTime`/`Calendar` é necessário por causa do `minSdk = 24`, mas roda a cada recomposição. Não causa erro (o estado só usa o valor inicial), só trabalho à toa; cabe num `remember`.

**Follow-ups prováveis:**
- *E se o "OK" precisar validar?* → desabilite o botão enquanto o rascunho for inválido (`enabled = draft.selectedDateMillis != null`).
- *Intervalo de datas?* → `DateRangePicker` com `rememberDateRangePickerState`, mesma ideia de rascunho.

**O que diferencia uma resposta staff:** padronizar o contrato dos pickers do design system como função de entrada e saída: `initial`, `onConfirm(valor)`, `onDismiss()`. O estado interno do Material não vaza para a tela.

🛠️ Exemplo: `DatePickerExample` em [`DatePickerExample.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/datepicker/presentation/component/DatePickerExample.kt) e `TimePickerExample` em [`TimePickerExample.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/timepicker/presentation/component/TimePickerExample.kt). No app: Home → Components → Date picker / Time picker.

---

### 13. [Staff] O usuário abre um diálogo, atende uma ligação, e o sistema mata o processo. Ao voltar, o que deve estar na tela? Como você garante?

**Resposta curta:** o usuário deve voltar para onde estava: mesma tela, mesma seleção, e, se o diálogo carregava uma decisão em andamento, o diálogo aberto. Garante-se salvando o mínimo necessário no estado de instância (`rememberSaveable` na UI, `SavedStateHandle` no ViewModel) e testando a restauração.

**Explicação aprofundada:** é preciso separar três eventos. Recomposição: `remember` basta. Mudança de configuração (rotação, tema, idioma): a Activity é recriada; sobrevive o que está em `rememberSaveable` ou no ViewModel. Morte de processo: o ViewModel também some; sobrevive só o que foi para o `Bundle` (`rememberSaveable`, `SavedStateHandle`) ou para o disco.

Na categoria, os estados criados pelas funções `remember…State` do Material já são salváveis: `rememberDatePickerState`, `rememberTimePickerState`, `rememberDrawerState` e `rememberModalBottomSheetState` usam `rememberSaveable` por dentro (dá para conferir no código-fonte do Material 3). O que **não** é salvo é o que os exemplos declaram à mão: `var show by remember { mutableStateOf(false) }` em `DialogExample`, `DatePickerExample`, `TimePickerExample` e nos bottom sheets. Efeito: após a rotação, a data escolhida continua lá, mas o diálogo fechou. `MenusExample` mostra a decisão consciente: `selectedIndex` usa `rememberSaveable` (é escolha do usuário) e `expanded` usa `remember` (menu aberto pode fechar sem prejuízo).

O que cabe no `Bundle`: ids e valores pequenos. Nunca listas grandes nem objetos de domínio; o limite de transação do Binder derruba o app com `TransactionTooLargeException`.

**Follow-ups prováveis:**
- *Como testar?* → `StateRestorationTester(composeRule)`: `setContent`, interagir, `emulateSavedInstanceStateRestore()`, conferir. Ele simula salvar e restaurar; para o caso real, `adb shell am kill <pacote>` com o app em segundo plano, ou a opção de desenvolvedor "Não manter atividades".
- *E o estado dentro de uma entrada do Navigation 3?* → o `NavDisplay` do projeto usa `rememberSaveableStateHolderNavEntryDecorator()` (`core/navigation/AppNavigation.kt`), que guarda o estado salvável de cada entrada enquanto ela está na pilha.
- *Diálogo de confirmação de pagamento deve reabrir?* → depende do risco. Reabrir é o padrão; em ação financeira, reabrir revalidando os dados.

**O que diferencia uma resposta staff:** medir em vez de supor. Morte de processo em segundo plano é comum em aparelhos de entrada; um time staff coloca teste de restauração nos fluxos críticos (cadastro, checkout) e acompanha abandono de fluxo após retorno do segundo plano.

🛠️ Exemplo: `DialogExample` em [`DialogExample.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/dialog/presentation/component/DialogExample.kt) e `MenusExample` em [`MenusExample.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/menu/presentation/component/MenusExample.kt). No app: Home → Components → Dialog / Menu.

---

### 14. [Sênior] No `AlertDialog` do Compose, quem controla se o diálogo está visível?

**Resposta curta:** o chamador. O diálogo existe enquanto está na composição: `if (aberto) AlertDialog(...)`. Não há `show()`/`dismiss()`. `onDismissRequest` é só um aviso de que o usuário tentou sair (voltar ou tocar fora); se você não mudar o estado, o diálogo fica.

**Explicação aprofundada:** `DialogExample` mostra as duas formas: um alerta simples e uma confirmação com dois botões. Pontos que o entrevistador puxa:
- **`DialogProperties`.** `dismissOnBackPress` e `dismissOnClickOutside` controlam as saídas. Num diálogo de progresso obrigatório, as duas ficam `false`.
- **Ação destrutiva.** ⚠️ No exemplo, "Apagar" e "Cancelar" fazem a mesma coisa (`confirmOpen = false`): não existe callback de confirmação. Em produção: `onConfirm` separado, texto do botão dizendo o que acontece ("Apagar conta"), e, quando dá, desfazer em vez de confirmar.
- **Semântica.** O `modifier` com `contentDescription` no `AlertDialog` é desnecessário: o diálogo já é anunciado como tal, e o título é lido primeiro (pergunta 4).
- **Janela própria.** O diálogo é desenhado numa janela separada. `CompositionLocal` atravessa (tema funciona), mas `Modifier` de layout do pai não.
- **Conteúdo livre.** `BasicAlertDialog` ou `Dialog` quando o conteúdo não cabe em título/texto/botões.

**Follow-ups prováveis:**
- *Como testar?* → os finders do teste de Compose enxergam o diálogo: `onNodeWithText("Apagar").performClick()` e conferir que o texto sumiu (`assertDoesNotExist()`).
- *Dois diálogos ao mesmo tempo?* → modele como um estado só (`sealed interface DialogState`), não como vários booleanos.

**O que diferencia uma resposta staff:** questionar o diálogo. Confirmação em excesso treina o usuário a tocar "OK" sem ler; a alternativa de produto costuma ser ação reversível com snackbar "Desfazer".

🛠️ Exemplo: `DialogExample` em [`DialogExample.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/dialog/presentation/component/DialogExample.kt). No app: Home → Components → Dialog.

---

### 15. [Staff] Um diálogo deve ser estado local do composable, estado do ViewModel ou um destino de navegação? Como você decide para um app com dezenas de times?

**Resposta curta:** pela origem e pelo alcance. Se a própria tela abre e fecha (confirmar exclusão de um item), é estado da tela. Se nasce de uma regra de negócio (sessão expirou, erro de pagamento), é parte do estado exposto pelo ViewModel. Se precisa ser aberto de fora (deep link, notificação, outro módulo) ou tem fluxo próprio, é destino de navegação.

**Explicação aprofundada:**
- **Estado local** (`rememberSaveable`): simples, mas invisível para testes de ViewModel e para outros módulos. É o que `DialogExample` faz.
- **Estado do ViewModel**: o diálogo é um campo do `UiState` (`val dialog: DialogState?`), não um evento disparado uma vez. Estado sobrevive a rotação e é testável sem UI; evento perdido durante a recriação da tela é um bug clássico.
- **Destino de navegação**: no Navigation 3 a pilha é uma lista sua, e uma entrada pode ser exibida como diálogo por uma estratégia de cena (a biblioteca traz uma cena de diálogo; bottom sheet como destino aparece como receita). Ganha-se voltar previsível, deep link e resultado devolvido para a tela anterior; paga-se com mais cerimônia.

Critérios para escolher: quem dispara, se precisa sobreviver a morte de processo com conteúdo, se devolve resultado e se o botão voltar deve fechar só o diálogo.

**Follow-ups prováveis:**
- *Por que não um `SharedFlow` de eventos "mostrar diálogo"?* → se ninguém estiver coletando no momento (tela em recriação), o evento se perde. Para o que precisa aparecer, use estado e marque como consumido.
- *Fila de diálogos (erro + atualização obrigatória)?* → um coordenador com prioridade; nunca dois diálogos empilhados por acaso.

**O que diferencia uma resposta staff:** escrever a regra como um ADR (registro de decisão de arquitetura) curto, com exemplos, e oferecer no design system os três caminhos prontos, para que a escolha do time seja de critério e não de gosto.

🛠️ Exemplo: `DialogExample` em [`DialogExample.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/dialog/presentation/component/DialogExample.kt) (só o caso de estado local; os outros dois: sem exemplo no app ainda). No app: Home → Components → Dialog.

---

### 16. [Sênior] No `ModalBottomSheet`, por que o código chama `sheetState.hide()` e só depois muda o booleano que o tira da composição?

**Resposta curta:** porque são duas coisas diferentes. O booleano decide se o sheet **existe**; `SheetState` controla a **posição** (oculto, parcial, expandido) com animação. Tirar da composição direto faz o sheet sumir sem animar. `hide()` é `suspend`: anima a saída, e ao terminar você remove.

**Explicação aprofundada:** os dois exemplos usam o padrão da documentação oficial:

```kotlin
scope.launch { sheetState.hide() }.invokeOnCompletion {
  if (!sheetState.isVisible) showBottomSheet = false
}
```

O `if` cobre o caso em que a animação foi interrompida (o usuário arrastou de volta). Arrastar para baixo, tocar fora e o botão voltar chegam por `onDismissRequest`, onde o booleano vira `false`.

`PartialBottomSheetComponent` explora `skipPartiallyExpanded`: com `false` (padrão) o sheet abre pela metade e pode ser arrastado até o topo; com `true` vai direto para expandido. O botão do exemplo alterna esse valor em tempo de execução. Vale saber que `rememberModalBottomSheetState` usa os valores permitidos como chave do `rememberSaveable`, então alternar cria um `SheetState` novo.

⚠️ Nos exemplos, o sheet recebe `Modifier.padding(contentPadding)` com o padding do `Scaffold`. O `ModalBottomSheet` é desenhado numa janela própria, acima de tudo: o padding do `Scaffold` (barras, FAB) não se aplica a ele. Para insets do sistema existe o parâmetro `contentWindowInsets`. E `showBottomSheet` é `remember`: girar o aparelho fecha o sheet (pergunta 13).

**Follow-ups prováveis:**
- *Impedir que feche com alterações não salvas?* → `confirmValueChange = { it != SheetValue.Hidden || podeFechar }`.
- *Lista rolável dentro do sheet?* → a rolagem aninhada já é tratada: primeiro expande o sheet, depois rola a lista.
- *Sheet não modal, sempre visível?* → `BottomSheetScaffold` (um player, um mapa).

**O que diferencia uma resposta staff:** pensar no ciclo completo: quem recebe o resultado, o que acontece se o sheet fechar no meio de uma operação, e qual a versão em tela larga (pergunta 17).

🛠️ Exemplo: `ModalBottomSheetComponent` em [`ModalBottomSheetExample.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/bottomsheet/presentation/component/ModalBottomSheetExample.kt) e `PartialBottomSheetComponent` em [`PartialBottomSheet.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/bottomsheet/presentation/component/PartialBottomSheet.kt). No app: Home → Components → Bottom sheet.

---

### 17. [Staff] Um formulário dentro de um bottom sheet funciona em retrato, mas em paisagem o teclado cobre o campo e o botão some. Como você redesenha?

**Resposta curta:** em três camadas. Conteúdo: o formulário rola (`verticalScroll`) e respeita o teclado (`imePadding`), com o campo focado trazido para a área visível. Contêiner: em altura compacta o sheet abre expandido ou vira tela cheia. Produto: em tela larga, o mesmo conteúdo aparece como diálogo ou painel lateral, não como sheet.

**Explicação aprofundada:** as anotações da pasta `bottomsheet/` são exatamente estas perguntas, ainda sem resposta em código:
- [`AdaptiveScrollForm.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/bottomsheet/presentation/component/AdaptiveScrollForm.kt): "`verticalScroll` é boa alternativa para layout pensado em retrato?". É o mínimo necessário: garante que nada fique inalcançável. Não resolve o aproveitamento do espaço; em paisagem, duas colunas costumam ser melhores.
- [`ScrollToOnFocus.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/bottomsheet/presentation/component/ScrollToOnFocus.kt): um `Modifier.scrollToOnFocus()` vazio, feito com `composed { this }`. Dois comentários: campos de texto dentro de um contêiner rolável já pedem para entrar na área visível ao ganhar foco, desde que os insets do teclado estejam aplicados; e, se for preciso um modifier próprio (com `BringIntoViewRequester`), a forma atual de escrever é `Modifier.Node`, não `composed`, que cria uma composição extra por uso.
- [`AdaptiveOrientationSheet.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/bottomsheet/presentation/component/AdaptiveOrientationSheet.kt) e [`FluidAnimatedTransitionOnRotation.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/bottomsheet/presentation/component/FluidAnimatedTransitionOnRotation.kt): apresentação diferente por orientação e transição suave ao girar. O critério certo é o tamanho da janela (classes de largura e altura), não a orientação: uma janela dividida em tablet é "retrato" com largura compacta. Para o conteúdo não reiniciar quando o contêiner troca, o estado do formulário fica acima da troca (num state holder ou ViewModel) e o conteúdo pode ser movido com `movableContentOf`.

**Follow-ups prováveis:**
- *Botão "Salvar" sempre visível?* → fora da área rolável, fixo no rodapé do sheet, com `imePadding`.
- *Como testar sem aparelho?* → testes de UI com tamanhos de janela diferentes e teste de captura de tela (o projeto já aplica o plugin `com.android.compose.screenshot`) para retrato, paisagem e fonte grande.
- *Fonte em 200%?* → mesmo caminho do teclado: tudo precisa rolar; nada de altura fixa em contêiner de texto.

**O que diferencia uma resposta staff:** propor um componente de "superfície modal adaptativa" no design system (sheet em compacto, diálogo em médio, painel em expandido), com o conteúdo escrito uma vez. Assim cada time não reinventa a decisão.

🛠️ Exemplo: sem exemplo executável no app ainda; ponto de partida em `PartialBottomSheetComponent` ([`PartialBottomSheet.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/bottomsheet/presentation/component/PartialBottomSheet.kt)). No app: Home → Components → Bottom sheet.

---

### 18. [Sênior] O `DropdownMenu` abriu longe do botão que o acionou. Por quê?

**Resposta curta:** o `DropdownMenu` se posiciona em relação ao **pai** em que foi declarado, não ao botão. Para ancorar no botão, os dois precisam estar no mesmo `Box` (o padrão da documentação é `Box(Modifier.wrapContentSize(Alignment.TopStart)) { botão; DropdownMenu }`).

**Explicação aprofundada:** ⚠️ no exemplo, `MenusExample` declara o `TextButton` e o `DropdownMenu` como irmãos diretos de um `Column(Modifier.fillMaxWidth())`. O pai do menu é a coluna inteira, que também contém o campo do segundo menu: a âncora é a coluna, então o menu aparece alinhado a ela e não ao botão. Envolver botão e menu num `Box` corrige. Outros pontos do arquivo:
- **Itens sem efeito.** Os três itens ("Abrir", "Duplicar", "Apagar") só fecham o menu. Um item destrutivo num menu merece separação visual e confirmação ou desfazer.
- **`ExposedDropdownMenuBox`.** É o campo de seleção: `OutlinedTextField` com `readOnly = true` e `Modifier.menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)`. O tipo de âncora diz ao componente como tratar foco e teclado: `PrimaryNotEditable` para campo somente leitura, `PrimaryEditable` para campo com digitação (autocompletar).
- **Semântica.** O `semantics(mergeDescendants = true)` com descrição escrita à mão em volta do `ExposedDropdownMenuBox` disputa com a semântica que o campo já publica (rótulo, valor, estado expandido). É o mesmo problema da pergunta 4.

**Follow-ups prováveis:**
- *Lista longa?* → o menu rola, mas acima de umas dezenas de itens troque por uma tela ou sheet com busca.
- *Autocompletar?* → campo editável + filtro da lista a cada digitação; cuidado para não reabrir o menu a cada recomposição.
- *Menu de contexto por toque longo?* → `combinedClickable(onLongClick = …)` no item, com o `DropdownMenu` no mesmo `Box`; publique também uma ação de acessibilidade, porque toque longo não é descobrível.

**O que diferencia uma resposta staff:** lembrar de entrada por teclado e mouse (tablet, desktop): setas navegam, Esc fecha, clique direito abre menu de contexto.

🛠️ Exemplo: `MenusExample` em [`MenusExample.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/menu/presentation/component/MenusExample.kt). No app: Home → Components → Menu.

---

### 19. [Sênior] Você precisa de um menu de FAB que expande. Como divide o componente entre stateless e stateful?

**Resposta curta:** o menu é stateless: recebe `expanded` e `onExpandedChange` (ou `onToggle`), a lista de itens e um `modifier`. A tela é stateful: guarda o booleano e decide o que mais reage a ele (fundo escurecido, botão voltar). Um fato, um estado.

**Explicação aprofundada:** o app tem duas implementações do mesmo exercício, boas para comparar.

`ExpandableFabMenu` (em `core/ui/ExpandableFabMenu.kt`) segue o contrato: `expanded`, `onExpandedChange: (Boolean) -> Unit`, `modifier`. A tela guarda um único `isMenuExpanded`; o fundo escurecido (`BoxOverlay`) lê o mesmo valor e, ao ser tocado, fecha o menu. O `contentDescription` do FAB muda com o estado ("Open Menu"/"Close Menu").

⚠️ `StatefulMainScreenExpandableFloatingMenu` (em `StatefulMainScreenFloatMenu.kt`) guarda **dois** booleanos para o mesmo fato: `isMenuExpanded` e `showOverlayComponent`. Consequências lidas no código:
1. Tocar no fundo escurecido esconde só o fundo; o menu continua expandido. A partir daí os dois estados andam dessincronizados.
2. O fundo é irmão do `Scaffold` dentro de um `Box` e ocupa a tela toda, por cima do FAB e dos itens. Enquanto ele está visível, os itens do menu não recebem toque.
3. `listOf(FloatingMenuItemModel(…))` é criado dentro do slot a cada recomposição: instância nova, comparação por referência falha, o menu recompõe sempre.

Detalhes que valem para as duas versões: tocar num item não fecha o menu; o botão voltar não fecha (falta um `BackHandler(enabled = expanded)`); o rótulo ao lado do mini FAB e o `contentDescription` do ícone têm o mesmo texto, então o leitor de tela fala duas vezes; e `FabMenuItem` é uma `data class` com uma lambda dentro, o que faz `equals` comparar referência de função. Os comentários sobre `interactionSource` + `indication = null` (tirar o ripple do fundo) e sobre o `label` das animações (aparece na inspeção de animações do Android Studio) estão corretos e são boas respostas de entrevista.

**Follow-ups prováveis:**
- *O Material 3 já tem isso pronto?* → sim: `FloatingActionButtonMenu`, `ToggleFloatingActionButton` e `FloatingActionButtonMenuItem` existem no Material 3 1.5 (linha "expressive"). Confira se a API ainda exige opt-in antes de adotar.
- *`expanded` vai para `rememberSaveable`?* → em geral não: menu aberto é efêmero (pergunta 13).
- *Como animar a entrada dos itens em sequência?* → atraso por índice no `tween`, ou `updateTransition` único com valores derivados.

**O que diferencia uma resposta staff:** defender construir × adotar com critérios (acessibilidade pronta, custo de manutenção, estabilidade da API, diferença visual que o produto exige) em vez de preferência.

🛠️ Exemplo: `ExpandableFabMenu` em [`ExpandableFabMenu.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/core/ui/ExpandableFabMenu.kt) e `ExpandableFloatingMenu` em [`StatefulMainScreenFloatMenu.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/fabmenu/presentation/component/StatefulMainScreenFloatMenu.kt). No app: Home → Components → FAB menu.

---

### 20. [Staff] A pasta de testes do menu de FAB tem 25 testes e todos passam. Você confia? O que faria com ela?

**Resposta curta:** não: os 25 métodos estão vazios. Cada um tem só um comentário "GUIA" dizendo o que verificar. Teste sem asserção passa sempre e infla a contagem; é pior que não ter, porque sinaliza uma proteção que não existe. Eu implementaria primeiro os que cobrem o contrato do componente stateless e marcaria os demais como pendentes de forma visível.

**Explicação aprofundada:** os cinco arquivos em `app/src/test/.../feature/fabmenu/` são um bom plano de teste. Os nomes seguem dado/quando/então e a divisão está certa: componente stateless (`ExpandableFabMenuTest`, `ExpandableFloatingMenuTest`, `FabMenuItemComponentTest`) separado da tela stateful (`StatefulExpandableFabMenuScreenTest`, `StatefulMainScreenFloatMenuTest`). O que falta é o corpo. Como eu preencheria:

```kotlin
@Test
fun givenMainFab_whenClicked_thenOnExpandedChangeIsInvokedWithToggledValue() {
  var received: Boolean? = null
  composeRule.setContent {
    ExpandableFabMenu(expanded = false, onExpandedChange = { received = it }, items = emptyList())
  }
  composeRule.onNodeWithContentDescription("Open Menu").performClick()
  assertEquals(true, received)
}
```

Pontos de atenção:
- **Animação.** Os itens entram com `AnimatedVisibility`. Afirme estado final (existe/não existe) depois de `waitForIdle()`; se precisar de um quadro intermediário, `mainClock.autoAdvance = false` e `advanceTimeBy(…)`.
- **Toast.** O teste da tela prevê `ShadowToast.getTextOfLatestToast()`: vantagem do Robolectric. Melhor ainda é a tela receber `onItemClick` e o Toast ficar fora do componente.
- **O teste que acharia o bug.** `givenOverlayVisible_whenOverlayClicked_thenOverlayIsDismissed` passaria mesmo com a implementação errada (pergunta 19). Falta o teste "ao tocar no fundo, o menu **também** recolhe". Bom exemplo de como o nome do teste define o que fica protegido.
- **Comentário impreciso.** Os arquivos dizem que uma `@get:Rule` privada "causaria NullPointerException". No JUnit 4 a classe costuma falhar antes, na validação ("must be public"). O efeito prático é o mesmo: a regra tem de ser pública.
- **Duas regras no projeto.** Os testes de FAB importam `androidx.compose.ui.test.junit4.v2.createComposeRule`; `ButtonsExampleTest` importa a versão sem `v2`. Padronize numa só.

**Follow-ups prováveis:**
- *Como impedir teste vazio de entrar?* → regra de análise estática (detekt ou um teste de arquitetura com Konsist: "todo método `@Test` tem ao menos uma chamada de asserção") e revisão. Para pendências reais, `@Ignore("motivo")` aparece no relatório; método vazio não.
- *Robolectric ou instrumentado?* → Robolectric para contrato de componente (rápido, roda no PR); instrumentado para integração, acessibilidade automática e comportamento que depende do aparelho.
- *Cobertura de linhas resolve?* → não: teste vazio que monta a tela dá cobertura alta. Teste de mutação (alterar o código e ver se algum teste falha) mede o que importa.

**O que diferencia uma resposta staff:** olhar para o incentivo, não só para o arquivo. Se a organização premia número de testes, ela recebe testes vazios. A proposta é medir proteção (mutação nos módulos críticos, bugs que escaparam por área) e dar ao time um modelo de teste de componente pronto para copiar.

🛠️ Exemplo: [`ExpandableFabMenuTest.kt`](../../app/src/test/kotlin/com/br/showcasejetpackcompose/core/ui/ExpandableFabMenuTest.kt), [`FabMenuItemComponentTest.kt`](../../app/src/test/kotlin/com/br/showcasejetpackcompose/core/ui/FabMenuItemComponentTest.kt), [`StatefulMainScreenFloatMenuTest.kt`](../../app/src/test/kotlin/com/br/showcasejetpackcompose/feature/fabmenu/presentation/component/StatefulMainScreenFloatMenuTest.kt) e os outros dois da mesma pasta. No app: Home → Components → FAB menu.

---

### 21. [Sênior] Qual a diferença entre modal, dismissible e permanent navigation drawer?

**Resposta curta:** modal (`ModalNavigationDrawer`) abre **por cima** do conteúdo, com fundo escurecido, e bloqueia a tela; é o de celular. Dismissible (`DismissibleNavigationDrawer`) abre **ao lado**, empurrando o conteúdo, e pode ser recolhido. Permanent (`PermanentNavigationDrawer`) fica sempre visível ao lado; é o de tela grande. Os dois primeiros têm `DrawerState` (`open()`/`close()` são `suspend`); o permanente não tem estado.

**Explicação aprofundada:** o app tem os três, embrulhados em funções com slots (`ModalNavigationDrawerSlot`, `DismissibleNavigationDrawerSlot`, `PermanentNavigationDrawerSlot`) que recebem `menu` e `screen` como lambdas composable. O padrão de slots é o mesmo que o Material usa e é bom assunto de design de API. As anotações em `StandardNavigationDrawer.kt` resumem bem a diferença visual. ⚠️ Nos exemplos:
1. **Gestos desligados por padrão.** Os wrappers declaram `gesturesEnabled: Boolean = false`; o Material usa `true`. No código-fonte do Material 3 1.5, o toque no fundo escurecido só fecha o drawer se `gesturesEnabled` for verdadeiro. Em `ModalDrawerControlBehavior` o drawer começa **aberto** (`rememberDrawerState(DrawerValue.Open)`), com gestos desligados, e o único controle é um FAB que está no conteúdo, atrás do fundo escurecido. Pelo código, não sobra caminho para fechar; confira no aparelho.
2. **Botão voltar.** A animação de voltar preditivo do drawer vem da sobrecarga `ModalDrawerSheet(drawerState = …)`. Os exemplos usam `ModalDrawerSheet(content = menu)`, sem o estado.
3. **Barra inteira clicável.** Em dois previews, a `TopAppBar` recebe `Modifier.clickable { onClickToolbar() }` além do `IconButton` de menu: duas áreas para a mesma ação, uma delas sem rótulo.
4. **Ícone enganoso.** No preview do dismissible, o botão que abre o drawer usa `Icons.Default.Home` com descrição "Home".
5. **Item não fecha o drawer.** `NavigationDrawerItem(onClick = { selectedIndex = index })` troca o conteúdo, mas no modal o esperado é fechar em seguida (`scope.launch { drawerState.close() }`).

**Follow-ups prováveis:**
- *Onde entram grupos e divisores?* → títulos de seção e `HorizontalDivider` dentro do sheet, com `verticalScroll` para caber em tela pequena; o preview `ModalDrawerSlotGroupNavNavigationDrawerPreview` mostra, com `badge` num item.
- *`DrawerState` sobrevive à rotação?* → sim, `rememberDrawerState` é salvável.
- *Drawer × barra inferior?* → barra para 3 a 5 destinos principais; drawer para muitos destinos ou secundários. Em celular, drawer esconde a navegação; decida com dados de uso.

**O que diferencia uma resposta staff:** não discutir o componente isolado, e sim a navegação do produto nos vários tamanhos de janela (próxima pergunta).

🛠️ Exemplo: `ModalDrawerControlBehavior` em [`ControlBehaviorNavigationDrawer.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/navigationdrawer/presentation/component/ControlBehaviorNavigationDrawer.kt), `ModalNavigationDrawerSlot` em [`ModalNavigationDrawerSlot.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/navigationdrawer/presentation/component/ModalNavigationDrawerSlot.kt) e `PermanentNavigationDrawerSlot`/`DismissibleNavigationDrawerSlot` em [`StandardNavigationDrawer.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/navigationdrawer/presentation/component/StandardNavigationDrawer.kt). No app: Home → Components → Navigation drawer.

---

### 22. [Staff] Como você desenha a navegação principal para funcionar em celular, dobrável, tablet e janela redimensionável? Revise o `ResponsiveApp` do projeto.

**Resposta curta:** a escolha do componente depende do tamanho da **janela**, não do aparelho: largura compacta usa barra inferior (ou drawer modal), média usa navigation rail, expandida usa rail ou drawer permanente. Os destinos e o item selecionado são um estado só, acima da troca; o que muda é a casca. O Material oferece isso pronto no `NavigationSuiteScaffold`.

**Explicação aprofundada:** `ResponsiveApp(windowWidthSizeClass)` é a tentativa do projeto. O que está certo: recebe a classe de tamanho como parâmetro (fácil de testar e de pré-visualizar), mantém `selectedIndex` e o conteúdo do menu acima do `if`, e reaproveita o mesmo `menuContent` nas duas cascas. A Activity calcula a classe com `calculateWindowSizeClass(this)`. ⚠️ O que revisar:
1. **Botão de menu invertido.** `showMenuButton = true` vai para o ramo do drawer **permanente**, onde não há o que abrir (e o `onClickMenuButton` padrão é vazio), e `false` vai para o ramo **modal**. Como o wrapper modal também desliga os gestos (pergunta 21), no celular não há como abrir o drawer. O `Text` clicável que chama `drawerState.open()` fica dentro do próprio drawer.
2. **Clique aninhado.** `IconButton(onClick = …) { Icon(Modifier.clickable { … }) }`: dois alvos de clique um dentro do outro, para a mesma ação.
3. **Largura média ignorada.** Só `Expanded` ganha tratamento; dobrável aberto e tablet pequeno recebem o layout de celular. A anotação [`MediumCaseNavigationDrawer.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/navigationdrawer/presentation/component/MediumCaseNavigationDrawer.kt) registra a dúvida; a resposta usual é `NavigationRail` ([`NavigationRailExample.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/navigationrail/presentation/component/NavigationRailExample.kt) ainda é só um link).
4. **Estado que não sobrevive.** `selectedIndex` é `remember`. Dobrar o aparelho ou girar recria a Activity e volta para o primeiro item. E, quando a janela é redimensionada sem recriar a Activity, o `ScreenContent` muda de ramo do `if` e é recriado do zero; `movableContentOf` preserva o conteúdo entre as duas cascas.
5. **Exemplos que mentem.** Na galeria, "Responsive App Compact" e "Responsive App Expanded" passam a classe fixa, e `ResponsiveAppPreview` usa `@DevicePreview` com `Expanded` fixo: todos os aparelhos do multipreview mostram o mesmo layout. O comportamento real só aparece na `ResponsiveNavigationDrawerActivity`.
6. **API de tamanho.** `calculateWindowSizeClass` vem do artefato `material3-window-size-class`. O projeto também declara `androidx.compose.material3.adaptive`, cuja `currentWindowAdaptiveInfo()` entrega a classe de tamanho e a postura do dobrável; é a base do `NavigationSuiteScaffold`, que exigiria adicionar a dependência `material3-adaptive-navigation-suite`.

**Follow-ups prováveis:**
- *Por que não `LocalConfiguration.screenWidthDp`?* → é a tela, não a janela; erra em multi-janela e em janelas de desktop.
- *Onde esconder a barra inferior (tela de detalhe)?* → a casca lê o destino atual e decide; não é a tela de detalhe que "manda esconder".
- *Como testar?* → o composable recebe a classe de tamanho por parâmetro: um teste por classe, afirmando qual componente existe; captura de tela por tamanho.

**O que diferencia uma resposta staff:** tratar como plataforma. Uma casca de navegação única, mantida por um time, com contrato para os módulos de feature registrarem destinos; critério de qualidade para telas grandes; e acompanhamento de uso por formato de aparelho para priorizar.

🛠️ Exemplo: `ResponsiveApp` em [`ResponsiveNavigationDrawer.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/navigationdrawer/presentation/component/ResponsiveNavigationDrawer.kt) e [`ResponsiveNavigationDrawerActivity.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/navigationdrawer/presentation/screen/ResponsiveNavigationDrawerActivity.kt). No app: Home → Components → Navigation drawer → "Responsive App…" e a Activity "Responsive Navigation Drawer".

---

### 23. [Staff] Com drawer ou barra inferior e Navigation 3, quem sabe qual item está selecionado?

**Resposta curta:** a pilha de navegação. O item selecionado é **derivado** do destino atual, não um `selectedIndex` guardado em paralelo. Clicar num item altera a pilha; a barra, o rail ou o drawer só refletem. Dois estados para o mesmo fato acabam divergindo no primeiro "voltar" ou deep link.

**Explicação aprofundada:** nos exemplos de drawer, o "conteúdo" é um `when (selectedIndex)` que troca um texto. Serve para mostrar o componente, mas não é navegação: não há pilha, o botão voltar sai da tela, e nada é restaurado. As anotações [`NavDrawerWithNavigationApi.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/navigationdrawer/presentation/component/NavDrawerWithNavigationApi.kt), [`NavDrawerWithNavHost.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/navigationdrawer/presentation/component/NavDrawerWithNavHost.kt) e [`DynamicScreenNavigation.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/navigationdrawer/presentation/component/DynamicScreenNavigation.kt) registram a intenção de integrar. Como eu desenharia com Navigation 3, que o próprio app já usa (`rememberNavBackStack` e `NavDisplay` em `core/navigation/AppNavigation.kt`):
- **Destinos de topo como chaves** tipadas e serializáveis. A casca percorre a lista de destinos de topo para desenhar os itens.
- **Selecionado = função da pilha**: o destino de topo ao qual a entrada atual pertence.
- **Clique num item**: trocar para a pilha daquele destino. No Navigation 3 a pilha é uma lista sua; "uma pilha por aba, preservando o estado de cada uma" é um padrão que você implementa (guardando uma lista por destino de topo), não uma opção pronta.
- **Voltar**: definir a regra de produto (voltar para a aba inicial antes de sair é o comum) e escrever um teste para ela.
- **Reselecionar a aba atual**: voltar à raiz daquela aba ou rolar ao topo.

Sobre [`BottomNavigationComponent.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/bottomnavigation/presentation/component/BottomNavigationComponent.kt): a anotação aponta para um exemplo de `BottomNavigation` do pacote `androidx.compose.material` (Material 2). No Material 3 o componente é `NavigationBar` com `NavigationBarItem`; misturar os dois pacotes na mesma tela mistura dois sistemas de tema.

**Follow-ups prováveis:**
- *ViewModel por aba?* → com escopo na entrada de navegação: vive enquanto a entrada está na pilha.
- *Deep link para uma tela interna de outra aba?* → montar a pilha sintética (aba → lista → detalhe), para o voltar fazer sentido.
- *Badge de não lidos?* → estado observado pela casca; o item não busca dado.

**O que diferencia uma resposta staff:** pensar na modularização. Os módulos de feature não conhecem a casca: expõem chaves e um registro de entradas; o módulo do app monta a navegação. É o que permite times independentes sem conflito num arquivo central.

🛠️ Exemplo: sem exemplo executável no app ainda (as três pastas têm só anotações); o ponto de partida é `ResponsiveApp` em [`ResponsiveNavigationDrawer.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/navigationdrawer/presentation/component/ResponsiveNavigationDrawer.kt). No app: Home → Components → Navigation drawer / Bottom navigation / Navigation rail.

---

### 24. [Sênior] Como o Compose lê recursos? Por que `pluralStringResource(id, count, count)` recebe `count` duas vezes?

**Resposta curta:** com funções composable: `stringResource`, `pluralStringResource`, `dimensionResource`, `painterResource`, `colorResource`. Elas acompanham a configuração atual, então a tela se atualiza quando idioma, tema ou densidade mudam. No plural, o primeiro `count` **escolhe a forma** (one, other…) e os seguintes são os **argumentos de formatação** que preenchem o `%d`.

**Explicação aprofundada:** `ResourcesExample` usa as quatro famílias. Detalhes para a entrevista:
- **Plural é regra do idioma.** Nunca `if (count == 1)`. Em português a forma `one` cobre 0 e 1; outros idiomas têm `few`, `many`, `zero`. Só o sistema de plurais acerta todos.
- **`dimensionResource` devolve `Dp`.** Bom para compartilhar medidas com telas em View; em código só de Compose, tokens em Kotlin são mais simples.
- **`painterResource`** aceita vetor e bitmap. O exemplo usa `ic_launcher_foreground` com `tint`, e o `contentDescription` vem de `stringResource`: é o único texto de acessibilidade da categoria que está em `strings.xml`.
- ⚠️ **Texto montado no Kotlin.** `contentDescription = "Texto a partir de stringResource: $title"` concatena um prefixo fixo com um recurso: o prefixo não é traduzível e a ordem das palavras muda entre idiomas. Use um recurso com argumento (`%1$s`).
- ⚠️ **Truncar texto à mão.** `"${context.packageName.take(28)}…"` põe reticências mesmo quando o texto cabe e corta por contagem de caracteres. Para texto que pode não caber: `maxLines = 1` e `overflow = TextOverflow.Ellipsis`.
- **`context.getString` dentro de composable** funciona, mas esconde a dependência da configuração; prefira as funções composable.

**Follow-ups prováveis:**
- *Texto com negrito ou link?* → `AnnotatedString`; recursos com marcação HTML não são convertidos sozinhos por `stringResource`.
- *Fonte grande?* → `sp` no texto, nada de altura fixa em contêiner de texto; teste com escala de fonte alta.
- *Direita para esquerda?* → `start`/`end` em vez de `left`/`right`, e ícones `AutoMirrored` (o app usa `Icons.AutoMirrored.Filled.ArrowBack`).

**O que diferencia uma resposta staff:** processo de localização: chaves com contexto para o tradutor, pseudo-localização no CI para pegar texto fixo e layout que estoura, e lint bloqueando string literal em UI.

🛠️ Exemplo: `ResourcesExample` em [`ResourcesExample.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/resources/presentation/component/ResourcesExample.kt). No app: Home → Components → Resources.

---

### 25. [Staff] O ViewModel precisa mandar uma mensagem para a tela. Como entregar texto sem dar um `Context` a ele?

**Resposta curta:** o ViewModel entrega uma **descrição** do texto e a UI resolve. O formato comum é um tipo selado: texto literal (veio do servidor), recurso com argumentos ou plural. A resolução acontece no composable, com `stringResource`, e por isso segue o idioma atual.

**Explicação aprofundada:**

```kotlin
sealed interface UiText {
  data class Raw(val value: String) : UiText
  data class Res(@StringRes val id: Int, val args: List<Any> = emptyList()) : UiText
  data class Plural(@PluralsRes val id: Int, val count: Int) : UiText
}

@Composable
fun UiText.asString(): String = when (this) {
  is UiText.Raw -> value
  is UiText.Res -> stringResource(id, *args.toTypedArray())
  is UiText.Plural -> pluralStringResource(id, count, count)
}
```

Por que não resolver no ViewModel com o `Context` da aplicação: o ViewModel sobrevive à troca de idioma e a string resolvida fica no idioma antigo; e o teste de unidade passa a precisar de Android. A alternativa mais rígida é o ViewModel expor só dados de domínio (um enum de erro) e a UI mapear para recurso; funciona bem quando o conjunto de mensagens é fechado.

O mesmo vale para os textos de acessibilidade da pergunta 4: as frases de estado ("ligado", "selecionada") que os exemplos escrevem no Kotlin deveriam ser recursos, ou simplesmente não existir.

**Follow-ups prováveis:**
- *Mensagem de erro do backend?* → código de erro estável mapeado no cliente; texto do servidor só como último recurso.
- *Em módulos de feature, onde ficam as strings?* → no módulo da feature; o design system tem só as dele (rótulos de componentes).
- *E em Kotlin Multiplatform?* → mesma ideia com a biblioteca de recursos da plataforma compartilhada; o tipo selado é o que se mantém.

**O que diferencia uma resposta staff:** padronizar o tipo num módulo comum, com lint proibindo `Context` em ViewModel, e medir cobertura de tradução por tela.

🛠️ Exemplo: sem exemplo no app ainda; o contraponto é `ResourcesExample` em [`ResourcesExample.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/resources/presentation/component/ResourcesExample.kt). No app: Home → Components → Resources.

---

### 26. [Staff] Num app com 40 times, você embrulha os componentes do Material 3 num design system próprio ou deixa cada time usar direto?

**Resposta curta:** embrulho os que carregam decisão de produto ou regra que se repete (botões, linhas de seleção, diálogos, pickers, casca de navegação) e deixo passar direto os que são só layout. O wrapper existe para reduzir escolhas e fixar acessibilidade e estado. Quando só repassa parâmetros, vira custo.

**Explicação aprofundada:** a categoria mostra os dois lados. Os problemas que aparecem em vários exemplos são os que um design system resolve uma vez:
- **Semântica** (perguntas 2 a 4): `SwitchRow`, `CheckboxRow` e `RadioGroup` com a linha inteira clicável e sem descrição manual.
- **Rascunho × confirmado** (pergunta 12): pickers com `onConfirm(valor)`.
- **Âncora de menu** (pergunta 18) e **um estado só para menu e fundo** (pergunta 19).
- **Casca adaptativa** (pergunta 22).

E os wrappers de drawer mostram o risco: `ModalNavigationDrawerSlot` muda um padrão do Material (`gesturesEnabled` passa a `false`) sem motivo documentado, e isso causa o defeito da pergunta 21. Wrapper que diverge do padrão precisa justificar no KDoc.

Regras de API que eu fixaria: parâmetro `modifier` aplicado na raiz (metade dos exemplos não tem); estado controlado pelo chamador, com `remember…State` quando o estado é rico; slots (`@Composable () -> Unit`) em vez de dezenas de parâmetros; objeto `…Defaults` para cores e medidas; nenhum texto fixo; preview claro e escuro (como `ButtonsExample`).

Outro ponto do projeto: o catálogo chama funções de preview como exemplos (`content = { ModalDrawerDemoComponentPreview() }` em `NavigationDrawerTopic.kt`), e várias são públicas ou `internal` por isso. Preview é ferramenta de desenvolvimento: deveria ser `private`, e o exemplo de catálogo, um composable próprio. Em escala, isso separa "API do componente" de "demonstração".

**Follow-ups prováveis:**
- *Como garantir o contrato?* → teste por componente (semântica, estado, toque), captura de tela (o projeto já aplica `com.android.compose.screenshot`) em claro, escuro, fonte grande e RTL, e teste de arquitetura (Konsist) para as regras de API.
- *Como migrar 400 telas?* → por componente, com lint que avisa uso direto do Material onde há wrapper, painel de adoção por time e prazo; sem "big bang".
- *Quem é o dono?* → um time com CODEOWNERS no módulo e processo de contribuição: a feature propõe, o dono revisa API e acessibilidade.
- *E quando o Material muda (linha "expressive", APIs experimentais)?* → o wrapper é o ponto de absorção: a tela não usa `@OptIn` de API experimental; só o design system.

**O que diferencia uma resposta staff:** falar de governança e de custo com a mesma naturalidade que de API: versionamento, política de descontinuação, métrica de adoção, e a coragem de **não** embrulhar o que não precisa.

🛠️ Exemplo: toda a categoria; comece por `ModalNavigationDrawerSlot` em [`ModalNavigationDrawerSlot.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/navigationdrawer/presentation/component/ModalNavigationDrawerSlot.kt) e `ButtonsExample` em [`ButtonsExample.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/button/presentation/component/ButtonsExample.kt). No app: Home → Components.

---

### 27. [Staff] Code review: o que está errado?

```kotlin
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeliveryForm(viewModel: DeliveryViewModel) {
  var express by remember { mutableStateOf(false) }
  var showPicker by remember { mutableStateOf(false) }
  val dateState = rememberDatePickerState()

  Column {
    Row(
      Modifier.semantics(mergeDescendants = true) {
        contentDescription = "Entrega expressa, interruptor ${if (express) "ligado" else "desligado"}"
      },
    ) {
      Text("Entrega expressa", Modifier.clearAndSetSemantics { })
      Switch(
        checked = express,
        onCheckedChange = { express = it },
        modifier = Modifier.clearAndSetSemantics { },
      )
    }

    Button(onClick = { showPicker = true }) { Text("Escolher data") }
    Text(
      dateState.selectedDateMillis
        ?.let { SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date(it)) }
        ?: "Sem data",
    )

    if (showPicker) {
      DatePickerDialog(
        onDismissRequest = { showPicker = false },
        confirmButton = { TextButton(onClick = { showPicker = false }) { Text("OK") } },
        dismissButton = { TextButton(onClick = { showPicker = false }) { Text("Cancelar") } },
      ) { DatePicker(state = dateState) }
    }
  }
}
```

**Problemas:**
1. **Semântica apagada.** `clearAndSetSemantics { }` no `Switch` remove papel, estado e ação de clique; a linha vira texto. Só o interruptor responde ao toque, não a linha (pergunta 2).
2. **Estado escrito no texto.** "interruptor ligado/desligado" fixo no Kotlin: duplica o que o componente anunciaria, não é traduzível (pergunta 4).
3. **Data em UTC formatada no fuso local.** No Brasil mostra o dia anterior; o formatador é recriado a cada recomposição e o padrão é fixo (pergunta 11).
4. **"Cancelar" confirma.** A tela lê direto do estado do picker; os dois botões fazem o mesmo (pergunta 12).
5. **Nada sobrevive à rotação.** `express` e `showPicker` são `remember`; e `express` é dado do pedido, deveria vir do ViewModel (perguntas 1 e 13).
6. **API do composable.** Recebe o `ViewModel` inteiro (não dá para pré-visualizar nem testar sem ele) e não usa; não tem `modifier`.

**Versão corrigida:**

```kotlin
@Composable
fun DeliveryForm(
  express: Boolean,
  dateMillis: Long?,                 // início do dia em UTC, como o DatePicker entrega
  onExpressChange: (Boolean) -> Unit,
  onDateConfirmed: (Long?) -> Unit,
  modifier: Modifier = Modifier,
) {
  var showPicker by rememberSaveable { mutableStateOf(false) }
  val formatter = remember {
    DateFormat.getDateInstance(DateFormat.MEDIUM).apply { timeZone = TimeZone.getTimeZone("UTC") }
  }

  Column(modifier) {
    Row(
      Modifier
        .fillMaxWidth()
        .toggleable(value = express, role = Role.Switch, onValueChange = onExpressChange)
        .padding(horizontal = 16.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Text(stringResource(R.string.delivery_express))
      Switch(checked = express, onCheckedChange = null)
    }

    Button(onClick = { showPicker = true }) { Text(stringResource(R.string.delivery_pick_date)) }
    Text(dateMillis?.let { formatter.format(Date(it)) } ?: stringResource(R.string.delivery_no_date))

    if (showPicker) {
      DeliveryDatePickerDialog(
        initialMillis = dateMillis,
        onConfirm = { onDateConfirmed(it); showPicker = false },
        onDismiss = { showPicker = false },
      )
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DeliveryDatePickerDialog(
  initialMillis: Long?,
  onConfirm: (Long?) -> Unit,
  onDismiss: () -> Unit,
) {
  val draft = rememberDatePickerState(initialSelectedDateMillis = initialMillis) // rascunho
  DatePickerDialog(
    onDismissRequest = onDismiss,
    confirmButton = {
      TextButton(
        onClick = { onConfirm(draft.selectedDateMillis) },
        enabled = draft.selectedDateMillis != null,
      ) { Text(stringResource(android.R.string.ok)) }
    },
    dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(android.R.string.cancel)) } },
  ) { DatePicker(state = draft) }
}
```

`express` e `dateMillis` vêm do `UiState` do ViewModel; a tela que chama `DeliveryForm` é quem conhece o ViewModel. O rascunho do picker nasce e morre com o diálogo. `showPicker` é estado de UI salvável. Testes que protegem a correção: `assertIsToggleable()` na linha, o formatador com fuso `America/Sao_Paulo`, "cancelar mantém a data anterior" e restauração com `StateRestorationTester`.

🛠️ Exemplo: combina `CheckboxExample`/`SwitchExample` (perguntas 2 e 4), `DatePickerExample` (11 e 12) e `DialogExample` (13). No app: Home → Components → Switch / Date picker / Dialog.

---

**Pergunta-síntese para treinar em voz alta:** *"Desenhe a tela de agendamento de entrega de um app de varejo usado em celular, dobrável e tablet: navegação principal que troca entre barra, rail e drawer; uma lista de endereços em grupo de rádio; um switch de entrega expressa; data e hora escolhidas em pickers com cancelar de verdade; filtros em chips; confirmação num bottom sheet que vira diálogo em tela larga; e um menu de FAB com ações rápidas. Diga onde mora cada estado, o que sobrevive à rotação e à morte de processo, o que o TalkBack lê em cada controle, quais componentes entram no design system e quais testes você exigiria antes de liberar para 40 times."*
