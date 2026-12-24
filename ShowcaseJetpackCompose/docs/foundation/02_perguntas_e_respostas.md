# Foundation — Perguntas e respostas (sênior → staff)

> Leia o [`README.md`](README.md) da categoria antes: ele lista cada exemplo e o arquivo. Pratique no app (**Home → Foundation**): cada pergunta indica o exemplo que a demonstra.
> Etiquetas: **[Sênior]** domínio da API e das armadilhas · **[Staff]** design, escala (milhões de usuários), migração, observabilidade, influência na organização.
> Versões do projeto: Compose BOM 2026.11 (Compose 1.13), Kotlin 2.4. Este documento não traz medições: onde um número aparece, ele sai de uma conta sobre o código do exemplo, e a conta está escrita.

## Índice

| # | Pergunta | Nível | Exemplo |
|---|---|---|---|
| 1 | Como o Compose mede e posiciona um layout? | Sênior | `BoxExample` |
| 2 | `Box`: ordem de desenho, `contentAlignment` × `Modifier.align`, `matchParentSize` | Sênior | `BoxExample` |
| 3 | `background(color, shape)` recorta o conteúdo? | Sênior | `BoxExample` |
| 4 | `Arrangement` × `Alignment` em `Row` e `Column` | Sênior | `RowExample`, `ColumnExample` |
| 5 | `Arrangement.spacedBy` × `Spacer` × `padding` | Sênior | `SpacerExample`, `RowExample` |
| 6 | O que é um `Spacer` e quando ele é a ferramenta certa? | Sênior | `SpacerExample` |
| 7 | `Row` e `Column` em RTL (direita para esquerda) | Sênior | `RowExample` |
| 8 | Por que um `LazyVerticalGrid` dentro de uma `Column` rolável quebra? | Sênior | `GridExample` |
| 9 | `GridCells.Fixed` × `Adaptive` × `FixedSize`, e `span` | Sênior | `GridExample` |
| 10 | Como `aspectRatio(1f)` decide o tamanho da célula? | Sênior | `GridExample` |
| 11 | `Column` × `LazyColumn`: quando **não** usar lazy? | Sênior | `ColumnExample`, `GridExample` |
| 12 | Aninhar `Box` dentro de `Box` é problema de performance? | Staff | `BoxExample` |
| 13 | `Grid` (não lazy) × `LazyVerticalGrid` × `FlowRow` | Staff | sem exemplo no app ainda |
| 14 | Tamanho fixo com texto dentro: o que acontece com fonte grande? | Staff | `ColumnExample`, `RowExample` |
| 15 | Quem é dono do espaçamento num design system? | Staff | `SpacerExample` |
| 16 | Que API um componente de layout reutilizável deve expor? | Staff | `BoxExample` |
| 17 | Como testar layout de verdade (e não só "está na tela")? | Staff | `BoxExample`, `SpacerExample` |
| 18 | Uma grade com 10 mil itens engasga. Como você investiga? | Staff | `GridExample` |
| 19 | Code review: tela de perfil com grade | Staff | `GridExample`, `SpacerExample`, `ColumnExample` |

---

### 1. [Sênior] Como o Compose mede e posiciona um layout?

**Resposta curta:** em uma passada. O pai entrega **constraints** (largura e altura mínimas e máximas) a cada filho, o filho escolhe um tamanho dentro delas e devolve, e o pai então decide o próprio tamanho e posiciona os filhos. Constraints descem, tamanhos sobem, posições descem.

**Explicação aprofundada:** `Constraints` é um valor com `minWidth`, `maxWidth`, `minHeight` e `maxHeight` em pixels. Cada modifier de layout na cadeia pode alterá-las antes de passá-las adiante: `size(150.dp)` tenta deixar mínimo e máximo iguais a 150 dp (respeitando o que recebeu), `padding` subtrai do máximo, `fillMaxWidth` sobe o mínimo até o máximo. Um filho só pode ser medido **uma vez** por passada de layout; medir duas vezes lança exceção. É isso que mantém o custo linear no número de nós.

No `BoxExample`, a `Box` de fora recebe as constraints do cartão da galeria, `size(150.dp)` as fixa em 150 × 150, a de dentro pede 100 × 100 e a mais interna 50 × 50. Cada uma é medida uma vez, e depois o `contentAlignment = Alignment.Center` calcula a posição de cada filho.

**Follow-ups prováveis:**
- *O que `size(150.dp)` faz se o pai só tiver 100 dp?* → mede 100 dp. `size` respeita as constraints recebidas; quem ignora é `requiredSize`.
- *Se só a posição de um filho muda, o que é refeito?* → só o posicionamento (e o desenho). A medição é reaproveitada quando as constraints e o conteúdo não mudaram.

**O que diferencia uma resposta staff:** usar esse modelo para depurar ("que constraints chegaram neste nó?") em vez de trocar modifiers por tentativa. O Layout Inspector mostra tamanho e parâmetros; uma sonda com `Modifier.layout { measurable, constraints -> … }` mostra as constraints.

🛠️ Exemplo: `BoxExample` em [`BoxExample.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/box/presentation/component/BoxExample.kt). No app: Home → Foundation → Box.

---

### 2. [Sênior] Numa `Box`, o que define quem fica por cima? E qual a diferença entre `contentAlignment`, `Modifier.align` e `matchParentSize`?

**Resposta curta:** os filhos são desenhados na ordem em que aparecem no código; o último fica por cima. `contentAlignment` é o alinhamento padrão de todos os filhos; `Modifier.align` (só existe dentro de `BoxScope`) sobrescreve para um filho. `matchParentSize` faz um filho ter o tamanho da `Box` **sem** influenciar o tamanho dela.

**Explicação aprofundada:** a `Box` mede os filhos "normais", fica do tamanho do maior (limitado pelas constraints) e só então mede os filhos com `matchParentSize`, com constraints fixas no tamanho final. Por isso `matchParentSize` serve para fundos e camadas de overlay: a `Box` continua do tamanho do conteúdo. `fillMaxSize` no mesmo lugar faria o filho pedir o máximo disponível, e a `Box` cresceria junto.

No `BoxExample` as três caixas têm tamanho explícito, então não há sobreposição parcial: o exemplo mostra aninhamento (uma `Box` dentro da outra), não empilhamento de irmãos. A descrição no catálogo ("Stack elements on top of each other") fica mais bem demonstrada com irmãos na mesma `Box`: por exemplo, uma imagem, um degradê com `matchParentSize` e um texto com `Modifier.align(Alignment.BottomStart)`.

**Follow-ups prováveis:**
- *Como trazer um filho para cima sem mudar a ordem do código?* → `Modifier.zIndex(1f)`: vale entre irmãos do mesmo pai.
- *A ordem de desenho é a ordem de toque?* → sim, invertida: o filho de cima recebe o toque primeiro.
- *E `propagateMinConstraints`?* → parâmetro da `Box` que repassa o mínimo recebido aos filhos. Por padrão a `Box` zera o mínimo para os filhos; com `true`, um filho pequeno é esticado até o mínimo.

**O que diferencia uma resposta staff:** lembrar que a ordem do código também é a ordem de leitura do leitor de tela. Um overlay decorativo no fim da `Box` vira a última parada do TalkBack se tiver semântica.

🛠️ Exemplo: `BoxExample` em [`BoxExample.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/box/presentation/component/BoxExample.kt). No app: Home → Foundation → Box.

---

### 3. [Sênior] `Modifier.background(color, shape)` recorta o conteúdo no formato do `shape`?

**Resposta curta:** não. Ele só **pinta** o fundo nesse formato. Filhos que passem dos cantos continuam aparecendo, e o toque continua retangular. Para recortar desenho e toque use `clip(shape)`.

**Explicação aprofundada:** o `BoxExample` usa `background(MaterialTheme.colorScheme.primary, shape = MaterialTheme.shapes.medium)` nas três caixas. Funciona porque cada filho é menor que o pai e fica centralizado, longe dos cantos. Troque a caixa do meio por uma imagem com `matchParentSize()` e os cantos da imagem aparecem quadrados por cima do fundo arredondado.

Regra prática: `background(color, shape)` para pintar; `clip(shape)` antes de `background`, `clickable` ou de uma imagem quando o conteúdo ou o ripple precisam respeitar o formato; `border(width, color, shape)` para o contorno.

**Follow-ups prováveis:**
- *`clip` tem custo?* → formas simples (retângulo, cantos arredondados) são recortes baratos; formas arbitrárias exigem uma camada com máscara. Não é motivo para evitar, é motivo para não aplicar sem necessidade em cada item de lista.
- *E a ordem `testTag` no fim da cadeia, como no exemplo?* → `testTag` é semântica: não mede nem desenha, então a posição na cadeia não altera o visual. O nó testado é o da própria `Box`.

**O que diferencia uma resposta staff:** decidir isso uma vez no componente de superfície do design system (`Surface`/`Card` já fazem recorte, cor, elevação e cor de conteúdo), em vez de cada tela combinar `background` + `clip` à mão.

🛠️ Exemplo: `BoxExample` em [`BoxExample.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/box/presentation/component/BoxExample.kt). No app: Home → Foundation → Box.

---

### 4. [Sênior] Em `Row` e `Column`, qual a diferença entre `Arrangement` e `Alignment`?

**Resposta curta:** `Arrangement` distribui os filhos no **eixo principal** (horizontal na `Row`, vertical na `Column`) e controla o espaço entre eles. `Alignment` posiciona cada filho no **eixo cruzado**. Na `Row`: `horizontalArrangement` + `verticalAlignment`. Na `Column`: `verticalArrangement` + `horizontalAlignment`.

**Explicação aprofundada:** é a resposta à pergunta anotada em [`RowHorizontalArragment.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/row/presentation/component/RowHorizontalArragment.kt) ("e em `Column`, tem algo similar?"): sim, `verticalArrangement`, com as mesmas opções.

| Opção | Efeito no eixo principal |
|---|---|
| `Start`/`Top`, `Center`, `End`/`Bottom` | agrupa os filhos no início, no centro ou no fim |
| `SpaceBetween` | primeiro e último colados nas bordas; sobra dividida entre os filhos |
| `SpaceAround` | sobra dividida em volta de cada filho; as bordas ficam com metade do espaço interno |
| `SpaceEvenly` | espaços iguais, inclusive nas bordas |
| `spacedBy(8.dp)` | espaço fixo entre filhos; aceita um alinhamento para a sobra: `spacedBy(8.dp, Alignment.CenterHorizontally)` |

Detalhe que derruba candidatos: `Arrangement` só tem efeito visível quando **sobra espaço** no eixo principal. No `RowExample` a `Row` não tem `fillMaxWidth`: ela mede exatamente a soma dos filhos (3 × 60 dp + 2 × 8 dp = 196 dp). Trocar `spacedBy` por `SpaceBetween` ali deixaria as caixas coladas, sem espaço algum, porque não há sobra para distribuir. O `ProviderHorizontalArrangement` da categoria Layouts (em `FlowRowExample.kt`) mostra as seis opções lado a lado nos previews, com `fillMaxSize()`.

Para um único filho, `Modifier.align(...)` dentro de `RowScope`/`ColumnScope` sobrescreve o `Alignment` do pai.

**Follow-ups prováveis:**
- *Como empurrar só o último item para o fim?* → `Spacer(Modifier.weight(1f))` antes dele, ou `Arrangement.SpaceBetween` com dois filhos.
- *Dá para criar um `Arrangement` próprio?* → sim, implementando `Arrangement.Horizontal`/`Vertical` (a função `arrange` recebe os tamanhos e devolve as posições). Raramente vale a pena.

**O que diferencia uma resposta staff:** saber que `spacedBy` também define o espaçamento em layouts lazy e de fluxo (`LazyColumn`, `LazyVerticalGrid`, `FlowRow`), então um token de espaçamento serve para todos.

🛠️ Exemplo: `RowExample` em [`RowExample.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/row/presentation/component/RowExample.kt) e `ColumnExample` em [`ColumnExample.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/column/presentation/component/ColumnExample.kt). No app: Home → Foundation → Row / Column.

---

### 5. [Sênior] `Arrangement.spacedBy`, `Spacer` ou `padding`: qual usar para separar itens?

**Resposta curta:** espaço **uniforme** entre irmãos → `Arrangement.spacedBy` no pai. Espaço **diferente** em um ponto específico, ou espaço flexível → `Spacer`. Espaço **interno** de um componente (entre a borda e o conteúdo) → `padding`.

**Explicação aprofundada:** o projeto tem os dois estilos. `RowExample` e `ColumnExample` usam `spacedBy(8.dp)`: um único lugar define o espaço e ele não aparece antes do primeiro nem depois do último. `SpacerExample` usa `Spacer(Modifier.height(32.dp))` e `Spacer(Modifier.height(16.dp))`, espaços diferentes entre blocos, que `spacedBy` não expressa.

Diferenças que importam:
- **Itens condicionais:** com `Spacer` manual, `if (showBanner) { Banner(); Spacer(...) }` precisa carregar o espaçador junto, senão sobra um buraco. Com `spacedBy`, o item que não é emitido não gera espaço.
- **Padding no filho:** `padding(end = 8.dp)` em cada item deixa espaço depois do último e mistura a responsabilidade do pai com a do filho.
- **Área de toque:** `padding` antes de `clickable` fica fora do toque; depois, entra no toque. `Spacer` e `spacedBy` nunca são tocáveis.
- **Custo:** `Spacer` é um nó de layout a mais por espaço; `spacedBy` não cria nó. Em telas comuns é irrelevante; em item de lista repetido milhares de vezes, prefira `spacedBy`.

**Follow-ups prováveis:**
- *`spacedBy` com valor negativo funciona?* → sim: os filhos se sobrepõem (pilha de avatares). A ordem de desenho continua sendo a do código.
- *E espaço em volta da lista inteira?* → em layouts lazy, `contentPadding`; em `Row`/`Column`, `padding` no pai.

**O que diferencia uma resposta staff:** transformar a regra em convenção do time (lint ou revisão): "espaço entre irmãos é do pai". É o que permite mover um componente de uma tela para outra sem levar espaçamento escondido.

🛠️ Exemplo: `SpacerExample` em [`SpacerExample.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/spacer/presentation/component/SpacerExample.kt) e `RowExample` em [`RowExample.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/row/presentation/component/RowExample.kt). No app: Home → Foundation → Spacer / Row.

---

### 6. [Sênior] O que é um `Spacer`? Ele é sempre "espaço flexível"?

**Resposta curta:** é um layout vazio, sem filhos e sem desenho, cujo tamanho vem só do `modifier`. Ele é fixo com `height`/`width` e só é flexível com `Modifier.weight`. Sem modifier de tamanho, mede o mínimo das constraints (normalmente zero).

**Explicação aprofundada:** o catálogo descreve o `SpacerExample` como "Flexible empty space", mas todos os espaçadores do exemplo são fixos: `height(32.dp)`, `height(16.dp)`, `width(32.dp)`. Pela conta do código, a `Column` mede 132 dp de largura (a `Row` de baixo: 50 + 32 + 50) e 198 dp de altura (50 + 32 + 50 + 16 + 50), em qualquer tela. A versão flexível seria `Spacer(Modifier.weight(1f))`, que ocupa a sobra do eixo principal do pai e exige que o pai tenha tamanho limitado.

Armadilha comum: `Spacer(Modifier.height(16.dp))` dentro de uma `Row` só reserva altura (largura zero), e `Spacer(Modifier.width(16.dp))` dentro de uma `Column` só reserva largura. No exemplo, cada `Spacer` está no contêiner certo: `height` na `Column`, `width` na `Row`.

**Follow-ups prováveis:**
- *`Spacer` aparece para o leitor de tela?* → não: ele não tem semântica.
- *Por que as cores do exemplo são `Color.Red`, `Color.Blue`…?* → é um demo; num produto, cores fixas ignoram tema escuro e contraste. Os outros exemplos da categoria usam `MaterialTheme.colorScheme`.

**O que diferencia uma resposta staff:** dizer quando `Spacer` é a escolha errada: para respeitar barras do sistema, use os modifiers de insets (`windowInsetsPadding`, `safeDrawingPadding`) ou `Spacer(Modifier.windowInsetsBottomHeight(...))`, não um número fixo.

🛠️ Exemplo: `SpacerExample` em [`SpacerExample.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/spacer/presentation/component/SpacerExample.kt). No app: Home → Foundation → Spacer.

---

### 7. [Sênior] O que acontece com uma `Row` em idioma da direita para a esquerda (RTL)?

**Resposta curta:** a `Row` espelha sozinha: o primeiro filho vai para a direita, `Arrangement.Start` passa a significar "direita" e `padding(start = …)` vira padding à direita. Para **não** espelhar, use `Arrangement.Absolute.Left/Right` e `absolutePadding`.

**Explicação aprofundada:** a direção vem de `LocalLayoutDirection`. No `RowExample`, em árabe ou hebraico, as caixas apareceriam na ordem 3, 2, 1 da esquerda para a direita, que é a ordem de leitura correta para esses idiomas. O que não espelha sozinho: ícones direcionais (seta de voltar: use as variantes `AutoMirrored`), `offset(x = …)` com valor absoluto, desenho em `Canvas` e `Modifier.graphicsLayer { translationX = … }`.

Casos em que espelhar é errado: controles de mídia (o "play" aponta para a direita em qualquer idioma), números de telefone, gráficos com eixo de tempo definido pelo produto.

**Follow-ups prováveis:**
- *Como testar sem trocar o idioma do aparelho?* → `CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) { … }` num preview ou num teste; nas opções de desenvolvedor existe "forçar layout RTL".
- *Em layout customizado?* → `placeRelative` espelha; `place` não.

**O que diferencia uma resposta staff:** incluir RTL e fonte grande na matriz de previews e de testes de screenshot dos componentes do design system, para que o problema apareça no PR e não no lançamento em um novo mercado.

🛠️ Exemplo: `RowExample` em [`RowExample.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/row/presentation/component/RowExample.kt). No app: Home → Foundation → Row.

---

### 8. [Sênior] Por que o `GridExample` tem `Modifier.height(200.dp)`? O que acontece se você colocar um `LazyVerticalGrid` dentro de uma `Column` com `verticalScroll`?

**Resposta curta:** um layout lazy vertical precisa de **altura máxima finita** para saber quantos itens compor. Um pai com `verticalScroll` mede os filhos com altura máxima infinita; o lazy recebe infinito e lança `IllegalStateException` (a mensagem diz que um componente rolável vertical foi medido com altura máxima infinita). A altura fixa dá um limite.

**Explicação aprofundada:** com altura infinita, o lazy teria que compor todos os itens, e deixaria de ser lazy. A biblioteca prefere falhar. No app, a galeria põe o exemplo dentro de uma `Box` com `weight(1f)`, que tem altura finita; o `height(200.dp)` do `GridExample` o deixa independente de quem o hospeda e limita a grade a uma janela de 200 dp que rola por dentro.

Saídas, da melhor para a pior:
1. **Um único contêiner lazy** para a tela: cabeçalho e rodapé viram `item { }` (na grade, com `span = { GridItemSpan(maxLineSpan) }`).
2. Altura limitada na grade (`height`, `heightIn(max = …)`, `weight(1f)` numa `Column` sem scroll).
3. Se a grade é pequena e não precisa ser lazy: `FlowRow` ou um layout não lazy dentro da `Column` rolável.

A opção 2 cria rolagem aninhada na mesma direção: funciona, mas o usuário rola "uma janela dentro da tela".

**Follow-ups prováveis:**
- *E `LazyRow` dentro de `LazyColumn`?* → direções diferentes: funciona. É o padrão de carrosséis.
- *E `LazyColumn` com `Modifier.height(IntrinsicSize.Min)` no pai?* → layouts lazy não suportam medidas intrínsecas: eles só sabem o tamanho dos itens depois de compô-los.

**O que diferencia uma resposta staff:** tratar isso como decisão de arquitetura da tela (uma tela = uma lista lazy com tipos de item), o que também resolve restauração de scroll, prefetch e impressões de analytics num lugar só.

🛠️ Exemplo: `GridExample` em [`GridExample.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/grid/presentation/component/GridExample.kt). No app: Home → Foundation → Grid.

---

### 9. [Sênior] `GridCells.Fixed`, `GridCells.Adaptive` e `GridCells.FixedSize`: qual a diferença? E como fazer um item ocupar a linha inteira?

**Resposta curta:** `Fixed(n)` → sempre `n` colunas de largura igual. `Adaptive(minSize)` → quantas colunas couberem com pelo menos `minSize`, dividindo a sobra igualmente. `FixedSize(size)` → colunas com exatamente `size`; a sobra é distribuída pelo `horizontalArrangement`. Para ocupar a linha: `item(span = { GridItemSpan(maxLineSpan) }) { … }`.

**Explicação aprofundada:** o `GridExample` usa `GridCells.Fixed(3)`: três colunas no celular em retrato e três colunas num tablet em paisagem, onde cada célula fica enorme. É a escolha certa quando o número de colunas é regra de produto (teclado numérico, calendário de 7 dias). Para catálogo de conteúdo, `Adaptive` responde à largura sem `if` de tamanho de tela; o projeto mostra isso em `AdaptiveGridExample` (categoria Layouts, tópico Adaptive), cujo KDoc aponta exatamente esse contraste.

O `GridExample` também usa três formas de espaço ao mesmo tempo, cada uma com um papel: `contentPadding` (em volta do conteúdo, rola junto com ele), `horizontalArrangement = spacedBy(8.dp)` (entre colunas) e `verticalArrangement = spacedBy(8.dp)` (entre linhas).

**Follow-ups prováveis:**
- *Posso implementar minha regra de colunas?* → sim: `GridCells` é uma interface; `calculateCrossAxisCellSizes` recebe o espaço disponível e o espaçamento e devolve a largura de cada coluna (ex.: primeira coluna com o dobro das outras).
- *Itens de alturas diferentes na mesma linha?* → a linha fica com a altura do maior; para "alvenaria", `LazyVerticalStaggeredGrid`.

**O que diferencia uma resposta staff:** amarrar a escolha a pontos de quebra do design system (largura mínima do card como token) e não a um número de colunas por tipo de aparelho, que quebra em janela redimensionável e dobrável.

🛠️ Exemplo: `GridExample` em [`GridExample.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/grid/presentation/component/GridExample.kt). No app: Home → Foundation → Grid.

---

### 10. [Sênior] As células do `GridExample` usam `aspectRatio(1f)` sem nenhum `size`. De onde vem o tamanho?

**Resposta curta:** da largura da coluna. A grade mede cada célula com largura fixa (a da coluna) e altura livre; `aspectRatio(1f)` pega essa largura e define a altura igual a ela. O resultado é um quadrado que acompanha a largura da tela.

**Explicação aprofundada:** `aspectRatio` tenta, em ordem, casar com a largura máxima, depois com a altura máxima, depois com os mínimos, e usa a primeira combinação que cabe nas constraints (o parâmetro `matchHeightConstraintsFirst` inverte a prioridade). Se nenhuma couber, ele não altera as constraints. Na grade, só a largura é limitada, então a largura manda.

Consequência no exemplo: a altura do conteúdo depende da largura da tela, mas a grade tem `height(200.dp)` fixos. Em telas mais largas as células crescem e menos linhas aparecem de uma vez; a grade rola por dentro.

Armadilha de ordem: `Modifier.aspectRatio(1f).padding(8.dp)` mantém o **nó** quadrado e o conteúdo fica menor; `padding(8.dp).aspectRatio(1f)` deixa o conteúdo quadrado e o nó maior. Com paddings iguais nos quatro lados dá no mesmo; com paddings diferentes, não.

**Follow-ups prováveis:**
- *E se o pai fixar largura **e** altura?* → as constraints fixas vencem; `aspectRatio` não consegue aplicar a proporção e o conteúdo fica com o tamanho imposto. A correção é no pai (não fixar as duas dimensões).
- *Imagem com proporção desconhecida?* → reserve o espaço com `aspectRatio` usando a proporção que o backend informa; evita o conteúdo "pular" quando a imagem carrega.

**O que diferencia uma resposta staff:** ligar ao indicador de produto: reservar espaço evita mudança de layout durante o carregamento, que causa toque no item errado.

🛠️ Exemplo: `GridExample` em [`GridExample.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/grid/presentation/component/GridExample.kt). No app: Home → Foundation → Grid.

---

### 11. [Sênior] Quando você **não** usaria `LazyColumn`/`LazyVerticalGrid` e ficaria com `Column`/`Row`?

**Resposta curta:** quando os itens são poucos e de quantidade conhecida, quando o contêiner precisa de medidas intrínsecas ou de `weight`, ou quando ele vive dentro de outro scroll na mesma direção. Lazy compensa quando a quantidade é grande ou desconhecida.

**Explicação aprofundada:** layout lazy compõe só o que está visível, mas cobra por isso: cada item é uma subcomposição, há controle de reuso e prefetch, não há `weight` entre itens, não há medidas intrínsecas, e o tamanho total do conteúdo é estimado (a barra de rolagem e `scrollToItem` trabalham com estimativa quando os itens têm tamanhos diferentes).

O `ColumnExample` tem três itens via `repeat(3)`: `Column` é a escolha certa. O `GridExample` tem nove itens fixos e mesmo assim usa `LazyVerticalGrid`: é um demo da API; num produto, nove células fixas caberiam em layout não lazy, que mediria o próprio conteúdo sem precisar de `height(200.dp)`.

**Follow-ups prováveis:**
- *`Column` com `verticalScroll` e 200 itens?* → compõe, mede e desenha os 200 logo na entrada da tela, e mantém todos na memória. Funciona, mas o custo está no primeiro frame.
- *Onde fica a fronteira?* → não há número mágico: depende do custo de cada item. A resposta honesta é medir (tempo do primeiro frame, Macrobenchmark).

**O que diferencia uma resposta staff:** pensar no que muda com os dados reais (lista que hoje tem 5 itens e amanhã tem 500) e definir no contrato da tela se a coleção é limitada.

🛠️ Exemplo: `ColumnExample` em [`ColumnExample.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/column/presentation/component/ColumnExample.kt) e `GridExample` em [`GridExample.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/grid/presentation/component/GridExample.kt). No app: Home → Foundation → Column / Grid.

---

### 12. [Staff] No sistema de Views, aninhar layouts era um problema clássico de performance. Três `Box` aninhadas, como no `BoxExample`, são um problema em Compose?

**Resposta curta:** não pelo mesmo motivo. Em Compose cada filho é medido uma vez por passada, então a profundidade custa linearmente, não exponencialmente. O que custa é número de nós, medidas intrínsecas em cascata, subcomposição e layouts que invalidam medida a cada frame.

**Explicação aprofundada:** em Views, `RelativeLayout` e `LinearLayout` com `layout_weight` mediam os filhos duas vezes; aninhados, o custo se multiplicava (a "dupla taxação"). Por isso se recomendava achatar a hierarquia com `ConstraintLayout`. Em Compose a regra de medir uma vez é imposta pelo runtime, e essa motivação desaparece.

O que continua valendo:
- Cada nó de layout é um objeto com modifiers, medida e, às vezes, camada de desenho. Dez mil nós custam memória e tempo de composição.
- **Medidas intrínsecas** (`IntrinsicSize.Min/Max`) fazem uma consulta extra pela subárvore antes da medição. Uma é barata; uma dentro da outra, em cada item de lista, soma.
- **`SubcomposeLayout`** (`BoxWithConstraints`, `Scaffold`, layouts lazy) compõe durante o layout: mais caro que um `Layout` simples.
- Ler estado que muda todo frame na fase errada (ex.: `Modifier.size(animado.dp)`) refaz composição e medida a cada frame.

**Follow-ups prováveis:**
- *Então posso aninhar à vontade?* → pode aninhar por clareza. Achate quando o profiler mostrar que mede/posiciona demais, não por regra herdada de Views.
- *Como medir?* → Layout Inspector (contagem de recomposições e de nós), traces do sistema com as seções de composição/medida/layout, Macrobenchmark com `FrameTimingMetric`.

**O que diferencia uma resposta staff:** desfazer o mito no time com evidência (um benchmark da tela real antes e depois de "achatar") e redirecionar o esforço para o que costuma pesar: estado lido na fase errada, listas sem `key` e parâmetros instáveis.

🛠️ Exemplo: `BoxExample` em [`BoxExample.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/box/presentation/component/BoxExample.kt). No app: Home → Foundation → Box.

---

### 13. [Staff] O tópico "Grid" só mostra `LazyVerticalGrid`. Que outras formas de grade existem em Compose e como você escolhe?

**Resposta curta:** quatro famílias: `LazyVerticalGrid`/`LazyHorizontalGrid` (muitos itens, células uniformes por linha), `LazyVerticalStaggeredGrid` (alturas diferentes), `FlowRow`/`FlowColumn` (poucos itens que quebram linha, sem colunas alinhadas) e o `Grid` não lazy de `androidx.compose.foundation.layout` (grade bidimensional com trilhas e áreas, no estilo CSS Grid). A escolha depende de quantidade de itens e de quem define a estrutura: os dados ou o layout.

**Explicação aprofundada:**

| Necessidade | Escolha |
|---|---|
| Catálogo com centenas de itens | `LazyVerticalGrid` |
| Feed de fotos com alturas variadas | `LazyVerticalStaggeredGrid` |
| Etiquetas/chips que quebram linha | `FlowRow` |
| Estrutura de tela: cabeçalho que ocupa duas colunas, painel lateral, área de conteúdo | `Grid` não lazy, `ConstraintLayout` ou `Row`/`Column` aninhadas |

O `Grid` não lazy está no classpath do projeto (Compose 1.13, `androidx.compose.foundation.layout.Grid`): recebe um bloco de configuração onde se declaram colunas e linhas (tamanho fixo, fração com `fr`, `minmax`), espaçamento (`gap`) e áreas nomeadas, e os filhos se posicionam com `Modifier.gridItem(...)`. É uma API recente: antes de adotar, confira no código-fonte da versão em uso se ainda exige opt-in experimental e qual é a assinatura atual. O projeto ainda não tem exemplo dela.

Diferença essencial: no lazy, a grade é guiada pelos **dados** (uma lista de itens) e só compõe o visível; no `Grid` não lazy, é guiada pelo **layout** (poucas regiões nomeadas), compõe tudo e, em troca, conhece o próprio tamanho, aceita ser colocada dentro de um scroll e permite itens que atravessam linhas e colunas.

**Follow-ups prováveis:**
- *Dá para ter um item ocupando duas linhas no `LazyVerticalGrid`?* → não: o `span` é só no eixo cruzado (colunas). Para isso, staggered grid ou grade não lazy.
- *E antes dessa API?* → `Row`/`Column` com `weight`, `ConstraintLayout`, ou um `Layout` customizado.

**O que diferencia uma resposta staff:** política de adoção de API experimental: encapsular num componente do design system, para que uma mudança de assinatura seja corrigida em um lugar, e ter testes de screenshot das telas que a usam.

🛠️ Exemplo: sem exemplo no app ainda (o tópico Grid tem só `GridExample`, com `LazyVerticalGrid`). No app: Home → Foundation → Grid.

---

### 14. [Staff] `ColumnExample` e `RowExample` põem um `Text` dentro de uma `Box` com `size(60.dp)`. O que acontece quando o usuário aumenta a fonte do sistema? Como você trataria isso num produto?

**Resposta curta:** a caixa continua com 60 dp e o texto cresce (ele é medido em `sp`, que acompanha a escala de fonte). Com conteúdo real, o texto quebra em linhas e é cortado pela caixa. Contêiner de texto deve ter tamanho **mínimo**, não fixo.

**Explicação aprofundada:** `dp` não acompanha a escala de fonte; `sp` acompanha. Nos exemplos o texto é um dígito ("1", "2", "3") e cabe mesmo ampliado, então o problema não aparece. Troque por "Confirmar" e ele aparece já na escala padrão.

O que fazer:
- `Modifier.sizeIn(minWidth = 60.dp, minHeight = 60.dp)` ou `defaultMinSize(...)` no lugar de `size(60.dp)`: o contêiner cresce com o conteúdo.
- `padding` em volta do texto em vez de altura fixa.
- Em linha com vários itens, permitir quebra (`FlowRow`) ou trocar `Row` por `Column` acima de certa escala de fonte.
- Limitar com `maxLines` + `TextOverflow.Ellipsis` só onde o conteúdo cortado está disponível em outro lugar.

Sobre alvo de toque: se essas caixas fossem clicáveis, 60 dp já passa do mínimo de 48 dp recomendado. Os componentes do Material garantem o mínimo sozinhos; uma `Box` com `clickable` não.

**Follow-ups prováveis:**
- *Como testar?* → preview com `fontScale` (`@Preview(fontScale = 2f)`), teste de screenshot nessa configuração e a configuração de tamanho de fonte do aparelho. Em Android 14+ a escala é não linear e chega a 200%.
- *Posso travar a fonte em `dp`?* → tecnicamente sim; é uma decisão que exclui usuários com baixa visão. Só em casos muito específicos (ex.: dígitos de um relógio que já ocupa a tela).

**O que diferencia uma resposta staff:** tornar "fonte a 200%" critério de aceite dos componentes do design system, com previews e screenshots obrigatórios, e tratar o corte de texto como defeito de acessibilidade com dono, não como detalhe visual.

🛠️ Exemplo: `ColumnExample` em [`ColumnExample.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/column/presentation/component/ColumnExample.kt) e `RowExample` em [`RowExample.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/row/presentation/component/RowExample.kt). No app: Home → Foundation → Column / Row.

---

### 15. [Staff] O `SpacerExample` usa 32 dp e 16 dp escritos direto no código. Num design system usado por dezenas de times, quem é dono do espaçamento?

**Resposta curta:** os valores pertencem ao design system (uma escala de tokens: por exemplo 4, 8, 12, 16, 24, 32); a **aplicação** do espaço entre irmãos pertence ao pai; o componente só é dono do próprio padding interno. Componente reutilizável não traz margem externa.

**Explicação aprofundada:** três regras que evitam a maior parte dos problemas:
1. **Componente sem margem externa.** Se `PrimaryButton` embute `padding(bottom = 16.dp)` por fora, toda tela que precisa de 8 dp tem que "descontar". O espaço entre componentes é decisão de quem os compõe.
2. **Tokens em vez de números.** Um objeto de espaçamento exposto pelo tema (via `CompositionLocal`, ao lado de cores e tipografia) permite mudar a densidade de todo o app, ou ter uma variante compacta para tablets, sem caçar literais.
3. **Uma forma preferida por caso.** `spacedBy(token)` para listas de irmãos; `Spacer` para exceções e espaço flexível; `contentPadding` para listas lazy.

Sobre migração: num app existente com milhares de literais, não se troca tudo de uma vez. Uma regra de lint marca literais `dp` novos em módulos de feature (com lista de exceções), e a troca dos antigos acontece quando o arquivo é tocado.

**Follow-ups prováveis:**
- *E quando o design pede 13 dp?* → primeiro perguntar se é intencional; se for recorrente, vira token; se for único, literal com comentário.
- *Os tokens variam por tamanho de tela?* → podem: margem lateral de 16 dp em telas compactas e 24 dp em telas médias é uma decisão comum. O token resolve isso num lugar.

**O que diferencia uma resposta staff:** falar do processo e não só da técnica: quem aprova um token novo, como o Figma e o código ficam sincronizados, e como se mede a adoção (literais restantes por módulo).

🛠️ Exemplo: `SpacerExample` em [`SpacerExample.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/spacer/presentation/component/SpacerExample.kt). No app: Home → Foundation → Spacer.

---

### 16. [Staff] `BoxExample()`, `RowExample()` e os demais não recebem parâmetro algum. Que API um componente de layout reutilizável deve expor?

**Resposta curta:** dados e callbacks obrigatórios primeiro, depois `modifier: Modifier = Modifier` como primeiro parâmetro opcional, aplicado **uma vez** ao nó raiz, e por último o conteúdo como slot (`content: @Composable () -> Unit`, de preferência com um escopo como `RowScope`). O componente emite um único nó raiz e não decide a própria posição nem a margem externa.

**Explicação aprofundada:** para um demo de galeria, função sem parâmetros é aceitável. Como componente, falta tudo o que permite reuso:
- **`modifier`:** sem ele, quem usa não consegue dar `weight`, `align`, `testTag`, `padding` nem tamanho. `BoxExample` fixa `size(150.dp)` por dentro: se o chamador precisar de 120 dp, tem que editar o componente. O padrão é o componente declarar um tamanho **padrão** e o `modifier` do chamador vir antes na cadeia, podendo sobrescrevê-lo.
- **Um nó raiz:** uma função que emite vários nós irmãos se comporta de forma diferente em `Row`, `Column` ou `Box`, e não tem onde aplicar o `modifier`.
- **Slot com escopo:** `content: @Composable RowScope.() -> Unit` deixa o chamador usar `weight` e `align` nos filhos. O projeto tem um exemplo de slot simples em `BoxSlotComponent` (`core/ui`).
- **Estado para fora:** o componente recebe valores e emite eventos; não guarda estado de negócio.

O `testTag("BoxExample")` fixo dentro do componente também é um sinal: com duas instâncias na tela, o teste não consegue distingui-las. Em componente reutilizável, a tag vem pelo `modifier` do chamador.

**Follow-ups prováveis:**
- *Por que `modifier` é o primeiro opcional?* → convenção das diretrizes de API do Compose: permite passar `modifier` sem nomear os outros opcionais e mantém as chamadas uniformes.
- *Posso aplicar o `modifier` num nó interno?* → não: quem chama espera afetar o componente como um todo (tamanho, posição, toque).

**O que diferencia uma resposta staff:** transformar as diretrizes em verificação automática (regras de lint para Compose, como as do projeto compose-rules; este repositório já usa testes de arquitetura com Konsist em `app/src/test/.../architecture/`) e revisar APIs de componentes como se revisa API pública: com proposta, exemplos de uso e política de depreciação.

🛠️ Exemplo: `BoxExample` em [`BoxExample.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/box/presentation/component/BoxExample.kt). No app: Home → Foundation → Box.

---

### 17. [Staff] O projeto tem `FoundationShowcaseTest`, que verifica `assertIsDisplayed()` em cada exemplo. Isso testa o layout? O que você escreveria?

**Resposta curta:** não. `assertIsDisplayed()` só diz que o nó existe e está visível. O teste do `SpacerExample` continuaria passando se os dois `Spacer` fossem apagados. Para layout, verifique **geometria** (tamanho e posição relativos) nos componentes base e use teste de screenshot para o conjunto.

**Explicação aprofundada:** três níveis, do mais barato ao mais caro:
1. **Asserts de geometria** com a API de teste do Compose: `assertWidthIsEqualTo`, `assertHeightIsEqualTo`, `assertTopPositionInRootIsEqualTo`, `getUnclippedBoundsInRoot()`. Para o `SpacerExample`, a propriedade a proteger é "o topo da caixa azul fica 32 dp abaixo da base da vermelha". Isso exige `testTag` em cada caixa: hoje só a `Column` tem tag.
2. **Testes de screenshot** para o que é difícil descrever em números (cores, cantos, alinhamento do conjunto), em configurações escolhidas: tema escuro, fonte grande, RTL, tela larga. O projeto já aplica o plugin de screenshot de previews do Android (`com.android.compose.screenshot`, em `app/build.gradle.kts`), que usa funções `@Preview` como casos de teste.
3. **Testes instrumentados** de jornada, poucos, para integração.

Dois cuidados: asserts de geometria comparam `dp` com tolerância e devem comparar posições **relativas** (não "x = 132 dp na tela"), para não quebrarem em outro aparelho; e os testes de geometria podem rodar na JVM com Robolectric, o que os torna baratos o bastante para rodar em todo PR. Hoje `FoundationShowcaseTest` está em `androidTest`, que exige emulador.

**Follow-ups prováveis:**
- *Screenshot não é frágil?* → é, se cobrir telas inteiras com dados reais. Em componentes isolados com dados fixos e tolerância configurada, é estável.
- *O que não automatizar?* → julgamento visual fino e leitura com TalkBack: revisão humana.

**O que diferencia uma resposta staff:** definir a pirâmide para o time (o que roda no PR, o que roda à noite), o dono das imagens de referência e o processo para atualizá-las, que é onde a prática costuma morrer.

🛠️ Exemplo: `BoxExample` em [`BoxExample.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/box/presentation/component/BoxExample.kt) e `SpacerExample` em [`SpacerExample.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/spacer/presentation/component/SpacerExample.kt); teste atual em `app/src/androidTest/kotlin/com/br/showcasejetpackcompose/FoundationShowcaseTest.kt`. No app: Home → Foundation → Box / Spacer.

---

### 18. [Staff] Em produção, uma grade como a do `GridExample`, mas com 10 mil produtos e imagens, engasga ao rolar. Como você investiga e o que costuma ser a causa?

**Resposta curta:** primeiro meço em build de release num aparelho de entrada (Macrobenchmark com `FrameTimingMetric`, trace do sistema) para saber se o tempo está em composição, medida/layout, desenho ou fora da UI (decodificação de imagem, GC). Depois ataco as causas comuns: itens sem `key` e sem `contentType`, parâmetros instáveis que impedem pular recomposição, imagens maiores que a célula, e trabalho pesado na composição do item.

**Explicação aprofundada:** o `GridExample` usa `items(9) { index -> … }`: sem `key`, a identidade do item é a posição. Com dados fixos não há problema. Com dados reais:
- **`key` estável** (id do produto): inserir, remover ou reordenar não faz os itens seguintes perderem estado (`remember`, animações) nem serem recompostos como se fossem outros; também é requisito para `animateItem()` e para manter a posição de scroll ancorada no item.
- **`contentType`:** permite reaproveitar a composição entre itens do mesmo tipo quando há cabeçalhos, banners e produtos na mesma grade.
- **Estabilidade:** a classe do item deve ser estável para o compilador (dados imutáveis; coleções imutáveis ou anotadas), e lambdas não devem capturar objetos instáveis. Os relatórios do compilador do Compose mostram quais funções não são "skippable".
- **Imagens:** pedir a imagem no tamanho da célula, com placeholder do mesmo tamanho (ver `aspectRatio`, pergunta 10), e não decodificar na thread principal.
- **Build:** medir em debug engana. Release com R8 e Baseline Profile muda o resultado, principalmente na primeira rolagem.

Sobre o que **não** é a causa habitual: a quantidade total de itens. Lazy compõe só a janela visível mais o prefetch; 10 mil ou 100 mil itens custam parecido para rolar. O que cresce é o custo de produzir e comparar a lista de dados, que deve ficar fora da composição (paginação, `Flow` no ViewModel).

**Follow-ups prováveis:**
- *Como evitar regressão?* → benchmark de rolagem da tela no CI com limite, e acompanhamento de frames lentos/congelados em produção (Android Vitals, ou `JankStats` com o nome da tela).
- *`derivedStateOf` ajuda?* → para estado derivado do scroll ("mostrar botão de voltar ao topo"), sim: evita recompor a cada pixel rolado.

**O que diferencia uma resposta staff:** começar pela métrica e pelo perfil do usuário (percentil de aparelhos de entrada, não o topo de linha do time), definir um orçamento por tela e dar um dono a ele.

🛠️ Exemplo: `GridExample` em [`GridExample.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/grid/presentation/component/GridExample.kt). No app: Home → Foundation → Grid.

---

### 19. [Staff] Code review: o que está errado?

Trecho hipotético, montado com os mesmos blocos dos exemplos da categoria (`Column`, `Row`, `Spacer`, `Box`, `LazyVerticalGrid`):

```kotlin
@Composable
fun ProfileScreen(user: User, photos: List<Photo>) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        Row {
            Avatar(user.avatarUrl, Modifier.size(64.dp))
            Spacer(Modifier.height(16.dp))
            Text(user.name, Modifier.weight(1f))
            Box(Modifier.size(60.dp, 32.dp), contentAlignment = Alignment.Center) {
                Text(user.planLabel)
            }
        }
        Spacer(Modifier.height(24.dp))
        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            modifier = Modifier.padding(8.dp)
        ) {
            items(photos.size) { index ->
                PhotoCell(photos[index], Modifier.padding(end = 8.dp, bottom = 8.dp))
            }
        }
    }
}
```

**Problemas:**
1. `LazyVerticalGrid` dentro de `Column` com `verticalScroll`, sem altura limitada: recebe altura máxima infinita e lança `IllegalStateException` na medição (pergunta 8).
2. `Spacer(Modifier.height(16.dp))` dentro de uma `Row`: reserva altura e largura zero; avatar e nome ficam colados (pergunta 6).
3. `Box` com `size(60.dp, 32.dp)` em volta de um texto variável: o rótulo do plano é cortado com texto longo ou fonte ampliada (pergunta 14).
4. `items(photos.size)` sem `key`: a identidade é a posição; ao inserir ou remover uma foto, os itens seguintes perdem estado e animação (pergunta 18).
5. Espaçamento feito com `padding(end, bottom)` em cada célula e `padding` no modifier da grade: sobra espaço depois da última coluna e da última linha, e o conteúdo é cortado na borda da grade em vez de rolar por baixo dela (pergunta 5).
6. A função não recebe `modifier`, a `Row` não tem `verticalAlignment` (o texto fica no topo, desalinhado do avatar) e não há `fillMaxWidth` nela, embora haja `weight` (funciona porque `weight` já ocupa a sobra, mas a intenção fica implícita).

**Versão corrigida:**

```kotlin
@Composable
fun ProfileScreen(
    user: User,
    photos: List<Photo>,
    modifier: Modifier = Modifier,
) {
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 104.dp),
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item(
            key = "header",
            span = { GridItemSpan(maxLineSpan) },
            contentType = "header",
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Avatar(user.avatarUrl, Modifier.size(64.dp))
                Text(user.name, Modifier.weight(1f))
                Box(
                    modifier = Modifier.defaultMinSize(minWidth = 60.dp, minHeight = 32.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(user.planLabel)
                }
            }
        }
        items(photos, key = { it.id }, contentType = { "photo" }) { photo ->
            PhotoCell(photo, Modifier.aspectRatio(1f))
        }
    }
}
```

A tela vira **um** contêiner lazy: o cabeçalho é um item que ocupa a linha inteira, o espaço entre células pertence à grade, e as colunas se adaptam à largura. 🛠️ Exemplo: os blocos vêm de `GridExample` em [`GridExample.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/grid/presentation/component/GridExample.kt), `SpacerExample` em [`SpacerExample.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/spacer/presentation/component/SpacerExample.kt) e `ColumnExample` em [`ColumnExample.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/column/presentation/component/ColumnExample.kt). No app: Home → Foundation → Grid / Spacer / Column.

---

**Pergunta-síntese para treinar em voz alta:** *"Desenhe a tela de vitrine de uma loja: cabeçalho com saudação e saldo, uma linha de categorias, e uma grade de produtos com milhares de itens. Ela precisa funcionar em celular, dobrável e tablet, em árabe e com fonte a 200%. Quais contêineres você usa (`Box`, `Row`, `Column`, grade lazy), onde fica cada espaçamento e quem é dono dele, o que é lazy e o que não é, e que testes garantem que o layout não regride?"*
