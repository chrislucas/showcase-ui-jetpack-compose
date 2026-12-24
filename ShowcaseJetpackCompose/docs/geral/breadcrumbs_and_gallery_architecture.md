# Breadcrumbs, Navegação e Catálogo de Componentes

Documento de design para: (1) descrever o projeto, (2) explicar a arquitetura e a
navegação atual, (3) catalogar os componentes do pacote `ui.examples` que ainda não
aparecem na galeria e propor a estratégia de organização com `ModalNavigationDrawer`,
e (4) especificar o componente de **breadcrumbs** global, com código e análise da
estratégia de contração.

---

## 1. Descrição do projeto

**ShowcaseJetpackCompose** é um aplicativo Android construído inteiramente com Jetpack
Compose (Material Design 3) que funciona como uma galeria de referência de UI. Ele
demonstra componentes, layouts fundamentais, tratamento de entrada/toque, animações,
gerenciamento de estado (snapshot system, `remember`/`rememberSerializable`) e padrões
de navegação. Características principais:

- **Explorador categorizado**: um menu lateral (`ModalNavigationDrawer`) organiza os
  exemplos em domínios (Components, Foundation Layout, Layout App, Touch and Input,
  Settings).
- **Galeria em pager**: cada categoria abre um `HorizontalPager` (`ExampleGallery`) que
  permite deslizar entre exemplos individuais, cada um encapsulado em um `ExampleModel`.
- **Tema dinâmico multi-cor**: `SettingsScreen` + `SettingsStore` (DataStore) persistem
  modo escuro e cor base, aplicados globalmente por `ShowcaseJetpackComposeTheme`.
- **Edge-to-edge** e **Navigation 3** (arquitetura de navegação orientada a estado).

### Stack técnica
- Kotlin + Jetpack Compose (Material 3)
- **Jetpack Navigation 3** (`NavDisplay`, `rememberNavBackStack`, `entryProvider`)
- Coroutines & Flow, DataStore (persistência), Kotlinx Serialization
- Coil (imagens), MockK + Compose Test (testes UI no padrão Given/When/Then)

---

## 2. Arquitetura e navegação

### 2.1 Estrutura de pacotes (resumo)

```
com.br.showcasejetpackcompose
├── MainActivity.kt                 # setContent { MainScreen() }, edge-to-edge
├── navigation/
│   └── Destination.kt              # sealed interface Destination : NavKey
├── data/
│   └── SettingsStore.kt            # DataStore: isDarkMode, themeColorIndex
├── ui/
│   ├── MainScreen.kt               # Drawer + Scaffold + TopAppBar + NavDisplay
│   ├── components/
│   │   └── ExampleGallery.kt       # HorizontalPager, ExampleCard, FullScreenExampleSlide
│   ├── screens/
│   │   ├── CategoryScreens.kt      # ComponentsScreen, FoundationLayoutScreen, ...
│   │   └── SettingsScreen.kt
│   ├── theme/                      # ShowcaseJetpackComposeTheme, cores, tipografia
│   ├── utils/                      # ModifierExtension, MaterialColors
│   ├── multiplespreviews/          # utilitários de @Preview
│   └── examples/                   # <-- catálogo real de exemplos (ver seção 3)
```

### 2.2 Modelo de navegação atual

A navegação é **orientada a estado** via Navigation 3:

- `Destination` é uma `sealed interface ... : NavKey` com objetos: `Components`,
  `FoundationLayout`, `LayoutApp`, `TouchAndInput`, `Settings`.
- `MainScreen` mantém `val backStack = rememberNavBackStack(Destination.Components)` e
  deriva `val currentKey = backStack.lastOrNull() as? Destination`.
- O `ModalNavigationDrawer` lista as categorias. Cada `DrawerItem` faz
  `backStack.clear(); backStack.add(destino)` — ou seja, hoje a navegação é **plana**
  (uma categoria de topo por vez, sem hierarquia real de subcategorias).
- O `TopAppBar` mostra o título derivado do `currentKey` num `when(...)`.
- `NavDisplay(backStack, onBack = ...)` resolve cada `Destination` via `entryProvider`
  para a tela correspondente (`ComponentsScreen()`, etc.).
- Cada tela de categoria monta uma `List<ExampleModel>` fixa e a entrega a
  `ExampleGallery(examples)`.

```kotlin
// ExampleModel.kt — a unidade de catálogo
data class ExampleModel(
    val title: String,
    val description: String,
    val fullScreenSlide: Boolean = false,
    val content: @Composable () -> Unit,
)
```

### 2.3 Como navegar entre os componentes hoje

1. Drawer (menu lateral) → escolhe a **categoria** (troca o `NavKey` do topo do backstack).
2. `HorizontalPager` → desliza entre os **exemplos** daquela categoria.
3. Não existe nível intermediário (subcategoria). Só há 4 categorias com listas
   hardcoded em `CategoryScreens.kt`.

### 2.4 Limitação central (o "gap")

O pacote `ui.examples` contém **muito mais exemplos do que a galeria expõe**. Hoje só
estão catalogados:

- **Components**: `ButtonsExample`, `CardsExample`, `ChipsExample`
- **Foundation Layout**: `BoxExample`, `ColumnExample`, `RowExample`, `SpacerExample`, `GridExample`
- **Layout App**: `ListExample`, `FlowExample`, `AdaptiveExample`, `IntrinsicExample`
- **Touch and Input**: `GestureExample`

Ou seja, ~13 exemplos catalogados de dezenas existentes. Toda a árvore de
`examples/components/{animation, bottomsheets, navigationdrawer, textfield, menus,
slider, ...}`, `examples/states/snapshot`, `examples/runtime`, `examples/graphics`,
`examples/input/text/...` está **fora** da galeria.

---

## 3. Componentes que faltam catalogar + estratégia de organização

### 3.1 Inventário dos exemplos não catalogados

Agrupados por uma hierarquia **Categoria → Subcategoria → Exemplo** (o entry-point
composable está entre parênteses). Itens já catalogados foram omitidos.

**Components**
- Selection & Input
  - Checkbox (`CheckboxExample`)
  - Radio Button (`RadioButtonExample`)
  - Switch (`SwitchExample`)
  - Slider (`SliderExample`)
- Pickers
  - Date Picker (`DatePickerExample`)
  - Time Picker (`TimePickerExample`)
- Feedback & Containers
  - Dialog (`DialogExample`)
  - Progress Indicator (`ProgressIndicatorExample`)
  - Divider (`DividerExample`)
  - Tooltip (`TooltipExample`)
  - Carousel (`CarouselExample`)
  - Menus (`MenusExample`)
- Bottom Sheets
  - Modal Bottom Sheet (`ModalBottomSheetComponent`)
  - Partial Bottom Sheet (`PartialBottomSheetComponent`)
  - Adaptive (pasta `bottomsheets/adaptative` — em construção)
- Navigation
  - Standard/Permanent Drawer (`PermanentNavigationDrawerSlot`)
  - Modal Drawer Slot (`ModalNavigationDrawerSlot`)
  - Modal Drawer Control Behavior (`ModalDrawerControlBehavior`)
  - Responsive Drawer (`ResponsiveApp`)
  - Navigation Rail / Bottom Navigation (stubs — em construção)
- Text Fields
  - Input só números / maxLength (`InputTransformationOnlyNumberMaxLength`)
  - Keyboard Options (`AllKeyBoardOptions`)
  - TextFieldState básico (`SimpleTextFieldState`)
  - Observer de estado (`BasicTextInputSearch`)
  - Output transformation — telefone (`PhoneScreen`)
  - Form com ViewModel (`FormScreen`)
- Resources / Images
  - Resources (`ResourcesExample`)
  - Load images / Vector vs Painter (stubs)
- Animation
  - Easing curves (`EasingCurves`), custom easing
  - Spring physics (em construção)
  - Value-based / low-level (em construção)
  - Animated vector images (stub)

**Foundation Layout** (extras além dos 5 já catalogados)
- Slots: `BoxSlotComponent`, `ColumnSlotComponent`, `CenteredColumnSlotComponent`

**Layout App** (extras além dos 4 já catalogados)
- Constraints (`ConstraintsExample`)
- Flex Box (`FlexBoxExample`)
- Alignment Lines (`AlignmentLinesExample`)
- Modifier Order (`ModifierOrderExample`)
- Custom Modifiers (`CustomModifiersExample`)
- Adaptive Grid (`AdaptiveGridExample`)
- Visibility Tracking (`VisibilityTrackingExample`)
- FlowRow: `BoxItems`, `FlowRowBoxItemsVerticalArrangement`, alternating grid
- Custom Layouts (`custom/CustomLayouts`)

**Touch and Input** (extras)
- Text input: BR cellphone mask value/state based (`BrazilianCellphoneTextField`,
  `BrazilianCellphoneMaskValueBased`, `BrazilianCellphoneMaskStateBased`), only-numbers
  (`InputTextOnlyNumbers`), textfield state, configure text field
- Tap & Press: combined click (`CombinedClickComponent`)
- Touch: haptic feedback (`HapticFeedbacks`)

**State (nova categoria sugerida)**
- Snapshot: `SnapshotStateMap` (`CartComponent`), `SnapshotStateList`, snapshot system,
  improve app performance

**Runtime / State Lifespan (nova categoria sugerida)**
- Remember (`RememberProfileScreen`)
- Remember Serializable (`RememberSerializableProfileScreen`, `ProfileScreen` com VM)
- State lifespan

**Graphics (nova categoria sugerida)**
- Shapes (`HexagonShape`)

> Observação: vários arquivos são **stubs** (100–300 bytes, sem entry-point público
> real ainda). A estratégia abaixo trata isso marcando-os como "planejado" para não
> quebrar a build ao referenciá-los.

### 3.2 Estratégia de organização recomendada

O problema central é que hoje **categoria/subcategoria/exemplo vivem espalhados** entre
o `sealed interface Destination` (categorias) e listas hardcoded (exemplos), sem um
nível de subcategoria. Para suportar o menu lateral por categorias **e** o breadcrumb
hierárquico, recomendo introduzir um **modelo de catálogo em árvore, único e como fonte
de verdade**.

```kotlin
// ui/catalog/CatalogNode.kt
sealed interface CatalogNode {
    val id: String        // slug estável, ex.: "components/textfield/phone"
    val title: String     // rótulo exibido (breadcrumb, drawer, topbar)
}

/** Nó agrupador: categoria ou subcategoria. */
data class CatalogGroup(
    override val id: String,
    override val title: String,
    val icon: ImageVector? = null,
    val children: List<CatalogNode>,
) : CatalogNode

/** Folha: um exemplo concreto renderizável. */
data class CatalogLeaf(
    override val id: String,
    override val title: String,
    val description: String,
    val fullScreenSlide: Boolean = false,
    val status: Status = Status.Ready,   // Ready | Planned (para stubs)
    val content: @Composable () -> Unit,
) : CatalogNode {
    enum class Status { Ready, Planned }
}
```

Um único `Catalog.kt` monta a árvore:

```kotlin
// ui/catalog/Catalog.kt
val catalog: List<CatalogGroup> = listOf(
    CatalogGroup(
        id = "components", title = "Components", icon = Icons.Rounded.Widgets,
        children = listOf(
            CatalogGroup(
                id = "components/selection", title = "Selection & Input",
                children = listOf(
                    CatalogLeaf("components/selection/checkbox", "Checkbox",
                        "Material 3 checkboxes") { CheckboxExample() },
                    CatalogLeaf("components/selection/radio", "Radio Button",
                        "Single choice") { RadioButtonExample() },
                    CatalogLeaf("components/selection/switch", "Switch",
                        "Toggle on/off") { SwitchExample() },
                    CatalogLeaf("components/selection/slider", "Slider",
                        "Range selection") { SliderExample() },
                ),
            ),
            CatalogGroup(
                id = "components/textfield", title = "Text Fields",
                children = listOf(
                    CatalogLeaf("components/textfield/phone", "Phone Output",
                        "outputTransformation") { PhoneScreen() },
                    CatalogLeaf("components/textfield/keyboard", "Keyboard Options",
                        "keyboardOptions") { AllKeyBoardOptions() },
                    // ...
                ),
            ),
            // ... demais subgrupos
        ),
    ),
    // Foundation Layout, Layout App, Touch and Input, State, Runtime, Graphics ...
)
```

Benefícios:
- **Fonte de verdade única** para drawer, topbar, galeria e breadcrumbs.
- Suporta **hierarquia arbitrária** (categoria → subcategoria → exemplo), que é o que o
  breadcrumb precisa.
- `id` como slug estável permite navegação por path e deep-linking.
- `status = Planned` deixa stubs visíveis no menu sem quebrar a build.

**Migração incremental (sem big-bang):**
1. Criar `CatalogNode`/`Catalog` e popular só com o que já é catalogado (paridade).
2. Adaptar `MainScreen` para dirigir o drawer a partir de `catalog` (ver 3.3).
3. Ir adicionando os exemplos não catalogados subgrupo a subgrupo, rodando o build a
   cada lote.
4. Manter `Destination`/`CategoryScreens` funcionando até a árvore cobrir tudo, então
   remover o código morto.

### 3.3 Drawer por categorias a partir do catálogo

O `ModalNavigationDrawer` passa a iterar os grupos de topo do `catalog` e, ao expandir,
lista as subcategorias. A seleção define o **path atual** (lista de `id`s do root até o
nó), que é exatamente o que o breadcrumb consome.

```kotlin
// pseudo: estado de navegação hierárquico
data class CatalogPath(val nodes: List<CatalogNode>)   // ex.: [Components, TextFields, Phone]

val currentPath: MutableState<CatalogPath>  // hoisted em MainScreen
```

O drawer navega a **grupos**; o `HorizontalPager` renderiza as **folhas** (`CatalogLeaf`)
do grupo atual. A `TopAppBar` deixa de usar `when(currentKey)` e passa a usar
`currentPath.nodes.last().title`.

---

## 4. Componente Breadcrumbs (global)

### 4.1 Objetivos

- Aparecer em **todas as telas**, logo abaixo da `TopAppBar`.
- Refletir o **path atual** (categoria → subcategoria → ... → exemplo).
- Cada segmento é **clicável** e navega para aquele nível.
- Nunca ocupar mais de **uma linha** — daí a estratégia de contração (seção 4.4).

### 4.2 Onde plugar para aparecer em todas as telas

O ponto único é o `Scaffold` de `MainScreen`. Colocando o breadcrumb num slot logo
abaixo do `topBar` (ou como segunda linha dentro de uma `Column` no `topBar`), toda tela
renderizada pelo `NavDisplay` o herda automaticamente — sem tocar em cada tela.

```kotlin
Scaffold(
    topBar = {
        Column {
            TopAppBar(
                title = { Text(currentPath.nodes.last().title) },
                navigationIcon = {
                    IconButton(onClick = { scope.launch { drawerState.open() } }) {
                        Icon(Icons.Default.Menu, contentDescription = "Open Drawer")
                    }
                },
            )
            Breadcrumbs(
                path = currentPath.nodes,
                onNavigate = { node -> currentPath.value = truncatePathTo(node) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
            )
        }
    },
) { innerPadding ->
    Box(Modifier.padding(innerPadding).fillMaxSize()) {
        NavDisplay(/* ... renderiza a folha/grupo do currentPath ... */)
    }
}
```

Como `currentPath` é hoisted em `MainScreen` e o `NavDisplay` fica dentro do mesmo
`Scaffold`, o breadcrumb é **verdadeiramente global**: nenhuma tela precisa declará-lo.

### 4.3 Código da UI do Breadcrumbs

Modelo de item e composable. A lógica de contração fica isolada em `buildCrumbItems`
para ser testável.

```kotlin
// ui/components/breadcrumbs/Breadcrumbs.kt
package com.br.showcasejetpackcompose.ui.components.breadcrumbs

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

/** Item já resolvido para renderização (após contração). */
sealed interface CrumbItem {
    data class Crumb(val node: CatalogNode, val isCurrent: Boolean) : CrumbItem
    /** Reticências: guarda os nós ocultos para exibi-los num menu. */
    data class Overflow(val hidden: List<CatalogNode>) : CrumbItem
}

@Composable
fun Breadcrumbs(
    path: List<CatalogNode>,
    onNavigate: (CatalogNode) -> Unit,
    modifier: Modifier = Modifier,
    maxVisible: Int = 4,
) {
    if (path.isEmpty()) return
    val items = remember(path, maxVisible) { buildCrumbItems(path, maxVisible) }

    Row(
        modifier = modifier
            .horizontalScroll(rememberScrollState())   // fallback anti-overflow
            .semantics { contentDescription = "Trilha de navegação" },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        items.forEachIndexed { index, item ->
            if (index > 0) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 2.dp),
                )
            }
            when (item) {
                is CrumbItem.Crumb -> CrumbLabel(item, onNavigate)
                is CrumbItem.Overflow -> OverflowCrumb(item, onNavigate)
            }
        }
    }
}

@Composable
private fun CrumbLabel(item: CrumbItem.Crumb, onNavigate: (CatalogNode) -> Unit) {
    val color = if (item.isCurrent) MaterialTheme.colorScheme.onSurface
                else MaterialTheme.colorScheme.primary
    TextButton(
        onClick = { if (!item.isCurrent) onNavigate(item.node) },
        enabled = !item.isCurrent,
        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp),
    ) {
        Text(
            text = item.node.title,
            color = color,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.widthIn(max = 160.dp),
        )
    }
}

/** Reticências CLICÁVEL: abre um menu com os nós ocultos (ver seção 4.4). */
@Composable
private fun OverflowCrumb(item: CrumbItem.Overflow, onNavigate: (CatalogNode) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        TextButton(
            onClick = { expanded = true },
            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp),
            modifier = Modifier.semantics {
                contentDescription = "Mostrar ${item.hidden.size} níveis ocultos"
            },
        ) {
            Text("…", style = MaterialTheme.typography.labelLarge,
                 color = MaterialTheme.colorScheme.primary)
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            item.hidden.forEach { node ->
                DropdownMenuItem(
                    text = { Text(node.title) },
                    onClick = { expanded = false; onNavigate(node) },
                )
            }
        }
    }
}
```

Lógica de contração pura (fácil de testar isoladamente):

```kotlin
// mesma pasta — sem dependência de Compose, testável em unit test JVM
fun buildCrumbItems(path: List<CatalogNode>, maxVisible: Int = 4): List<CrumbItem> {
    if (path.size <= maxVisible) {
        return path.mapIndexed { i, n -> CrumbItem.Crumb(n, isCurrent = i == path.lastIndex) }
    }
    // Regra pedida: raiz (pai) + reticências + antepenúltimo + último.
    val root = path.first()
    val last = path.last()
    val beforeLast = path[path.size - 2]
    val hidden = path.subList(1, path.size - 2)   // tudo entre root e (beforeLast, last)
    return listOf(
        CrumbItem.Crumb(root, isCurrent = false),
        CrumbItem.Overflow(hidden),
        CrumbItem.Crumb(beforeLast, isCurrent = false),
        CrumbItem.Crumb(last, isCurrent = true),
    )
}
```

Exemplo: para o path
`Components > Text Fields > State > Samples > Form`
o resultado é `Components  >  …  >  Samples  >  Form`, exatamente o formato pedido
(pai + contração + antecessora + última), e o `…` abre um menu com `Text Fields` e
`State`.

### 4.4 Análise: a contração com reticências é boa ideia?

**Resumo da recomendação:** a regra que você descreveu (pai + `…` + antepenúltimo +
último quando `> 4`) é uma **boa base e é um padrão consagrado** ("first + last-two with
middle ellipsis"). O ajuste importante é **tornar as reticências clicáveis** (um
`DropdownMenu` que revela os níveis escondidos), e não um texto passivo. Isso resolve o
maior defeito da contração: perder o acesso aos níveis intermediários — crítico num app
de navegação por toque, onde não há hover.

Por que essa estratégia e não outra:

| Estratégia | Cabe em 1 linha? | Preserva navegação p/ níveis ocultos? | Adequada a toque/mobile? | Veredito |
|---|:--:|:--:|:--:|---|
| **Reticências passivas** (só `…`) | Sim | ❌ Não | Neutra | Evitar: esconde e não devolve |
| **Reticências clicáveis + menu** (recomendado) | Sim | ✅ Sim | ✅ Boa | **Melhor** |
| Scroll horizontal do trilho | Sim | ✅ Sim | Média (descoberta ruim) | Bom como *fallback* |
| Só última + botão "voltar" | Sim | Parcial | Boa | Perde contexto de hierarquia |
| Quebrar em 2 linhas | ❌ Não | ✅ Sim | Boa | Viola o requisito de 1 linha |

Recomendação combinada e à prova de falhas:
1. **Regra de contração** como você definiu, com **`maxVisible = 4`** (pai + `…` +
   antepenúltimo + último). Mantém o começo (onde você está) e o fim (onde você chegou),
   que é o que o usuário mais precisa.
2. **Reticências clicáveis** (`DropdownMenu`) para recuperar o meio escondido — cobre o
   ponto fraco da contração.
3. **`horizontalScroll` no `Row`** como *fallback* defensivo: se, mesmo contraído, os
   títulos forem longos e estourarem a largura, o trilho rola em vez de quebrar linha.
4. **Truncar cada rótulo** com `maxLines = 1` + `TextOverflow.Ellipsis` + `widthIn(max)`
   para um único título muito longo não empurrar os demais.

Observações finais de design:
- **Acessibilidade**: `contentDescription` na trilha e no overflow ("Mostrar N níveis
  ocultos") já incluídos no código; o item atual fica `enabled = false` para não ser
  navegável e ser anunciado como destino corrente.
- **Consistência com Material**: use `KeyboardArrowRight` como separador e cores
  `primary` (clicável) / `onSurface` (atual).
- **Testabilidade**: `buildCrumbItems` é uma função pura — dá para cobrir os casos
  `<= 4`, `== 5` e `> 5` em unit tests JVM (padrão Given/When/Then usado no projeto),
  sem instrumentação.
