# Layouts — Perguntas e respostas (sênior → staff)

> Leia o [`README.md`](README.md) da categoria antes: ele lista cada exemplo e o arquivo. Pratique no app (**Home → Layouts**): cada pergunta indica o exemplo que a demonstra.
> Etiquetas: **[Sênior]** domínio da API e das armadilhas · **[Staff]** design, escala (milhões de usuários), migração, observabilidade, influência na organização.
> Versões do projeto: Compose BOM 2026.11 (Compose 1.13), Kotlin 2.4, Navigation 3, Material 3 Adaptive 1.3. Este documento não traz medições. Várias perguntas partem de um **defeito real** do exemplo: o arquivo é citado e a correção é explicada.

## Índice

| # | Pergunta | Nível | Exemplo |
|---|---|---|---|
| 1 | Como a `LazyColumn` funciona por dentro? | Sênior | `ListExample` |
| 2 | `contentPadding` × `Modifier.padding` numa lista lazy | Sênior | `ListExample` |
| 3 | Para que servem `key` e `contentType`? | Sênior | `ListExample`, `VisibilityTrackingExample` |
| 4 | Como a `FlowRow` distribui e quebra os itens? | Sênior | `FlowExample`, previews de `FlowRowExample.kt` |
| 5 | `FlowRow` × `LazyVerticalGrid` × `LazyRow` | Sênior | `FlowExample` |
| 6 | O exemplo "Flex Box" usa `FlowRow`. O que o `FlexBox` de verdade acrescenta? | Staff | `FlexBoxExample` |
| 7 | Como `GridCells.Adaptive` calcula as colunas? | Sênior | `AdaptiveGridExample` |
| 8 | O que o `ListDetailPaneScaffold` resolve e o que falta no exemplo? | Sênior | `AdaptiveExample` |
| 9 | Qual a sua estratégia de layout adaptativo para um app inteiro? | Staff | `AdaptiveExample`, `AdaptiveGridExample` |
| 10 | O que `IntrinsicSize.Min` e `Max` fazem? O exemplo está certo? | Sênior | `IntrinsicExample` |
| 11 | Medidas intrínsecas quebram a regra de medir uma vez? Quanto custam? | Staff | `IntrinsicExample` |
| 12 | Como escrever um layout customizado? | Sênior | sem exemplo no app ainda |
| 13 | `Layout` × `Modifier.layout` × `SubcomposeLayout` × `BoxWithConstraints` | Staff | sem exemplo no app ainda |
| 14 | Dois modifiers de tamanho na mesma cadeia: qual vence? | Sênior | `BoxItem` |
| 15 | Como funciona o `ConstraintLayout` em Compose? | Sênior | `ConstraintsExample` |
| 16 | Quando `ConstraintLayout` vale a pena em Compose? | Staff | `ConstraintsExample` |
| 17 | O que é uma alignment line? `Alignment.Bottom` alinha pela baseline? | Sênior | `AlignmentLinesExample` |
| 18 | Como criar e propagar uma alignment line própria? | Staff | sem exemplo no app ainda |
| 19 | `derivedStateOf` × `snapshotFlow` para observar itens visíveis | Sênior | `VisibilityTrackingExample` |
| 20 | Como medir impressões de itens em escala? | Staff | `VisibilityTrackingExample` |
| 21 | O exemplo de ordem de modifiers mostra alguma diferença? | Sênior | `ModifierOrderExample` |
| 22 | Como `Modifier.weight` divide o espaço? | Sênior | sem exemplo no app ainda (só anotação) |
| 23 | `contentDescription` em todo nó melhora a acessibilidade? | Staff | `AlignmentLinesExample`, `FlexBoxExample`, `VisibilityTrackingExample` |
| 24 | Code review: barra de filtros com `FlowRow` | Staff | `FlowRowExample.kt`, `BoxItem.kt` |

---

### 1. [Sênior] Como a `LazyColumn` funciona por dentro e por que ela aguenta listas grandes?

**Resposta curta:** ela só **compõe** os itens que cabem na área visível (mais alguns de antecedência). O bloco `items(...)` não emite UI: ele registra uma fábrica de itens. Durante a medição, a lista pede a composição de cada item necessário, mede, posiciona e descarta os que saíram da tela, guardando alguns para reuso.

**Explicação aprofundada:** numa `Column`, todo o conteúdo é composto, medido e desenhado de uma vez. Na `LazyColumn`, o conteúdo é uma DSL (`LazyListScope`), não um bloco `@Composable`: por isso não dá para pôr um `Text` solto ali, só dentro de `item { }`/`items { }`. A composição de cada item acontece durante a fase de layout (subcomposição), o que permite decidir quantos itens compor a partir do espaço disponível. Entre um frame e outro, a lista compõe com antecedência os próximos itens na direção da rolagem (prefetch).

Consequências práticas:
- a lista precisa de tamanho máximo **finito** no eixo de rolagem (ver Foundation, pergunta 8);
- `remember` dentro de um item se perde quando o item sai da tela; o que precisa sobreviver vai em `rememberSaveable` ou sobe para o estado da tela;
- o tamanho total do conteúdo não é conhecido: é estimado.

No `ListExample`, a lista tem 20 itens e o modifier `fillMaxSize()`; funciona porque a galeria a hospeda numa `Box` com altura limitada. Um detalhe do exemplo: `val items = List(20) { "Item ${it + 1}" }` está fora de `remember`, então a lista de dados é recriada a cada recomposição de `ListExample`. Aqui é inofensivo (o composable não tem estado que o recomponha), mas é um hábito a evitar: dados vêm por parâmetro ou ficam em `remember`, como faz o `VisibilityTrackingExample`.

**Follow-ups prováveis:**
- *Como rolar até um item por código?* → `rememberLazyListState()` e `scrollToItem`/`animateScrollToItem` dentro de uma corrotina.
- *`stickyHeader`?* → item que fica fixo no topo enquanto a seção dele está visível.

**O que diferencia uma resposta staff:** explicar que "lazy" troca custo de primeira composição por custo durante a rolagem, e que por isso a medição relevante é a de frames na rolagem em build de release, com Baseline Profile.

🛠️ Exemplo: `ListExample` em [`ListExamples.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/lists/presentation/component/ListExamples.kt). No app: Home → Layouts → Lists.

---

### 2. [Sênior] O `ListExample` usa `Modifier.padding(8.dp)` na `LazyColumn`. Qual a diferença para `contentPadding`?

**Resposta curta:** `Modifier.padding` encolhe a **janela** da lista: o conteúdo é cortado 8 dp antes da borda ao rolar. `contentPadding` mantém a janela inteira e põe o espaço em volta do **conteúdo**: o primeiro e o último item ganham o respiro, e durante a rolagem os itens passam por baixo dessa faixa.

**Explicação aprofundada:** a diferença aparece em três situações:
- **Edge-to-edge:** para a lista rolar por baixo da barra de navegação do sistema e ainda deixar o último item acessível, o espaço da barra tem que ser `contentPadding`, não padding no modifier.
- **Botão flutuante:** o último item precisa de espaço extra no fim para não ficar coberto: `contentPadding = PaddingValues(bottom = …)`.
- **Efeito de fim de rolagem e corte:** com `Modifier.padding`, o item "some" no meio da tela, a 8 dp da borda.

O espaço **entre** itens é um terceiro conceito: `verticalArrangement = Arrangement.spacedBy(4.dp)`, que o exemplo usa corretamente. Fazer isso com `padding(bottom = …)` em cada item deixa espaço sobrando depois do último.

Há ainda a ordem dos modifiers no exemplo: `fillMaxSize().padding(8.dp).testTag("ExampleList")`. O `testTag` no fim funciona, porque semântica não depende da posição na cadeia.

**Follow-ups prováveis:**
- *`Scaffold` entrega `innerPadding`. Onde aplico?* → como `contentPadding` da lista (somado ao seu), não como `Modifier.padding`, se a intenção é rolar por baixo das barras.
- *`verticalArrangement` faz algo além de espaçar?* → quando o conteúdo é menor que a janela, ele decide onde o conteúdo fica (ex.: `Arrangement.Bottom` numa tela de chat).

**O que diferencia uma resposta staff:** padronizar isso no esqueleto de tela do design system (um scaffold que já entrega os insets como `contentPadding`), porque é um erro que cada time repete.

🛠️ Exemplo: `ListExample` em [`ListExamples.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/lists/presentation/component/ListExamples.kt). No app: Home → Layouts → Lists.

---

### 3. [Sênior] Para que servem `key` e `contentType` em `items(...)`?

**Resposta curta:** `key` dá ao item uma identidade que não depende da posição: o estado do item (`remember`, animações, foco) acompanha o dado quando a lista muda, e a posição de rolagem fica ancorada no item. `contentType` diz quais itens têm a mesma estrutura, para que a composição de um item que saiu possa ser reaproveitada por outro do mesmo tipo.

**Explicação aprofundada:** o projeto tem os dois casos lado a lado:
- `ListExample`: `items(items) { item -> … }`, sem `key`. A identidade é o índice. Se um item for inserido no topo, todos os índices mudam: cada posição passa a mostrar outro dado e o estado lembrado por posição fica com o item errado.
- `VisibilityTrackingExample` e `AdaptiveGridExample`: `key = { _, value -> value }` e `key = { it }`. A chave é o próprio texto, o que só é válido porque os textos são únicos ("Registo 1" … "Registo 160"). Com dados reais use o id do domínio. Chaves duplicadas lançam exceção em tempo de execução.

Regras da chave: única na lista, estável entre atualizações e de um tipo que possa ser salvo em `Bundle` no Android (número, `String`, `Parcelable`), porque a lista a usa para restaurar a posição de rolagem.

`key` também é pré-requisito para `Modifier.animateItem()` (animação de inserção, remoção e reordenação).

**Follow-ups prováveis:**
- *Usar o índice como `key` resolve?* → não: é o mesmo que não ter chave.
- *E `hashCode()` do objeto?* → colisões e instabilidade (muda quando um campo muda). Use o id.
- *Quando `contentType` importa?* → listas heterogêneas (cabeçalho, anúncio, produto). Com um único tipo, o padrão já basta.

**O que diferencia uma resposta staff:** exigir no contrato com o backend um id estável por item (inclusive em listas paginadas e em itens "sintéticos" como separadores de data), porque sem ele não há chave correta possível no cliente.

🛠️ Exemplo: `ListExample` em [`ListExamples.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/lists/presentation/component/ListExamples.kt) (sem `key`) e `VisibilityTrackingExample` em [`VisibilityTrackingExample.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/visibilitytracking/presentation/component/VisibilityTrackingExample.kt) (com `key`). No app: Home → Layouts → Lists / Visibility tracking.

---

### 4. [Sênior] Como a `FlowRow` distribui os itens? O que controlam `horizontalArrangement` e `verticalArrangement`?

**Resposta curta:** ela coloca os itens em sequência no eixo horizontal e, quando o próximo não cabe, começa uma nova linha. `horizontalArrangement` distribui os itens **dentro de cada linha**; `verticalArrangement` distribui **as linhas** na altura do contêiner. A altura de cada linha é a do item mais alto dela.

**Explicação aprofundada:** o tópico tem um conjunto de previews parametrizados que vale abrir no Android Studio:
- `FlowRowArrangement` + `ProviderHorizontalArrangement` (em `FlowRowExample.kt`): as seis opções horizontais (`Start`, `Center`, `End`, `SpaceBetween`, `SpaceAround`, `SpaceEvenly`). Como cada linha tem um número diferente de itens, `SpaceBetween` produz espaços diferentes de uma linha para outra.
- `FlowRowBoxItemsVerticalArrangement` + `ProviderVerticalArrangement` (em `FlowRowVerticalArrangement.kt`): `Top`, `Center`, `Bottom`. O efeito só é visível porque a `FlowRow` tem `fillMaxSize()`: sem sobra de altura, as três opções dão o mesmo resultado.
- `BoxItemsDifferentHeight` (em `BoxItem.kt`): itens de alturas diferentes na mesma linha. O alinhamento de cada item dentro da linha vem do parâmetro `itemVerticalAlignment` (o padrão é o topo).

Outros controles: `maxItemsInEachLine` (força a quebra depois de N itens), `maxLines`, `Modifier.weight` dentro da `FlowRow` (divide a **sobra da linha** entre os itens com peso daquela linha) e `Modifier.fillMaxRowHeight()` (o item ocupa a altura da linha).

Dois detalhes do código do projeto:
- `FlowExample` usa `spacedBy(8.dp)` nos dois eixos, a forma recomendada. Já `ChipItem` (em `FlowRowExample.kt`) embute `Modifier.padding(end = 4.dp)` em cada chip: o espaço passa a pertencer ao filho e sobra depois do último (ver pergunta 24).
- `FlowExamples.kt` e `FlexBoxExample.kt` anotam `@OptIn(ExperimentalLayoutApi::class)`; `FlowRowExample.kt` usa `FlowRow` sem opt-in e compila. Ou seja: na versão do projeto a `FlowRow` básica não exige mais opt-in, e as anotações são desnecessárias.

**Follow-ups prováveis:**
- *E na vertical?* → `FlowColumn`: preenche colunas e quebra para a próxima coluna.
- *A `FlowRow` é lazy?* → não: compõe e mede todos os filhos.
- *Só três dos previews estão na galeria. Por quê?* → os previews com `@PreviewParameter` recebem argumento e não podem ser chamados sem ele; a galeria liga `FlowExample`, `FlowRowSimpleUsageExamplePreview`, `BasicFlowRow` e `FlowRowArrangementSpacedByDpValue`.

**O que diferencia uma resposta staff:** usar `PreviewParameterProvider`, como o projeto faz, para documentar variações de um componente do design system e reaproveitar os mesmos previews como testes de screenshot.

🛠️ Exemplo: `FlowExample` em [`FlowExamples.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/flowlayout/presentation/component/FlowExamples.kt); previews em [`FlowRowExample.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/flowlayout/presentation/component/FlowRowExample.kt) e [`FlowRowVerticalArrangement.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/flowlayout/presentation/component/FlowRowVerticalArrangement.kt). No app: Home → Layouts → Flow layout.

---

### 5. [Sênior] Para uma lista de etiquetas, quando usar `FlowRow`, `LazyVerticalGrid` ou `LazyRow`?

**Resposta curta:** `FlowRow` quando são poucos itens de larguras diferentes e todos devem aparecer, quebrando linha. `LazyRow` quando devem ficar numa linha só, rolando para o lado. `LazyVerticalGrid` quando são muitos itens em colunas alinhadas.

**Explicação aprofundada:**

| | `FlowRow` | `LazyRow` | `LazyVerticalGrid` |
|---|---|---|---|
| Compõe | todos os itens | só os visíveis | só os visíveis |
| Largura do item | a do conteúdo | a do conteúdo | a da coluna |
| Altura do contêiner | cresce com as linhas | a do item mais alto visível | precisa de limite |
| Dentro de scroll vertical | sim | sim | não, sem altura limitada |

No `FlowExample` são dez `SuggestionChip`: `FlowRow` é a escolha natural. O risco é a quantidade crescer. Cem etiquetas vindas do backend empurram o resto da tela para baixo e compõem cem chips de uma vez. Nesse caso: limitar a quantidade com um item "+N" que expande (ou `maxLines` na `FlowRow`), ou trocar por `LazyRow`.

**Follow-ups prováveis:**
- *Posso pôr uma `FlowRow` como item de uma `LazyColumn`?* → sim: ela mede o próprio conteúdo e tem altura definida.
- *E chips que precisam ter a mesma largura?* → aí é grade, não fluxo.

**O que diferencia uma resposta staff:** perguntar o limite dos dados antes de escolher o contêiner, e registrar a decisão no contrato ("no máximo 12 filtros; acima disso, a API devolve os 12 mais usados").

🛠️ Exemplo: `FlowExample` em [`FlowExamples.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/flowlayout/presentation/component/FlowExamples.kt). No app: Home → Layouts → Flow layout.

---

### 6. [Staff] O exemplo "Flex Box" do app é implementado com `FlowRow`. Isso é flexbox? O que a API `FlexBox` acrescenta e como você decidiria adotá-la?

**Resposta curta:** não é. `FlowRow` cobre a parte de **quebra de linha** do flexbox do CSS. Faltam as propriedades por item (crescer, encolher, tamanho base, ordem, alinhamento individual). Compose 1.13, que o projeto usa, traz um layout `FlexBox` em `androidx.compose.foundation.layout` com esses conceitos. A adoção depende do estado da API (recente) e de haver um caso que `Row`, `weight` e `FlowRow` não resolvem.

**Explicação aprofundada:** o arquivo [`FlexBoxExample.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/flexbox/presentation/component/FlexBoxExample.kt) tem um KDoc "TODO estudar" dizendo que `FlowRow`/`FlowColumn` substituem os cenários de flexbox com quebra, e o texto na tela diz o mesmo. Era a orientação antes de existir uma API própria. Na versão do projeto ela existe: `FlexBox(modifier, config) { … }`, com a configuração do contêiner (direção, quebra, `justifyContent`, `alignItems`, `alignContent`, espaçamento com `gap`) e, por filho, `Modifier.flex { grow(…); shrink(…); basis(…); order(…); alignSelf(…) }`. Esses nomes foram conferidos nas classes da versão 1.13 em uso; antes de escrever código, confira a assinatura exata e se a API exige opt-in experimental nessa versão.

O que muda em relação ao que já existia:

| Conceito do flexbox | Antes | Com `FlexBox` |
|---|---|---|
| Quebra de linha | `FlowRow` | `wrap` |
| Crescer para ocupar a sobra | `Modifier.weight` | `grow` |
| **Encolher** proporcionalmente quando falta espaço | sem equivalente direto | `shrink` |
| Tamanho base antes de crescer/encolher | `width` + `weight` (aproximação) | `basis` |
| Ordem visual diferente da do código | reordenar no código | `order` |

Outros dois problemas do arquivo: a função `rememberList()` tem nome de API `remember…`, mas é uma função comum que cria uma lista nova a cada recomposição (não é `@Composable` nem usa `remember`); e os chips recebem um `contentDescription` que substitui o rótulo (ver pergunta 23).

**Follow-ups prováveis:**
- *`order` muda a ordem de leitura do TalkBack?* → trate como risco: ordem visual diferente da ordem do código é a origem clássica de leitura e foco fora de ordem. Verifique com leitor de tela e navegação por teclado antes de usar.
- *Vale migrar as `FlowRow` existentes?* → não por si só. Migra-se quando há um requisito que a API atual não atende.

**O que diferencia uma resposta staff:** critério de adoção de API recente num app grande: encapsular num componente próprio, limitar a poucos usos até a API estabilizar, cobrir com teste de screenshot e ter um plano de volta. E corrigir a documentação interna: um exemplo chamado "Flex Box" que usa outra coisa ensina o time errado.

🛠️ Exemplo: `FlexBoxExample` em [`FlexBoxExample.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/flexbox/presentation/component/FlexBoxExample.kt). No app: Home → Layouts → FlexBox.

---

### 7. [Sênior] Como `GridCells.Adaptive(minSize = 120.dp)` decide quantas colunas mostrar?

**Resposta curta:** ele calcula quantas colunas de pelo menos 120 dp cabem na largura disponível, já contando o espaçamento entre elas, e divide a sobra igualmente. As colunas ficam com 120 dp ou mais, nunca menos (com o mínimo de uma coluna).

**Explicação aprofundada:** a conta é `colunas = (largura + espaçamento) / (minSize + espaçamento)`, arredondada para baixo e com piso de 1. A largura considerada é a do conteúdo, já descontado o `contentPadding`. No `AdaptiveGridExample`, o espaçamento é 8 dp e o `contentPadding` é 8 dp de cada lado. Por exemplo, com 360 dp de largura para a grade: sobram 344 dp de conteúdo; (344 + 8) / (120 + 8) = 2,75 → 2 colunas de 168 dp. Com 600 dp: (584 + 8) / 128 = 4,6 → 4 colunas de 140 dp. (Contas feitas sobre a fórmula, não medidas no aparelho.)

O que isso dá de graça: girar o aparelho, abrir um dobrável ou redimensionar a janela muda o número de colunas sem nenhuma checagem de tamanho de tela no código. O KDoc do exemplo faz o contraste com `GridCells.Fixed`, usado em Foundation.

Detalhes do exemplo:
- `List(24) { … }` fora de `remember`, como no `ListExample` (pergunta 1).
- As células não têm altura nem proporção definidas: ficam com a altura do texto. Num catálogo real, `aspectRatio` ou altura mínima.
- A grade tem `height(220.dp)` fixo, pelo motivo da pergunta 8 de Foundation.

**Follow-ups prováveis:**
- *E se eu quiser colunas de largura exata?* → `GridCells.FixedSize(120.dp)`: a sobra vira espaço distribuído pelo `horizontalArrangement`.
- *Como escolher o `minSize`?* → pelo conteúdo: a menor largura em que o card ainda fica legível com fonte ampliada.

**O que diferencia uma resposta staff:** preferir regras baseadas no espaço disponível (como esta) a regras baseadas no tipo de aparelho, porque só as primeiras continuam certas em multi-janela e em painéis lado a lado.

🛠️ Exemplo: `AdaptiveGridExample` em [`AdaptiveGridExample.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/adaptive/presentation/component/AdaptiveGridExample.kt). No app: Home → Layouts → Adaptive.

---

### 8. [Sênior] O que o `ListDetailPaneScaffold` resolve? O que falta no `AdaptiveExample` para ele ser usado num produto?

**Resposta curta:** ele mostra lista e detalhe **lado a lado** quando há largura e **um de cada vez** quando não há, com o mesmo código. O navegador (`rememberListDetailPaneScaffoldNavigator`) guarda qual painel é o destino atual e a chave do conteúdo. No exemplo faltam: integração com o botão voltar, `AnimatedPane` em volta dos painéis e levar em conta o espaço real em que o scaffold é exibido.

**Explicação aprofundada:** o exemplo passa `directive = navigator.scaffoldDirective` (quantos painéis cabem, calculado a partir das informações da janela) e `value = navigator.scaffoldValue` (o estado atual de cada painel: expandido ou oculto). O botão chama `navigator.navigateTo(ListDetailPaneScaffoldRole.Detail, 1)`, uma função `suspend`, por isso o `rememberCoroutineScope()`. O painel de detalhe lê `navigator.currentDestination?.contentKey`.

O que falta ou merece revisão:
1. **Voltar do sistema.** `ListDetailPaneScaffold` não trata o gesto de voltar. Em tela estreita, depois de "Go to Detail", voltar pelo sistema não retorna à lista do exemplo: quem trata é a navegação do app, que sai da tela. A biblioteca oferece `NavigableListDetailPaneScaffold` (no artefato de navegação do Material 3 Adaptive), que integra o voltar e a animação preditiva. Como o app usa Navigation 3 e já tem a dependência `adaptive-navigation3`, a alternativa é deixar a própria pilha de navegação decidir os painéis (estratégia de cena lista-detalhe), em vez de um navegador separado dentro da tela.
2. **`AnimatedPane`.** Os painéis são `Column` direto. A forma documentada é envolver o conteúdo de cada painel em `AnimatedPane { … }`, que cuida das transições de entrada e saída.
3. **Janela × contêiner.** O exemplo não tem `fullScreenSlide = true` no catálogo, então é exibido dentro de um cartão da galeria, mais estreito que a janela. A diretiva padrão é calculada pela **janela**: num tablet, o scaffold pode dividir em dois painéis um espaço que não é a janela inteira.
4. **Detalhe sem seleção.** Em tela larga o detalhe aparece logo de início com `contentKey` nulo: o texto mostra "Detail Pane: null". Um produto precisa de um estado vazio ("selecione um item").
5. **Ordem dos modifiers nos painéis:** `fillMaxSize().padding(16.dp).background(…)` pinta o fundo só **dentro** do padding. Se a intenção era fundo no painel todo, `background` vem antes de `padding`.

**Follow-ups prováveis:**
- *O estado do navegador sobrevive à rotação?* → o navegador criado por `rememberListDetailPaneScaffoldNavigator` é salvo e restaurado; o tipo da chave de conteúdo precisa ser salvável (aqui, `Int`).
- *E um terceiro painel?* → `extraPane`, ou `SupportingPaneScaffold` quando o segundo painel é complementar e não um detalhe.

**O que diferencia uma resposta staff:** decidir **onde mora a navegação**: ter dois sistemas (a pilha do app e o navegador do scaffold) exige regras claras de quem trata o voltar, o deep link e a restauração de estado. Em escala, unifica-se.

🛠️ Exemplo: `AdaptiveExample` em [`AdaptiveExamples.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/adaptive/presentation/component/AdaptiveExamples.kt). No app: Home → Layouts → Adaptive.

---

### 9. [Staff] Você herda um app feito só para celular em retrato e precisa torná-lo adaptativo (tablet, dobrável, janela redimensionável). Qual é a estratégia?

**Resposta curta:** três níveis de decisão, cada um com a fonte de informação certa. **Estrutura do app** (barra inferior × trilho lateral, um × dois painéis) decide pela classe de tamanho da **janela**. **Componentes** decidem pelo **espaço que receberam** (colunas adaptativas, `FlowRow`, `weight`). E o **estado** (seleção, rolagem, texto digitado) precisa sobreviver a toda mudança de tamanho. Nunca decidir por "é tablet?" nem por orientação.

**Explicação aprofundada:**
- **Nível de janela:** as classes de tamanho de janela (largura compacta, média, expandida) vêm das informações da janela atual, não do tamanho físico do aparelho: um tablet com o app em metade da tela é "compacto". Os scaffolds adaptativos do Material 3 (`ListDetailPaneScaffold` do `AdaptiveExample`, o scaffold de navegação adaptativa) já consomem isso.
- **Nível de componente:** um card não deve perguntar o tamanho da janela, porque pode estar num painel de detalhe com um terço da tela. `GridCells.Adaptive` (o `AdaptiveGridExample`) é o modelo: a regra depende da largura recebida. `BoxWithConstraints` permite escolher outro conteúdo conforme o espaço, com o custo de subcomposição (pergunta 13).
- **Estado:** redimensionar a janela e dobrar o aparelho são mudanças de configuração. Seleção e posição de rolagem em `rememberSaveable`/ViewModel; o item selecionado é um **id**, não um índice nem uma referência de tela.
- **Entrada:** tela grande costuma ter teclado e mouse: foco visível, ordem de foco, atalhos, hover.

Plano de migração num app grande:
1. Remover as travas (orientação fixa, atividade não redimensionável) em telas piloto e listar o que quebra.
2. Trocar a estrutura de navegação por uma adaptativa (maior ganho com menor risco).
3. Priorizar jornadas por uso em tela grande; aplicar lista-detalhe onde houver.
4. Telas restantes: limitar a largura máxima do conteúdo e centralizar, em vez de esticar.
5. Matriz de previews e de testes de screenshot por largura, para que regressões apareçam no PR.

**Follow-ups prováveis:**
- *Dobradiça?* → as informações de postura da janela indicam dobra e estado (meio aberto); os scaffolds adaptativos já evitam a dobra ao dividir painéis.
- *Como priorizar?* → dados de produção: sessões por classe de largura, avaliações por tipo de aparelho, e as diretrizes de qualidade para telas grandes da loja.

**O que diferencia uma resposta staff:** tratar como programa, não como tarefa: critérios de qualidade por nível, donos por jornada, métrica de adoção, e o design system entregando os blocos adaptativos para que 40 times não reinventem pontos de quebra.

🛠️ Exemplo: `AdaptiveExample` em [`AdaptiveExamples.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/adaptive/presentation/component/AdaptiveExamples.kt) e `AdaptiveGridExample` em [`AdaptiveGridExample.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/adaptive/presentation/component/AdaptiveGridExample.kt). No app: Home → Layouts → Adaptive.

---

### 10. [Sênior] O que `Modifier.width(IntrinsicSize.Min)` e `IntrinsicSize.Max` fazem? O `IntrinsicExample` demonstra o que a descrição dele diz?

**Resposta curta:** eles perguntam ao conteúdo "qual a menor largura em que você ainda se desenha corretamente?" (`Min`) ou "qual a largura a partir da qual mais espaço não ajuda?" (`Max`) e fixam a largura nesse valor. O exemplo usa `Min` com textos, mas o que a descrição promete ("a largura é definida pelo texto mais longo") é o comportamento de `Max`.

**Explicação aprofundada:** para um `Text`, a largura intrínseca **mínima** é a da **palavra mais larga** (o texto pode quebrar em qualquer espaço); a **máxima** é a do texto inteiro em uma linha. Para uma `Column`, cada uma delas é o maior valor entre os filhos.

No [`IntrinsicExamples.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/intrinsics/presentation/component/IntrinsicExamples.kt):

```kotlin
Column(modifier = Modifier.padding(16.dp).width(IntrinsicSize.Min)) {
    Text("Short", Modifier.fillMaxWidth()…)
    Text("Much longer text that defines the width", Modifier.fillMaxWidth()…)
}
```

Com `IntrinsicSize.Min`, a coluna fica com a largura da palavra mais larga (mais o padding dos textos), e a frase longa quebra em várias linhas, uma ou duas palavras por linha. O texto diz "that defines the width" e o catálogo diz "Width defined by children": para a coluna ter a largura da frase inteira em uma linha, o correto é `width(IntrinsicSize.Max)`. Nos dois casos o `fillMaxWidth()` dos filhos faz o texto curto esticar até a largura da coluna, que é a parte do exemplo que funciona como pretendido. O teste em `FoundationShowcaseTest` só verifica que os dois textos estão na tela, então não percebe a diferença.

O caso clássico de `Min` é outro: `Row(Modifier.height(IntrinsicSize.Min))` com dois textos e um divisor vertical com `fillMaxHeight()` entre eles. Sem o modifier, o divisor estica a linha até a altura máxima disponível; com ele, a linha fica com a altura do texto mais alto e o divisor acompanha.

**Follow-ups prováveis:**
- *Por que não usar só `fillMaxWidth` nos filhos?* → sem o intrínseco, a coluna recebe a largura máxima do pai e os filhos esticam até ela, não até o maior irmão.
- *Funciona em `LazyColumn`?* → não: itens lazy não existem antes da medição, não há como perguntar o tamanho deles.

**O que diferencia uma resposta staff:** apontar que um teste de geometria (largura da coluna igual à largura do texto longo) teria pego o engano, e que exemplo de documentação com erro custa mais que código de produção com erro, porque é copiado.

🛠️ Exemplo: `IntrinsicExample` em [`IntrinsicExamples.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/intrinsics/presentation/component/IntrinsicExamples.kt). No app: Home → Layouts → Intrinsics.

---

### 11. [Staff] Se o Compose só mede cada filho uma vez, como as medidas intrínsecas funcionam? Quanto custam e onde não funcionam?

**Resposta curta:** a consulta intrínseca **não é uma medição**: é uma pergunta separada ("que largura você teria com esta altura?") que percorre a subárvore e devolve um número, sem produzir um resultado de medição. Depois vem a medição normal, uma vez. O custo é esse percurso extra; ele pesa quando há consultas aninhadas ou repetidas em cada item de lista. Não funciona em layouts que compõem durante a medição.

**Explicação aprofundada:** cada layout responde a quatro perguntas: largura mínima e máxima para uma altura dada, altura mínima e máxima para uma largura dada. `Row` e `Column` respondem combinando as respostas dos filhos; `Text` responde calculando o parágrafo. Para `Text`, a consulta envolve trabalho de layout de texto, que é a parte cara, embora haja cache.

Onde vira problema:
- **Aninhamento:** um layout com `IntrinsicSize` dentro de outro com `IntrinsicSize` faz a consulta de fora percorrer a de dentro, e depois a de dentro repete a própria. Em profundidade, o trabalho se multiplica.
- **Listas:** a consulta em cada item, a cada item novo que entra na tela durante a rolagem.
- **Layouts customizados:** a implementação padrão das funções intrínsecas de um `MeasurePolicy` é uma aproximação baseada na própria lógica de medição. Se o layout tem regra própria, convém sobrescrever `minIntrinsicWidth`, `maxIntrinsicHeight` etc.; senão, usado dentro de um `IntrinsicSize`, ele pode responder errado.
- **Subcomposição:** `BoxWithConstraints`, layouts lazy e outros baseados em `SubcomposeLayout` só compõem os filhos durante a medição, então não têm o que consultar antes. A consulta não é suportada e, conforme o caso, falha em tempo de execução.

Alternativas quando o intrínseco pesa: um `Layout` customizado que mede os filhos em ordem e usa o tamanho do primeiro para decidir as constraints do segundo (uma passada, sem consulta), ou `SubcomposeLayout` quando o **conteúdo** depende da medida.

**Follow-ups prováveis:**
- *Como saber se é o gargalo?* → trace com as seções de medida/layout: aparece como tempo de medição concentrado no nó com o intrínseco. Sem trace, é palpite.
- *`IntrinsicSize` muda quando a fonte do usuário muda?* → sim, é recalculado: é uma vantagem sobre tamanho fixo.

**O que diferencia uma resposta staff:** não proibir a ferramenta. Uma consulta intrínseca numa tela é irrelevante; a regra útil para o time é "não em item de lista sem medir" e "componente do design system com layout customizado implementa os intrínsecos".

🛠️ Exemplo: `IntrinsicExample` em [`IntrinsicExamples.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/intrinsics/presentation/component/IntrinsicExamples.kt). No app: Home → Layouts → Intrinsics.

---

### 12. [Sênior] Como você escreve um layout customizado em Compose? Quais são as regras?

**Resposta curta:** com o composable `Layout(content, modifier) { measurables, constraints -> … }`. Três passos: medir cada filho (`measurable.measure(constraints)` devolve um `Placeable`), decidir o próprio tamanho com `layout(width, height) { … }` e, dentro desse bloco, posicionar cada filho com `place`/`placeRelative`. Regras: medir cada filho no máximo uma vez, respeitar as constraints recebidas e não ler estado desnecessário na fase errada.

**Explicação aprofundada:** o tópico "Custom layout" do app só tem uma anotação com o link da documentação ([`CustomLayouts.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/customlayout/presentation/component/CustomLayouts.kt)); ainda não há exemplo executável. O esqueleto de uma coluna simples:

```kotlin
@Composable
fun SimpleColumn(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Layout(content = content, modifier = modifier) { measurables, constraints ->
        val childConstraints = constraints.copy(minWidth = 0, minHeight = 0)
        val placeables = measurables.map { it.measure(childConstraints) }
        val width = placeables.maxOfOrNull { it.width } ?: 0
        val height = placeables.sumOf { it.height }
        layout(
            width = constraints.constrainWidth(width),
            height = constraints.constrainHeight(height),
        ) {
            var y = 0
            placeables.forEach { placeable ->
                placeable.placeRelative(x = 0, y = y)
                y += placeable.height
            }
        }
    }
}
```

Pontos que o entrevistador costuma cobrar:
- **Constraints dos filhos:** repassar as constraints do pai sem zerar o mínimo força todo filho a ter pelo menos o tamanho mínimo do pai.
- **Tamanho próprio dentro das constraints:** `constrainWidth`/`constrainHeight` (ou `coerceIn`). Um layout que devolve tamanho fora das constraints é posicionado de forma inesperada pelo pai.
- **`placeRelative` × `place`:** o primeiro espelha em RTL.
- **Dados por filho:** para algo como `weight`, um modifier de dados do pai (`ParentDataModifier`) lido em `measurable.parentData`, ou `Modifier.layoutId` para identificar filhos.
- **Fases:** estado lido no bloco de medição invalida só o layout; lido no bloco de posicionamento, só o posicionamento. É a forma de animar posição sem recompor.

**Follow-ups prováveis:**
- *O que acontece se eu medir um filho duas vezes?* → exceção em tempo de execução.
- *E se o filho for maior do que cabe?* → ele mede o que as constraints permitirem; se o layout quiser deixá-lo transbordar, mede com constraints mais largas e posiciona assim mesmo; o desenho transborda (sem recorte, por padrão).

**O que diferencia uma resposta staff:** saber quando **não** escrever: a maior parte dos casos sai com `Row`/`Column`/`Box` e modifiers. Layout customizado em design system vem com implementação de intrínsecos, teste de RTL, teste com zero e com muitos filhos, e documentação das constraints que ele impõe.

🛠️ Exemplo: sem exemplo no app ainda (só a anotação em [`CustomLayouts.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/customlayout/presentation/component/CustomLayouts.kt)). No app: Home → Layouts → Custom layout.

---

### 13. [Staff] `Layout`, `Modifier.layout`, `SubcomposeLayout` e `BoxWithConstraints`: quando usar cada um e qual o custo?

**Resposta curta:** `Modifier.layout` para alterar medida ou posição de **um** elemento. `Layout` para organizar **vários** filhos com regra própria. `SubcomposeLayout` quando **o que compor** depende de uma medição feita antes. `BoxWithConstraints` é um `SubcomposeLayout` pronto para o caso "escolher o conteúdo conforme o espaço". Os dois últimos custam mais porque compõem durante a fase de layout.

**Explicação aprofundada:**

| Ferramenta | Pergunta que responde | Custo |
|---|---|---|
| `Modifier.layout { measurable, constraints -> }` | "quero este elemento medido ou deslocado de outro jeito" | o de um modifier de layout |
| `Layout` | "quero posicionar estes filhos com a minha regra" | o de um nó de layout |
| `SubcomposeLayout` | "só sei o que compor depois de medir outra parte" | composição dentro do layout; sem suporte a intrínsecos |
| `BoxWithConstraints` | "mostro A ou B conforme a largura disponível" | idem |

O erro frequente é usar `BoxWithConstraints` para o que não precisa dele. Para **dimensionar** conforme o espaço (ocupar 50% da largura, proporção fixa, colunas adaptativas), bastam `fillMaxWidth(0.5f)`, `aspectRatio`, `weight`, `GridCells.Adaptive`. Para ler o tamanho depois de medido e usá-lo no desenho, o próprio escopo de desenho já informa o tamanho. `BoxWithConstraints` é para trocar a **estrutura** do conteúdo.

Outro antipadrão que a pergunta costuma trazer: usar `onSizeChanged`/`onGloballyPositioned` para guardar um tamanho em estado e usá-lo para dimensionar outro composable. Isso produz um frame com o tamanho errado seguido de uma recomposição com o certo. Quando um filho depende do tamanho de outro, a solução é um `Layout` que mede um e depois o outro, na mesma passada.

**Follow-ups prováveis:**
- *`Scaffold` usa qual?* → subcomposição: mede as barras antes de compor o conteúdo com o padding correto.
- *Posso animar a posição em `Modifier.layout`?* → sim, lendo o valor animado dentro do bloco: só o layout é refeito, sem recomposição. Para simples deslocamento, `offset { }`.

**O que diferencia uma resposta staff:** uma regra de decisão ensinável ao time ("o conteúdo muda ou só o tamanho muda?") e a atenção ao custo composto: `BoxWithConstraints` dentro de cada item de uma lista lazy é subcomposição dentro de subcomposição.

🛠️ Exemplo: sem exemplo no app ainda. O tópico relacionado é Home → Layouts → Custom layout.

---

### 14. [Sênior] Em `BoxItem`, o chamador passa `Modifier.width(50.dp).height(48.dp)` e o componente termina a cadeia com `.height(48.dp)`. Se o chamador passar `height(100.dp)`, qual altura vence?

**Resposta curta:** a do chamador. Na cadeia, o modifier de tamanho que vem **primeiro** fixa as constraints, e o que vem depois precisa obedecê-las: o `height(48.dp)` do fim é ajustado para caber no que o primeiro determinou.

**Explicação aprofundada:** o código em [`BoxItem.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/flowlayout/presentation/component/BoxItem.kt):

```kotlin
Box(
    modifier
        .padding(4.dp)
        .clip(RoundedCornerShape(16.dp))
        .background(color)
        .height(48.dp)
)
```

Seguindo as constraints de fora para dentro, com `modifier = Modifier.width(70.dp).height(100.dp)` (um dos itens de `BoxItemsDifferentHeight`):
1. `width(70.dp)` e `height(100.dp)` fixam 70 × 100.
2. `padding(4.dp)` desconta 8 dp em cada eixo: o que vem depois recebe exatamente 62 × 92.
3. `height(48.dp)` pede 48, mas a altura já está fixa em 92: ele é ajustado para 92.

Resultado: o nó ocupa 70 × 100 e a área colorida tem 62 × 92. Em `BoxItems()`, o chamador só passa `width`: aí o `height(48.dp)` interno vale, e o nó ocupa a largura pedida por 56 dp de altura (48 + 8 de padding). Esse é o padrão correto de **tamanho padrão que o chamador pode sobrescrever**: o `modifier` do chamador vem antes dos padrões do componente.

Outros pontos do arquivo que um revisor comentaria:
- o `padding(4.dp)` dentro do componente é uma margem externa embutida: a largura "50 dp" pedida vira 42 dp de cor;
- `BoxItemsDifferentHeight(modifier)` aplica o **mesmo** `modifier` recebido a doze filhos irmãos. Um `modifier` de parâmetro deve ser aplicado a um único nó raiz; aqui a função emite doze nós e depende de ser chamada dentro de uma `FlowRow`;
- em `BoxItem(modifier: Modifier = Modifier, color: Color)`, o parâmetro obrigatório vem depois do opcional; a convenção é obrigatórios primeiro.

**Follow-ups prováveis:**
- *Como forçar o tamanho ignorando o que veio antes?* → `requiredHeight(48.dp)`: mede 48 mesmo com constraints que não permitem; o pai enxerga o tamanho ajustado e o conteúdo fica centralizado, podendo transbordar.
- *E `heightIn(min = 48.dp)`?* → tamanho mínimo padrão: cresce com o conteúdo e ainda obedece a um `height` anterior.

**O que diferencia uma resposta staff:** escrever a regra como contrato do componente ("altura padrão 48 dp, sobrescrevível pelo `modifier`") e cobri-la com um teste de geometria, porque é o tipo de comportamento que muda sem querer quando alguém reordena a cadeia.

🛠️ Exemplo: `BoxItem` e `BoxItemsDifferentHeight` em [`BoxItem.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/flowlayout/presentation/component/BoxItem.kt), usados pelos previews de `FlowRowExample.kt` e pelo exemplo "Flow Row Arrangement Spaced By". No app: Home → Layouts → Flow layout.

---

### 15. [Sênior] Como funciona o `ConstraintLayout` em Compose? Explique o que o `ConstraintsExample` faz.

**Resposta curta:** cada filho recebe uma referência (`createRefs()`) e declara, em `Modifier.constrainAs(ref) { … }`, a que as bordas dele se ligam (`top.linkTo(parent.top)`), além de como a largura e a altura se resolvem (`Dimension`). Um resolvedor de restrições calcula tamanhos e posições. Há também auxiliares: guias (`createGuidelineFromStart`), barreiras e correntes.

**Explicação aprofundada:** antes, um aviso de vocabulário. O tópico se chama "Constraints", mas mostra o `ConstraintLayout` (biblioteca `androidx.constraintlayout:constraintlayout-compose`). Em Compose, `Constraints` é outra coisa: os limites mínimo e máximo de largura e altura que o pai passa ao filho na medição (Foundation, pergunta 1; aqui, pergunta 14). Em entrevista, confirme de qual dos dois a pessoa está falando.

No exemplo:
- uma guia vertical a 55% da largura (`createGuidelineFromStart(fraction = 0.55f)`);
- **Cabeçalho:** do início do pai até a guia, com `width = Dimension.fillToConstraints` (ocupa exatamente o espaço entre as duas âncoras);
- **Subtítulo:** da guia até o fim do pai, 8 dp abaixo do cabeçalho (`top.linkTo(header.bottom, margin = 8.dp)`);
- **Rodapé:** preso à base, centralizado (`centerHorizontallyTo(parent)`), com 60% da largura (`Dimension.percent(0.6f)`).

As opções de `Dimension` são o ponto que mais confunde:

| `Dimension` | Comportamento |
|---|---|
| `wrapContent` | tamanho do conteúdo, **mesmo que ultrapasse** as restrições |
| `preferredWrapContent` | tamanho do conteúdo, limitado pelas restrições |
| `fillToConstraints` | ocupa o espaço entre as âncoras |
| `value(x.dp)` / `percent(f)` / `ratio("16:9")` | fixo, fração do pai, proporção |

Por isso um `Text` longo com as duas bordas ligadas e largura padrão (`wrapContent`) passa por cima do vizinho: faltou `fillToConstraints` ou `preferredWrapContent`.

Ordem dos modifiers no exemplo: `constrainAs` vem antes de `background` e `padding`, então o fundo e o padding ficam dentro da área resolvida. O subtítulo tem ainda um `semantics { contentDescription = … }` que substitui o texto visível para o leitor de tela (pergunta 23).

**Follow-ups prováveis:**
- *Barreira × guia?* → a guia tem posição fixa (dp ou fração); a barreira acompanha a borda do maior entre vários elementos (ex.: rótulos de larguras diferentes num formulário).
- *Dá para separar as restrições do conteúdo?* → sim: `ConstraintSet` com `Modifier.layoutId`, o que permite trocar o conjunto conforme o espaço ou animar entre conjuntos.

**O que diferencia uma resposta staff:** não parar na API e entrar no critério de uso, que é a próxima pergunta.

🛠️ Exemplo: `ConstraintsExample` em [`ConstraintsExample.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/constraints/presentation/component/ConstraintsExample.kt). No app: Home → Layouts → Constraints.

---

### 16. [Staff] No sistema de Views, `ConstraintLayout` era a recomendação para evitar hierarquias profundas. Em Compose, quando ele vale a pena?

**Resposta curta:** não por performance de aninhamento, que em Compose não é o problema que era em Views. Vale quando o layout tem **relações entre irmãos** difíceis de expressar com `Row`/`Column`: guias percentuais, barreiras, correntes, alinhamento cruzado entre elementos de grupos diferentes, ou troca/animação entre conjuntos de restrições. Para o resto, `Row`/`Column`/`Box` são mais simples de ler, manter e depurar.

**Explicação aprofundada:** custos de adotar:
- **Dependência extra**, com ciclo de versões próprio, separado do BOM do Compose (no projeto: `constraintlayout-compose` com versão declarada à parte em `libs.versions.toml`).
- **Indireção:** para entender onde um elemento fica, é preciso seguir referências entre vários `constrainAs`. Um erro de restrição não aparece na compilação; aparece como elemento no lugar errado ou com tamanho zero.
- **Modelo de medição diferente:** quem decide é um resolvedor, que pode precisar medir filhos mais de uma vez para chegar ao resultado. A intuição de "constraints descem, tamanhos sobem" não se aplica dentro dele.
- **Ferramentas:** o Layout Inspector mostra o resultado, não o porquê.

O `ConstraintsExample` é um caso em que as alternativas nativas resolvem bem: cabeçalho e subtítulo lado a lado em 55%/45% é uma `Row` com `weight(0.55f)` e `weight(0.45f)`; o rodapé é um filho com `fillMaxWidth(0.6f)` alinhado ao centro na base de uma `Box` ou no fim de uma `Column` com `Arrangement.SpaceBetween`. A diferença de comportamento a observar: no exemplo, o subtítulo começa abaixo do cabeçalho (ligado a `header.bottom`), não ao lado.

Onde ele ganha de verdade: telas migradas de XML com muitas relações cruzadas (migrar restrição por restrição é mais seguro que redesenhar), formulários com barreiras, e animações coordenadas de muitos elementos com `MotionLayout`.

**Follow-ups prováveis:**
- *E performance, na prática?* → sem medição da tela em questão, ninguém sabe. A resposta responsável é "meço as duas versões com Macrobenchmark se a tela for crítica".
- *Com a chegada de `Grid` e `FlexBox` não lazy na biblioteca padrão?* → parte dos casos de guia percentual e de áreas passa a ter alternativa sem dependência extra (ver Foundation, pergunta 13).

**O que diferencia uma resposta staff:** uma diretriz para o time em vez de preferência pessoal: "padrão é `Row`/`Column`/`Box`; `ConstraintLayout` é permitido quando o autor do PR mostra a relação que não cabe nos padrões", e a consciência do custo de ter dois modelos mentais de layout no mesmo código.

🛠️ Exemplo: `ConstraintsExample` em [`ConstraintsExample.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/constraints/presentation/component/ConstraintsExample.kt). No app: Home → Layouts → Constraints.

---

### 17. [Sênior] O que é uma alignment line? O `AlignmentLinesExample` diz que `Row(verticalAlignment = Alignment.Bottom)` alinha os textos pela baseline. Está certo?

**Resposta curta:** uma alignment line é uma posição nomeada que um layout informa ao pai junto com o tamanho; a mais conhecida é a **baseline** do texto (a linha onde as letras "assentam"). O exemplo está errado: `Alignment.Bottom` alinha a **borda de baixo das caixas** dos textos, não as baselines. Para alinhar por baseline usa-se `Modifier.alignByBaseline()` (ou `alignBy(FirstBaseline)`) em cada filho da `Row`.

**Explicação aprofundada:** a caixa de um `Text` tem a altura da linha, que inclui espaço acima das letras e, abaixo da baseline, o espaço das descendentes (a perna do "p", do "g"). Esse espaço abaixo da baseline cresce com o tamanho da fonte. No exemplo, "Alfa" usa `headlineLarge` e "beta" usa `bodyLarge`: com as bordas de baixo alinhadas, a baseline do texto maior fica **acima** da do menor. A diferença é de poucos pixels, o que torna o erro fácil de passar despercebido, mas a frase final do exemplo ("empilha baselines naturalmente sem `alignBy` explícito") ensina o contrário do que acontece. O exemplo não usa nenhuma API de alignment line.

A correção da segunda `Row`:

```kotlin
Row(modifier = Modifier.fillMaxWidth()) {
    Text("Alfa", Modifier.alignByBaseline(), style = MaterialTheme.typography.headlineLarge)
    Spacer(Modifier.width(8.dp))
    Text("beta", Modifier.alignByBaseline(), style = MaterialTheme.typography.bodyLarge)
}
```

APIs relacionadas:
- `Modifier.alignByBaseline()` e `Modifier.alignBy(alignmentLine)` em `RowScope` (e `alignBy` com linhas verticais em `ColumnScope`): os filhos que usam `alignBy` são alinhados entre si pela linha indicada.
- `Modifier.alignBy { it.measuredHeight / 2 }`: alinhar por uma posição calculada, para filhos que não têm a linha (um ícone ao lado de um texto).
- `Modifier.paddingFromBaseline(top = …, bottom = …)`: distância medida a partir da baseline, e não da borda da caixa; é assim que especificações tipográficas costumam ser escritas.
- `FirstBaseline` × `LastBaseline`: em texto de várias linhas, a da primeira ou a da última.

Na primeira `Row` do exemplo (`Alignment.CenterVertically` com um texto `displayLarge` ao lado de uma coluna de dois textos), o resultado é centralização de caixas. Para alinhar "Grande" com "Subtítulo" pela baseline, os dois filhos da `Row` receberiam `alignByBaseline()`: uma `Column` repassa ao pai as alignment lines dos filhos.

**Follow-ups prováveis:**
- *E um ícone ao lado do texto?* → ícone não tem baseline. Ou centraliza-se verticalmente (o comum), ou usa-se `alignBy { … }` com a posição desejada.
- *Como verificar num teste?* → teste de screenshot do componente; ou asserts de posição usando a alignment line do nó de teste, quando disponível.

**O que diferencia uma resposta staff:** conectar com o processo de design: a especificação vem em distâncias de baseline; se o código mede por borda de caixa, cada tela fica alguns pixels fora e ninguém sabe por quê. Resolve-se nos componentes de texto do design system.

🛠️ Exemplo: `AlignmentLinesExample` em [`AlignmentLinesExample.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/alignmentlines/presentation/component/AlignmentLinesExample.kt). No app: Home → Layouts → Alignment lines.

---

### 18. [Staff] Como você cria uma alignment line própria e a propaga pela árvore? Dê um caso em que isso se justifica.

**Resposta curta:** declara-se um objeto `HorizontalAlignmentLine` ou `VerticalAlignmentLine` com uma função de combinação (`merger`), informa-se a posição dele no resultado da medição (`layout(width, height, alignmentLines = mapOf(linha to posição)) { … }`), e o pai lê com `placeable[linha]`. Justifica-se quando componentes diferentes precisam se alinhar por um ponto interno que não é borda nem baseline.

**Explicação aprofundada:**

```kotlin
val ChartAxisLine = HorizontalAlignmentLine(merger = { old, new -> min(old, new) })

// No layout do gráfico:
layout(width, height, alignmentLines = mapOf(ChartAxisLine to axisY)) { /* place */ }

// No pai (Row), sem conhecer o interior do gráfico:
Chart(Modifier.alignBy(ChartAxisLine))
Legend(Modifier.alignBy(ChartAxisLine))
```

Como funciona a propagação:
- As linhas de um filho são **herdadas** pelos layouts ancestrais, com a posição convertida para as coordenadas de cada um. É por isso que `alignByBaseline()` funciona num `Button`: a baseline vem do `Text` de dentro.
- Quando dois filhos fornecem a mesma linha, o `merger` decide (para `FirstBaseline`, o menor valor; para `LastBaseline`, o maior).
- Um layout pode **sobrescrever** a linha herdada informando o próprio valor.
- Se o filho não fornece a linha, a leitura devolve `AlignmentLine.Unspecified`: o pai precisa tratar esse caso.

Casos legítimos: alinhar o eixo zero de dois gráficos de alturas diferentes; alinhar o rótulo de um campo de formulário com a linha de texto do campo ao lado; alinhar um marcador de linha do tempo com o título de cada cartão.

Custos: é um contrato implícito entre componentes. Quem troca o conteúdo interno pode deixar de fornecer a linha sem erro de compilação, e o alinhamento degrada em silêncio.

**Follow-ups prováveis:**
- *Alternativa mais simples?* → se os dois elementos são filhos do mesmo layout customizado, ele próprio pode medir e posicionar; alignment line é para quando o pai é genérico (`Row`) e não conhece os filhos.
- *Custa performance?* → as linhas são calculadas sob demanda quando alguém as consulta; não é um custo relevante em uso normal.

**O que diferencia uma resposta staff:** tratar a linha como API pública do design system: documentada, com teste que falha quando o componente deixa de fornecê-la, e usada em poucos lugares bem escolhidos.

🛠️ Exemplo: sem exemplo no app ainda (o `AlignmentLinesExample` não usa as APIs de alignment line; ver pergunta 17). No app: Home → Layouts → Alignment lines.

---

### 19. [Sênior] O `VisibilityTrackingExample` observa os itens visíveis de duas formas: `derivedStateOf` e `snapshotFlow`. Qual a diferença e quando usar cada uma?

**Resposta curta:** as duas reagem a leituras de estado do Compose. `derivedStateOf` produz **outro estado**, para ser lido pela UI, e só notifica os leitores quando o resultado calculado muda. `snapshotFlow` transforma as leituras num **`Flow`**, para disparar **efeitos** (analytics, carregar mais páginas) com os operadores de corrotinas. UI derivada → `derivedStateOf`; efeito colateral → `snapshotFlow` dentro de `LaunchedEffect`.

**Explicação aprofundada:** `listState.layoutInfo` muda a cada frame de rolagem (os deslocamentos dos itens mudam). Ler `layoutInfo` direto no corpo do composable recomporia a cada frame.

- No exemplo, o `derivedStateOf` reduz `layoutInfo.visibleItemsInfo` a um texto com o primeiro e o último índice. O cálculo roda a cada mudança de `layoutInfo`, mas o texto só muda quando um item entra ou sai; a recomposição acontece só nesses momentos. Uso correto.
- O `snapshotFlow` mapeia para a lista de índices, aplica `distinctUntilChanged()` e... grava o resultado num `mutableStateOf` que a UI mostra. Isso é `derivedStateOf` com mais passos e um frame de atraso. O `snapshotFlow` mostra seu valor quando o `collect` faz algo que **não** é atualizar a UI: enviar o evento de impressão, pedir a próxima página, com `debounce`, `filter` e afins.

Outros pontos do exemplo:
- **"Visível" aqui significa "pelo menos um pixel na janela".** `visibleItemsInfo` inclui itens parcialmente visíveis. Os textos da tela falam em itens "criados", mas itens compostos por antecedência (prefetch) não aparecem nessa lista: ela descreve o que está na janela, não o que está composto.
- **Escopo da recomposição:** os dois valores são lidos no corpo de `VisibilityTrackingExample` (a `Column` é `inline`), então a função inteira é reavaliada a cada mudança. Isolar a leitura num composable pequeno, ou passar uma lambda, limita o trabalho.
- `LaunchedEffect(listState)` com a chave certa: se o estado da lista for trocado, a coleta reinicia.
- Cada item recebe um `contentDescription` com o texto e a posição, o que substitui o texto do item para o leitor de tela (pergunta 23).

**Follow-ups prováveis:**
- *Por que não ler `firstVisibleItemIndex` direto?* → pode, e ele muda menos que `layoutInfo`. Mas uma condição como `firstVisibleItemIndex > 0` ainda deve passar por `derivedStateOf`, para recompor só quando o booleano muda.
- *`derivedStateOf` precisa de `remember`?* → sim, senão é recriado a cada recomposição e perde o propósito.
- *E se o cálculo depender de um parâmetro comum (não estado)?* → o parâmetro entra como chave do `remember`.

**O que diferencia uma resposta staff:** saber que `derivedStateOf` tem custo próprio e só compensa quando a entrada muda mais vezes que a saída; usá-lo em tudo é um antipadrão tão comum quanto não usá-lo.

🛠️ Exemplo: `VisibilityTrackingExample` em [`VisibilityTrackingExample.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/visibilitytracking/presentation/component/VisibilityTrackingExample.kt). No app: Home → Layouts → Visibility tracking.

---

### 20. [Staff] O time de produto pede "impressões" de cada card do feed para medir conversão. Como você desenha isso para um app com milhões de usuários?

**Resposta curta:** começo pela **definição**, não pelo código: que fração do card precisa estar visível, por quanto tempo, e quando uma segunda exibição conta de novo. Depois: detecção na UI (por item ou pela lista), um componente fora da UI que deduplica, agrupa e envia, e validação de que o número bate. O que o `VisibilityTrackingExample` faz (índices com um pixel visível) é o ponto de partida, não a solução.

**Explicação aprofundada:**
1. **Definição acordada com dados e produto.** Um padrão comum de mercado é "pelo menos metade da área visível por pelo menos um segundo", mas o que vale é o que a empresa definir. Sem isso, Android, iOS e web medem coisas diferentes e os números não se comparam.
2. **Detecção.** Duas formas:
   - *Pela lista:* `snapshotFlow` sobre `layoutInfo`, calculando a fração visível de cada item com `offset`, `size` e os limites da janela (`viewportStartOffset`/`viewportEndOffset`), e mapeando para o **id** do item (a `key`), nunca para o índice. Um ponto só de observação por lista.
   - *Por item:* `Modifier.onVisibilityChanged(minDurationMs = …, minFractionVisible = …) { visible -> … }`, disponível na versão de Compose do projeto. Já aplica fração e tempo mínimos e funciona em qualquer contêiner, não só em listas lazy. Bom candidato a ser embutido no card do design system.
3. **O que a detecção de layout não vê.** Um card coberto por uma bottom sheet, por um diálogo ou com o app em segundo plano continua "visível" para o layout. A definição precisa dizer se isso conta, e o código precisa considerar o ciclo de vida da tela.
4. **Fora da UI.** A UI emite "item X ficou visível" para um coletor (no ViewModel ou num serviço de analytics injetado) que deduplica por sessão ou por tela conforme a regra, agrupa em lotes e envia sem bloquear. A rolagem rápida gera muitos eventos: o tempo mínimo de permanência já filtra a maior parte.
5. **Validação e observabilidade.** Teste automatizado com rolagem controlada conferindo os eventos emitidos; em produção, comparar a taxa de impressões por sessão entre versões e plataformas, com alerta para quedas ou saltos, porque uma mudança de layout pode alterar a métrica sem alterar o comportamento do usuário.

**Follow-ups prováveis:**
- *Carrossel horizontal dentro do feed?* → o item precisa estar visível nos dois eixos; a abordagem por item resolve sem lógica extra.
- *Custo na rolagem?* → o cálculo roda a cada frame de rolagem: mantê-lo barato (sem alocar listas novas por frame, como o `map { it.index }` do exemplo faz) e medir.
- *Privacidade?* → impressão é dado de comportamento: segue consentimento e a política de dados da empresa.

**O que diferencia uma resposta staff:** perceber que o risco não é técnico, é de **confiança no número**: definição única entre plataformas, versão da definição enviada junto com o evento, dono da métrica e teste que impede regressão silenciosa.

🛠️ Exemplo: `VisibilityTrackingExample` em [`VisibilityTrackingExample.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/visibilitytracking/presentation/component/VisibilityTrackingExample.kt). No app: Home → Layouts → Visibility tracking.

---

### 21. [Sênior] O `ModifierOrderExample` compara `width(200.dp).height(72.dp).background(…)` com `background(…).width(200.dp).height(72.dp)`. Qual a diferença visual entre os dois retângulos?

**Resposta curta:** nenhuma, além da cor. Os dois fundos têm 200 × 72 dp. `background` não ocupa espaço: ele pinta a área do que vem **depois** dele na cadeia, e nos dois casos essa área é a mesma. O exemplo escolheu um par de modifiers em que a ordem não importa.

**Explicação aprofundada:** a regra geral: cada modifier envolve os seguintes. Um modifier de desenho pinta no tamanho resultante da parte da cadeia que ele envolve.
- Caso 1: `…width(200).height(72).background(c)` → o fundo envolve só o conteúdo da `Box`, que foi forçado a 200 × 72.
- Caso 2: `…background(c).width(200).height(72)` → o fundo envolve `width` + `height`, cujo resultado também é 200 × 72.

Os textos da tela ("o fundo preenche a largura do Box" × "o fundo fica apenas no espaço final") descrevem uma diferença que não existe. O `padding(horizontal = 8.dp)` vem antes de tudo nos dois casos e fica fora do fundo em ambos. Além disso, o KDoc ("aplicados em sequência à esquerda para a direita sobre o modificador pai") é vago: o que vale é "cada modifier envolve os seguintes; constraints passam de fora para dentro, o desenho acontece de fora para dentro".

Pares em que a ordem **muda** o resultado, e que demonstrariam o conceito:

| Cadeia | Resultado |
|---|---|
| `background(c).padding(16.dp)` | o fundo cobre o padding (padding interno) |
| `padding(16.dp).background(c)` | o fundo não cobre o padding (margem) |
| `clickable { }.padding(16.dp)` | o padding é tocável |
| `padding(16.dp).clickable { }` | o padding não é tocável |
| `size(100.dp).padding(16.dp)` | nó de 100 dp, conteúdo de 68 dp |
| `padding(16.dp).size(100.dp)` | nó de 132 dp, conteúdo de 100 dp |
| `clip(shape).background(c)` × `background(c).clip(shape)` | fundo recortado × fundo quadrado com conteúdo recortado |

O próprio projeto tem um caso real em que a ordem importa: nos painéis do `AdaptiveExample`, `padding(16.dp).background(…)` deixa uma margem sem fundo em volta de cada painel.

**Follow-ups prováveis:**
- *Dois `background` na mesma cadeia?* → os dois pintam; o segundo por cima do primeiro, na área que ele envolve. Com `padding` entre eles, obtém-se uma moldura.
- *Como ter certeza sem rodar no aparelho?* → teste de geometria com toques ou tamanhos em pontos conhecidos, ou teste de screenshot. A categoria Modifiers do app aprofunda.

**O que diferencia uma resposta staff:** ler a cadeia e prever o resultado antes de rodar, e desconfiar de um exemplo cuja saída não muda quando a entrada muda. Uma demonstração só prova algo se a alternativa produz um resultado diferente.

🛠️ Exemplo: `ModifierOrderExample` em [`ModifierOrderExample.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/modifierorder/presentation/component/ModifierOrderExample.kt). No app: Home → Layouts → Modifier order.

---

### 22. [Sênior] Como `Modifier.weight` divide o espaço numa `Row` ou `Column`?

**Resposta curta:** primeiro são medidos os filhos **sem** peso, cada um com o tamanho que pedir. O espaço que sobra é dividido entre os filhos **com** peso, em proporção aos pesos. Por padrão (`fill = true`) o filho ocupa toda a fatia; com `fill = false` ele pode ficar menor que a fatia.

**Explicação aprofundada:** o tópico "Modifier.weight" do app tem só uma anotação ([`ModifierWeight.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/modifierweight/presentation/component/ModifierWeight.kt)), que por sinal repete a pergunta sobre `horizontalArrangement` do tópico Row em vez de falar de peso. Um uso real no projeto está na própria galeria: em `ExampleGallery` (`core/ui/ExampleGallery.kt`), o `HorizontalPager` tem `weight(1f)` e a linha de indicadores tem `height(50.dp)`: os indicadores ficam com 50 dp e o pager com todo o resto.

O que saber:
- **Só existe em `RowScope`/`ColumnScope`** (e nos escopos de fluxo, que os estendem). Fora deles não compila: é a forma de a API garantir que o pai sabe interpretar o peso.
- **Pesos são proporções**, não porcentagens: `weight(1f)` e `weight(2f)` dividem a sobra em 1/3 e 2/3. Com um único filho com peso, ele fica com toda a sobra.
- **O problema do texto longo:** numa `Row` com `Text` + ícone, o texto é medido primeiro e pode consumir toda a largura, deixando o ícone sem espaço. Com `Text(Modifier.weight(1f))`, o ícone (sem peso) é medido primeiro e o texto fica com o que sobrar.
- **`fill = false`:** o filho recebe no máximo a fatia, mas pode ser menor. Útil para um texto que deve ter o tamanho do conteúdo, e só ser cortado quando faltar espaço para o vizinho.
- **Eixo sem limite:** numa `Row` com `horizontalScroll`, a largura máxima é infinita e não há "sobra" para dividir; o peso não produz o efeito esperado. O mesmo vale para `Column` com `verticalScroll`.
- **Relação com `Arrangement`:** havendo um filho com `weight` e `fill = true`, não sobra espaço, e `SpaceBetween`/`Center` deixam de ter efeito.

**Follow-ups prováveis:**
- *`weight` × `fillMaxWidth(0.5f)`?* → o segundo é fração do **máximo disponível** para aquele filho no momento em que é medido, sem considerar irmãos; dois filhos com `fillMaxWidth(0.5f)` numa `Row` não dividem ao meio (o segundo recebe metade do que restou).
- *Colunas de mesma largura numa tabela?* → `weight(1f)` em cada célula, em todas as linhas.

**O que diferencia uma resposta staff:** conhecer o limite: `weight` só cresce, não encolhe proporcionalmente quando falta espaço. É um dos motivos de existir a API `FlexBox` (pergunta 6).

🛠️ Exemplo: sem exemplo no app ainda (só a anotação em [`ModifierWeight.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/modifierweight/presentation/component/ModifierWeight.kt)); uso real em [`ExampleGallery.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/core/ui/ExampleGallery.kt). No app: Home → Layouts → Modifier.weight.

---

### 23. [Staff] Vários exemplos desta categoria põem `Modifier.semantics { contentDescription = … }` em quase todo nó, inclusive em textos. Isso melhora a acessibilidade? Como você orientaria um time?

**Resposta curta:** piora. Em um `Text`, a descrição **substitui** o texto visível na fala do leitor de tela. Em contêineres e elementos decorativos, cria paradas extras ou anúncios que não correspondem ao que está na tela. `contentDescription` é para conteúdo **não textual** que carrega significado (ícone, imagem). Texto já é acessível por padrão.

**Explicação aprofundada:** casos concretos no código:
- [`AlignmentLinesExample.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/alignmentlines/presentation/component/AlignmentLinesExample.kt): o texto "Grande" é anunciado como "Texto de tamanho display"; "beta" vira "Segundo texto menor alinhado pela base com o cabeçalho maior". O usuário de leitor de tela não fica sabendo o que está escrito. O `HorizontalDivider`, puramente decorativo, ganha a descrição "Linha divisor entre cenários baseline". As duas `Row` recebem descrições longas sem agrupar os filhos.
- [`FlexBoxExample.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/flexbox/presentation/component/FlexBoxExample.kt): cada chip passa a se chamar "Etiqueta X dentro de layout flexível tipo flexbox". Descrever o **layout** ("flexbox", "linha-guia a 55 por cento", "largura mínima de cento e vinte dips" no `AdaptiveGridExample`) é falar de implementação a quem quer o conteúdo.
- [`VisibilityTrackingExample.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/visibilitytracking/presentation/component/VisibilityTrackingExample.kt): os dois textos de resumo, que são o conteúdo dinâmico da tela, têm descrições fixas; o valor que muda nunca é anunciado. Cada item da lista repete a posição na descrição, informação que o leitor de tela já fornece para coleções.
- [`ModifierOrderExample.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/modifierorder/presentation/component/ModifierOrderExample.kt): a descrição do primeiro título diz uma coisa diferente do texto visível.

Regras para o time:
1. `Text` não recebe `contentDescription`. Se a fala precisa ser diferente da escrita (valores, siglas), isso é decisão pontual e revisada.
2. Imagem ou ícone **com significado**: `contentDescription` curto, descrevendo a função ("Fechar"), não a aparência. **Decorativo:** `contentDescription = null`.
3. Para um conjunto ser lido como uma unidade: `semantics(mergeDescendants = true) { }` no contêiner (ou um componente clicável, que já agrupa), não uma descrição escrita à mão.
4. Estado e papel pelos campos próprios (`stateDescription`, `role`, `selected`, `heading()`), não dentro do texto da descrição.
5. Conteúdo que muda sozinho e precisa ser anunciado: `liveRegion`.
6. Textos de acessibilidade vão para recursos de string, traduzidos como qualquer outro texto.

**Follow-ups prováveis:**
- *Como isso foi parar no código?* → padrão típico de código gerado ou de uma leitura errada de "todo elemento precisa de descrição". A regra das ferramentas de verificação é sobre elementos **sem rótulo algum**, o que não é o caso de um `Text`.
- *Como pegar em CI?* → testes de semântica nos componentes do design system (o nó mesclado tem o texto esperado, a ação esperada), verificações automáticas de acessibilidade nos testes instrumentados das jornadas críticas, e uma regra de lint própria para `contentDescription` em `Text`.
- *E o que a automação não pega?* → a qualidade da fala. Para isso, revisão com TalkBack e, idealmente, com pessoas que usam leitor de tela.

**O que diferencia uma resposta staff:** tratar acessibilidade como requisito de produto com dono e critério de aceite, concentrar as decisões nos componentes do design system (onde uma correção alcança todas as telas) e desconfiar de "cobertura" medida em número de descrições.

🛠️ Exemplo: `AlignmentLinesExample`, `FlexBoxExample` e `VisibilityTrackingExample` (arquivos linkados acima). No app: Home → Layouts → Alignment lines / FlexBox / Visibility tracking.

---

### 24. [Staff] Code review: o que está errado?

Trecho montado a partir de padrões reais de [`FlowRowExample.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/flowlayout/presentation/component/FlowRowExample.kt) (`ChipItem`, `FlowRowArrangementSpacedByDpValue`) e de [`BoxItem.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/flowlayout/presentation/component/BoxItem.kt), adaptado para uma barra de filtros de produto:

```kotlin
@Preview(showBackground = true)
@Composable
internal fun FilterBar(filters: List<Filter> = emptyList(), onToggle: (Filter) -> Unit = {}) {
    ShowcaseJetpackComposeTheme {
        FlowRow(
            modifier = Modifier
                .navigationBarsPadding()
                .safeDrawingPadding()
                .fillMaxSize(),
        ) {
            filters.forEach { filter ->
                FilterChip(
                    modifier = Modifier.padding(end = 4.dp),
                    selected = false,
                    onClick = { onToggle(filter) },
                    leadingIcon = {},
                    border = BorderStroke(1.dp, Color(0xFF3B3A3C)),
                    label = { Text(filter.label) },
                )
            }
        }
    }
}
```

**Problemas:**
1. **Preview e componente são a mesma função.** No projeto, `BasicFlowRow`, `FlowRowArrangementSpacedByDpValue` e `FlowRowSimpleUsageExamplePreview` são funções `@Preview` e ao mesmo tempo o conteúdo que o catálogo exibe. Para a função servir de preview, todos os parâmetros ganham valor padrão; um chamador pode esquecer `onToggle` e o código compila.
2. **Tema aplicado dentro do componente.** O componente reaplica o tema com os parâmetros padrão. Se a tela que o hospeda tiver escolhido outros (tema escuro forçado, cores dinâmicas desligadas), este trecho os ignora. Tema é aplicado uma vez, na raiz; previews aplicam o tema na função de preview.
3. **Insets e `fillMaxSize()` no componente.** Uma barra de filtros que ocupa a tela inteira e desconta barras do sistema só funciona como tela raiz. Dentro de outra tela, ela toma todo o espaço, e os insets já foram tratados por quem a hospeda. Além disso, `safeDrawingPadding()` já inclui as barras de navegação: `navigationBarsPadding()` antes dele é redundante.
4. **Espaçamento no filho.** `padding(end = 4.dp)` em cada chip deixa espaço depois do último e não cria espaço entre linhas. O lugar é `horizontalArrangement`/`verticalArrangement = Arrangement.spacedBy(…)` na `FlowRow`, como faz o `FlowExample`.
5. **Estado e aparência fixos no chip.** `selected = false` fixo: o chip nunca mostra nem anuncia que está selecionado. `leadingIcon = {}` passa um conteúdo vazio em vez de `null`, e o componente trata o espaço do ícone como ocupado. A borda com `Color(0xFF3B3A3C)` ignora o tema: é quase invisível em fundo escuro e some a indicação de estado que a borda padrão dá.
6. **Sem `modifier`** como parâmetro: quem usa não consegue posicionar nem dimensionar a barra.

**Versão corrigida:**

```kotlin
@Composable
fun FilterBar(
    filters: List<Filter>,
    selectedIds: Set<String>,
    onToggle: (Filter) -> Unit,
    modifier: Modifier = Modifier,
) {
    FlowRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        filters.forEach { filter ->
            key(filter.id) {
                FilterChip(
                    selected = filter.id in selectedIds,
                    onClick = { onToggle(filter) },
                    label = { Text(filter.label) },
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun FilterBarPreview() {
    ShowcaseJetpackComposeTheme(dynamicColor = false) {
        FilterBar(
            filters = previewFilters,
            selectedIds = setOf(previewFilters.first().id),
            onToggle = {},
        )
    }
}
```

O componente recebe dados e estado, emite eventos, usa as cores e a borda padrão do tema, deixa o espaçamento com a `FlowRow` e a posição com quem o chama. O preview é uma função `private` separada, que aplica o tema e fornece dados de exemplo. O `key(filter.id)` mantém a identidade de cada chip quando a lista de filtros muda. 🛠️ Exemplo: `ChipItem`, `BasicFlowRow` e `FlowRowArrangementSpacedByDpValue` em [`FlowRowExample.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/flowlayout/presentation/component/FlowRowExample.kt). No app: Home → Layouts → Flow layout.

---

**Pergunta-síntese para treinar em voz alta:** *"Desenhe a tela de busca de um marketplace: barra de filtros que quebra linha, resultados em grade com milhares de itens, e detalhe do produto ao lado em telas largas. Cada card tem preço e parcela alinhados pela baseline, e o produto quer impressões de cada card. Diga qual layout você usa em cada parte e por quê, onde entram `weight`, medidas intrínsecas ou um layout customizado (e onde você os evita), como a tela se adapta de celular a tablet sem perder a seleção, como você mede as impressões, e o que o leitor de tela anuncia."*
