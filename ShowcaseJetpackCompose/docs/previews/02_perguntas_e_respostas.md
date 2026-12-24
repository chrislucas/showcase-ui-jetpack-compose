# Previews — Perguntas e respostas (sênior → staff)

> Leia o [`README.md`](README.md) da categoria antes: ele lista cada exemplo e o arquivo. Pratique no app (**Home → Previews**) e, principalmente, no painel de preview do Android Studio: cada pergunta indica o exemplo que a demonstra.
> Etiquetas: **[Sênior]** domínio da API e das armadilhas · **[Staff]** design, escala (muitos times e telas), migração, CI, influência na organização.
> Versões do projeto: Compose BOM 2026.11 (Compose 1.13), Kotlin 2.4, AGP 9.5, Compose Preview Screenshot Testing `0.0.1-alpha16` (ferramenta experimental: confira a documentação antes de citar tarefa ou DSL). Este documento não traz medições: onde um número seria necessário, a resposta diz como medir.

## Índice

| # | Pergunta | Nível | Exemplo |
|---|---|---|---|
| 1 | O que acontece quando o Studio desenha um `@Preview`, e o que isso não prova? | Sênior | `BoxPreview` |
| 2 | O que é multi-preview e o que acontece ao combinar duas anotações? | Sênior | `Greeting` |
| 3 | Anotação própria ou os modelos prontos do Compose? | Sênior | `FontScalePreview` |
| 4 | Como escolher a matriz de previews sem explodir a quantidade? | Staff | `UiModePreview` |
| 5 | `@LocalePreview` no `Greeting` testa a tradução? | Sênior | `Greeting` |
| 6 | Por que um preview com `UI_MODE_NIGHT_YES` pode mentir sobre o tema escuro? | Sênior | `BoxPreview` |
| 7 | Para que serve `PreviewParameterProvider`? | Sênior | `PhoneScreenPreview` |
| 8 | Como tornar visível em preview uma tela que usa `ViewModel`? | Sênior | `ProfileScreen`, `FormScreen` |
| 9 | Quando `LocalInspectionMode` é aceitável em código de produção? | Staff | `ShowcaseJetpackComposeTheme` |
| 10 | Como funciona o Compose Preview Screenshot Testing? | Sênior | `ButtonsExampleTest` |
| 11 | O teste de screenshot deste projeto ficou sem compilar. O que isso ensina? | Staff | `PhoneScreenScreenshotTest` |
| 12 | Como manter imagens de referência confiáveis e determinísticas? | Staff | `ButtonsExampleTest` |
| 13 | Preview screenshot, Paparazzi, Roborazzi ou teste instrumentado? E a migração do plugin? | Staff | `PhoneScreenScreenshotTest` |
| 14 | Como usar preview como contrato de design system? | Staff | `ButtonsExample` |
| 15 | Code review: teste de screenshot do campo de telefone | Staff | `PhoneScreenScreenshotTest` |

---

### 1. [Sênior] O que acontece quando o Android Studio desenha um `@Preview`, e o que isso não prova?

**Resposta curta:** o Studio compila o módulo, encontra as funções anotadas e as executa na sua máquina com o **Layoutlib**, uma versão do framework Android feita para rodar fora do aparelho. O resultado é uma imagem muito próxima da real, sem emulador. Ele prova que o composable desenha com **aqueles** dados e **aquela** configuração. Não prova comportamento, desempenho nem integração.

**Explicação aprofundada:** `@Preview` é só metadado: nome, grupo, dispositivo, idioma, escala de fonte, `uiMode`. A função continua sendo Kotlin comum e pode ser chamada pelo app, como o catálogo faz com `BoxPreview`. A documentação lista três limites: sem rede, sem acesso a arquivos, e algumas APIs de `Context` incompletas. Na prática, também ficam de fora:

| O preview mostra bem | O preview não prova |
|---|---|
| layout, tipografia, cores, corte de texto | desempenho, recomposição, travamentos |
| reação a fonte grande, idioma, tamanho | navegação real, permissões, ciclo de vida |
| estados difíceis de reproduzir (erro, vazio) | diferenças de fabricante e de GPU |
| | leitura pelo TalkBack de ponta a ponta |

O modo interativo aceita cliques e digitação, mas continua no mesmo ambiente isolado. "Run Preview" instala no aparelho, porém os argumentos da anotação (`locale`, `widthDp` e outros) **não** são aplicados: vale a configuração do aparelho.

**Follow-ups prováveis:**
- *A função de preview precisa ser pública?* → não. `private` evita que outro arquivo passe a depender dela. Aqui `BoxPreview` é pública porque virou conteúdo da galeria, o que mistura dois papéis: seria melhor um `BoxExample` e um `BoxPreview` privado que o chama.
- *Preview vai para o APK de release?* → as funções estão no `main`; o R8 pode removê-las se ninguém as chama. A dependência pesada, `ui-tooling`, deve ficar em `debugImplementation`, como em [`app/build.gradle.kts`](../../app/build.gradle.kts); só `ui-tooling-preview` fica em `implementation`.

**O que diferencia uma resposta staff:** posicionar o preview na estratégia de qualidade: é o ciclo de feedback mais barato para **aparência**, e por isso cada tela deve ser desenhada para caber nele, sem fingir que ele substitui teste de comportamento.

🛠️ Exemplo: `BoxPreview` em [`BoxComponent.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/multipreview/presentation/component/BoxComponent.kt) (Home → Previews → Multi-preview → Box).

---

### 2. [Sênior] O que é multi-preview e o que acontece quando você combina duas anotações?

**Resposta curta:** é uma `annotation class` anotada com vários `@Preview`. Quem a usa ganha todas as variações de uma vez. Combinar duas anotações **soma** as variações, não multiplica: cada uma desenha só o próprio conjunto.

**Explicação aprofundada:** `Greeting` usa duas:

```kotlin
@LocalePreview      // 4 variações: pt, es, ko, ar
@FontScalePreview   // 3 variações: 0.85, 1 e 3
@Composable
fun Greeting() { /* ... */ }
```

O resultado são 4 + 3 = 7 previews, não 12. "Árabe com fonte grande" **não aparece**. Se essa combinação importa, declare-a: `@Preview(name = "Árabe, fonte grande", locale = "ar", fontScale = 2f)`. Uma anotação de multi-preview também pode anotar outra, o que permite compor conjuntos ("tela completa" = dispositivos + claro/escuro).

Cada `@Preview` parte dos valores padrão. `@LocalePreview` não herda a fonte de `@FontScalePreview`, nem o contrário.

**Follow-ups prováveis:**
- *Para que servem `name` e `group`?* → `name` identifica a variação no painel; `group` permite filtrar. `FontScalePreview` não define `name`, então as três variações ficam difíceis de distinguir.
- *Dá para herdar e alterar um parâmetro?* → não. Anotação não tem herança: declara-se outra.

**O que diferencia uma resposta staff:** saber que "soma, não produto" é uma decisão favorável: o custo cresce de forma linear, e as poucas combinações perigosas ficam explícitas no código, com nome.

🛠️ Exemplo: `Greeting` em [`GreetingComponent.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/multipreview/presentation/component/GreetingComponent.kt) (Home → Previews → Multi-preview → Greeting). As variações aparecem no Studio, não na galeria.

---

### 3. [Sênior] Quando criar uma anotação própria e quando usar os modelos prontos do Compose?

**Resposta curta:** comece pelos prontos: `@PreviewLightDark`, `@PreviewFontScale`, `@PreviewScreenSizes` e `@PreviewDynamicColors`, do pacote `androidx.compose.ui.tooling.preview`. Crie a sua quando ela expressar uma regra do **seu** produto: idiomas suportados, aparelhos mais usados, marcas.

**Explicação aprofundada:** comparação com as anotações deste projeto:

| Eixo | Anotação do projeto | Modelo pronto (Compose 1.13) | Observação |
|---|---|---|---|
| Fonte | `FontScalePreview`: 0,85, 1 e 3 | `PreviewFontScale`: 7 valores, de 85% a 200% | desde o Android 14 o sistema vai até 200%; `3f` está fora dessa faixa |
| Tamanho | `DevicePreview`: Pixel 2, Pixel C, Pixel Tablet | `PreviewScreenSizes`: telefone, telefone deitado, dobrável aberto, tablet nas duas orientações, desktop | a do projeto não cobre dobrável nem paisagem no telefone |
| Tema | `UiModePreview`: 10 variações | `PreviewLightDark`: 2 | a do projeto mistura tema, densidade e fonte (pergunta 4) |
| Idioma | `LocalePreview`: pt, es, ko, ar | não há | bom motivo para anotação própria |
| Orientação | `DeviceOrientationPreview` e `MultiDeviceOrientationPreviews` | parte de `PreviewScreenSizes` | duas quase iguais; mudam o tamanho e o `showSystemUi` |

`fontScale = 3f` ainda serve como teste de estresse, mas precisa dizer isso no nome. Se ficar como caso comum, o time gasta energia corrigindo algo que o usuário não alcança pela configuração do Android recente, e deixa de ver o caso real de 200%.

**Follow-ups prováveis:**
- *Um dispositivo pelo nome ou por `spec:`?* → `spec:width=…,height=…,dpi=…` descreve a condição que interessa (a largura). `Devices.PIXEL_2` descreve um aparelho; quem lê precisa saber o tamanho dele.
- *Por que as versões prontas usam `@Target` e `@Retention(BINARY)`?* → `@Target` limita o uso a funções e a outras anotações. `BINARY` mantém a anotação no bytecode, onde as ferramentas a procuram. As do projeto não declaram nenhum dos dois; no Kotlin a retenção padrão é `RUNTIME`, então funcionam, mas podem ser aplicadas por engano a uma classe.

**O que diferencia uma resposta staff:** tratar a lista de anotações como API interna: poucas, com dono, nomeadas pela pergunta que respondem e publicadas num módulo do design system, para que "tela pronta" signifique a mesma coisa em todos os times.

🛠️ Exemplo: [`FontScalePreview.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/core/ui/preview/FontScalePreview.kt) e [`DevicePreview.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/core/ui/preview/DevicePreview.kt), usadas em Home → Previews → Multi-preview.

---

### 4. [Staff] Como você escolhe a matriz de previews sem explodir a quantidade?

**Resposta curta:** cada variação precisa responder a uma pergunta que outra não responde. Varie **um eixo por anotação**, escolha extremos em vez de todos os valores e associe o conjunto ao tipo de componente. O custo é tempo de renderização, atenção de quem revisa e, com screenshot, imagens para aprovar.

**Explicação aprofundada:** `UiModePreview` é um bom caso do que evitar. O nome promete claro/escuro, mas são 10 variações:

- 8 delas são 4 densidades × 2 temas, todas com a mesma tela de 360×640 dp. Como o Compose mede em dp, o layout tende a ser igual nas quatro densidades. A densidade só ensina algo quando há bitmap por densidade, desenho em pixels ou arredondamento de linhas finas.
- As outras 2 mudam tamanho, densidade **e** fonte (1,2) junto com o tema. Se quebrar, não dá para saber qual eixo causou.
- Essas duas têm o mesmo nome, "High Density / Large Font", uma escura e outra clara.

`InputTextOnlyNumbersPreview` aplica essa anotação, mais `MultiDeviceOrientationPreviews` e um `@Preview` simples: 13 imagens de um único campo de texto. Ninguém olha 13 imagens a cada mudança.

Uma matriz por tipo de componente, na linha da regra anotada em `GreetingComponent.kt`:

| Tipo | Eixos |
|---|---|
| Componente pequeno do design system | claro/escuro, fonte 200%, estados (habilitado, erro, carregando) |
| Componente com texto | o acima + idioma longo + árabe (direita para esquerda) |
| Tela completa | tamanhos de janela, claro/escuro, estados da tela |
| Componente com imagem ou `Canvas` | densidade e direção do layout |

Um segundo cuidado: variar a configuração sem variar o **dado que depende dela**. `ResponsiveAppPreview` usa `@DevicePreview`, mas passa sempre `WindowWidthSizeClass.Expanded`. No Pixel 2 aparece o layout de tablet espremido num telefone, algo que o app não faria.

**Follow-ups prováveis:**
- *Como convencer o time a cortar previews?* → perguntando, para cada variação, que defeito ela já pegou ou pegaria. Sem resposta, sai.
- *E os cruzamentos perigosos?* → escolha a dedo: idioma longo + fonte 200% + telefone estreito encontra mais corte de texto do que várias densidades.

**O que diferencia uma resposta staff:** tratar a matriz como orçamento. Medir o tempo da tarefa de screenshot no CI e quantas imagens mudam por PR, e definir um limite antes que a aprovação de imagem vire clique automático.

🛠️ Exemplo: [`UiModePreview.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/core/ui/preview/UiModePreview.kt), [`MultiplesDensitiesPreviews.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/core/ui/preview/MultiplesDensitiesPreviews.kt) e `ResponsiveAppPreview` em [`ResponsiveNavigationDrawer.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/navigationdrawer/presentation/component/ResponsiveNavigationDrawer.kt) (Home → Components → Navigation drawer → Responsive App).

---

### 5. [Sênior] `Greeting` usa `@LocalePreview` com português, espanhol, coreano e árabe. Isso testa a tradução?

**Resposta curta:** hoje, não. O projeto só tem `res/values/strings.xml`, sem `values-es`, `values-ko` ou `values-ar`, e o texto exibido é `app_name`, um nome próprio. As quatro variações mostram a mesma palavra. O que ainda muda é a **direção**: em árabe, o layout passa a ser da direita para a esquerda.

**Explicação aprofundada:** `locale` altera a configuração com que os recursos são resolvidos. Sem recurso para o idioma, o Android usa o padrão (`values/`), sem erro. O preview parece verde e não verifica nada. Para o exemplo ensinar o que promete:

1. usar uma frase traduzível, com variável e plural, em vez de `app_name`;
2. criar as pastas de idioma, ou assumir que o objetivo é só a direção e nomear a variação "RTL";
3. usar `start`/`end` em vez de `left`/`right`, e `Icons.AutoMirrored` nas setas, para o espelhamento fazer diferença.

Há ainda um cuidado com `systemBarsPadding()` do exemplo: sem barras de sistema na configuração do preview, esse espaço pode ser zero, então o preview não serve para validar tela de borda a borda.

**Follow-ups prováveis:**
- *Como achar texto cortado sem ter as traduções?* → pseudolocalização: `en-XA` alonga e acentua os textos, `ar-XB` inverte a direção. No Android, é preciso ligar `isPseudoLocalesEnabled` no build type; confira se o preview da sua versão do Studio mostra esses recursos.
- *O teste de screenshot espelha para árabe?* → depende da versão. As notas do `0.0.1-alpha18` dizem que o renderizador passou a ler `android:supportsRtl` do manifesto; este projeto usa `alpha16`. Compare a imagem antes de confiar.

**O que diferencia uma resposta staff:** desconfiar de previews idênticos. Uma variação que nunca muda dá falsa cobertura; a regra útil é "idioma só entra na matriz com texto traduzido", com o lint `MissingTranslation` cobrando o resto.

🛠️ Exemplo: `Greeting` em [`GreetingComponent.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/multipreview/presentation/component/GreetingComponent.kt) e [`LocalePreview.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/core/ui/preview/LocalePreview.kt) (Home → Previews → Multi-preview → Greeting).

---

### 6. [Sênior] Por que um preview com `UI_MODE_NIGHT_YES` pode mentir sobre o tema escuro?

**Resposta curta:** porque `uiMode` muda a configuração, e o tema escolhe as cores a partir dela, mas **alguém precisa pintar o fundo**. `MaterialTheme` só fornece cores; quem pinta e define a cor do conteúdo é `Surface` ou `Scaffold`. Sem eles, o preview mostra conteúdo do tema escuro sobre um fundo que não é o do app.

**Explicação aprofundada:** o repositório tem a prova. A imagem de referência [`PhoneScreenDarkModePreview_4d30ee2f_0.png`](../../app/src/screenshotTestDebug/reference/com/br/showcasejetpackcompose/feature/outputtransformation/presentation/component/PhoneScreenScreenshotTest/PhoneScreenDarkModePreview_4d30ee2f_0.png) mostra texto quase branco sobre fundo quase branco, praticamente ilegível. O tema escuro foi aplicado ao campo, mas o fundo veio de `showBackground = true`. E essa imagem foi **aprovada** como correta.

`BoxPreview` tem a mesma lacuna, com outro efeito: `Text` sem `Surface` usa `LocalContentColor`, cujo padrão é preto, não `onSurface`. A correção vale para os dois:

```kotlin
@PreviewLightDark
@Composable
private fun BoxExamplePreview() {
    ShowcaseJetpackComposeTheme(dynamicColor = false) {
        Surface { BoxExample() }
    }
}
```

`dynamicColor = false` importa porque o tema do projeto usa cor dinâmica por padrão a partir do Android 12: sem isso, o preview mostra as cores do papel de parede simulado, e não a paleta da marca.

**Follow-ups prováveis:**
- *Passar `darkTheme = true` ao tema equivale a usar `uiMode`?* → não. O parâmetro troca só as cores do tema. `uiMode` também afeta recursos `-night` e todo código que chama `isSystemInDarkTheme()` diretamente.
- *Então `showBackground` é inútil?* → serve para componentes isolados. Para avaliar contraste, o fundo tem de ser o do tema.

**O que diferencia uma resposta staff:** eliminar a classe do problema: um único invólucro de preview do design system (tema + `Surface` + cor fixa), com regra de lint ou Konsist que exija seu uso, em vez de corrigir preview por preview.

🛠️ Exemplo: `BoxPreview` em [`BoxComponent.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/multipreview/presentation/component/BoxComponent.kt) (Home → Previews → Multi-preview → Box). A anotação `DarkNode`, nesse arquivo, provavelmente queria ser `DarkMode`.

---

### 7. [Sênior] Para que serve `PreviewParameterProvider` e como ele se combina com multi-preview?

**Resposta curta:** multi-preview varia a **configuração** (tela, tema, idioma). `PreviewParameterProvider` varia os **dados**: a função recebe um parâmetro com `@PreviewParameter` e é desenhada uma vez para cada valor da sequência. Aqui os dois se multiplicam: cada variação de configuração é desenhada para cada valor.

**Explicação aprofundada:** `PhonePreviewParameterProvider` entrega dois casos, máscara dos EUA e do Brasil. É um bom uso, mas só com o caminho feliz: os dois números estão completos. Os casos que quebram a tela faltam: vazio, número parcial, número maior que a máscara.

```kotlin
class PhonePreviewParameterProvider : PreviewParameterProvider<PhonePreviewParams> {
    private val cases = listOf(
        "BR completo" to PhonePreviewParams(mask = "(##) #####-####", initialValue = "11987654321"),
        "BR parcial" to PhonePreviewParams(mask = "(##) #####-####", initialValue = "119"),
        "BR vazio" to PhonePreviewParams(mask = "(##) #####-####", initialValue = ""),
        "US completo" to PhonePreviewParams(mask = "(###) ###-####", initialValue = "1234567890"),
    )
    override val values = cases.asSequence().map { it.second }
    override fun getDisplayName(index: Int): String? = cases.getOrNull(index)?.first
}
```

`getDisplayName` troca "params 0" por um nome legível. O projeto já faz isso em `ProviderVerticalArrangement`. Cuidados: `@PreviewParameter` aceita um parâmetro por função, então agrupe os dados numa classe; use valores fixos, nunca `Random` ou `now()`; e, se a sequência for grande, use `limit`.

**Follow-ups prováveis:**
- *O provider deve ficar no `main`?* → funciona, mas é dado de exemplo em código de produção. Se só o teste de screenshot usa, vai para `screenshotTest`. Se vários módulos usam, um módulo de fixtures.
- *O nome afeta o screenshot?* → a partir do `0.0.1-alpha17`, `getDisplayName` entra no nome do arquivo de referência. Renomear um caso, então, pede regenerar ou renomear a imagem.

**O que diferencia uma resposta staff:** usar os mesmos casos em preview, screenshot e teste de comportamento. A lista de estados vira especificação da tela, revisada com design, e um defeito de produção vira um item novo na lista.

🛠️ Exemplo: `PhoneScreenPreview` em [`PhoneScreen.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/outputtransformation/presentation/component/PhoneScreen.kt) (Home → Text input → OutputTransformation) e `ProviderVerticalArrangement` em [`FlowRowVerticalArrangement.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/flowlayout/presentation/component/FlowRowVerticalArrangement.kt).

---

### 8. [Sênior] Como tornar visível em preview uma tela que depende de `ViewModel`?

**Resposta curta:** separando em duas funções. A de fora obtém o `ViewModel` e coleta o estado. A de dentro recebe **estado pronto e callbacks** e não sabe de onde vieram. O preview, e o teste, usam a de dentro.

**Explicação aprofundada:** o projeto tem os dois lados.

- `ProfileScreen` faz a separação: uma sobrecarga recebe o `ViewModel`, a outra recebe `ProfileTextFieldState` e `ProfileUiState`. O preview "Stateless" monta "John Doe, 25" direto.
- `FormScreen` não faz: `@Preview` está na própria função que tem `viewModel: FormViewModel = viewModel()`. O `FormViewModel` tem construtor vazio, o que esconde o problema; no dia em que receber um repositório, o preview não terá como construí-lo.

O custo aparece antes disso. Só é possível ver **um** estado do formulário, o inicial. Por isso passou despercebido um defeito real, já corrigido: `isError = viewModel.isValidName`, invertido. O campo ficava vermelho quando o nome era **válido**, enquanto o texto "Nome inválido" seguia a condição correta. Com a tela sem `ViewModel`, dois previews lado a lado teriam mostrado isso:

```kotlin
@Composable
fun FormContent(
    nameState: TextFieldState,
    isNameValid: Boolean,
    onClear: () -> Unit,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier,
) { /* isError = !isNameValid */ }
```

**Follow-ups prováveis:**
- *E se eu passar um `ViewModel` falso ao preview?* → funciona, mas exige interface ou classe aberta e mantém o composable preso ao tipo. Passar o estado é mais simples.
- *`TextFieldState` como parâmetro não quebra o hoisting?* → não: é um objeto de estado do Compose, sem dependência do `ViewModel`, e pode ser criado no preview com `TextFieldState("John")`.
- *Muitos callbacks?* → agrupe numa interface de ações ou num `onAction(Action)`; não volte a passar o `ViewModel`.

**O que diferencia uma resposta staff:** usar "dá para fazer preview?" como teste de arquitetura. Se a tela não abre em preview, ela depende de algo que não deveria. Essa regra pode ser automatizada com Konsist, que o projeto já usa.

🛠️ Exemplo: [`ProfileScreen.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/rememberserializable/presentation/screen/ProfileScreen.kt) (Home → State → rememberSerializable → Profile) e [`FormScreen.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/textfieldstate/presentation/screen/FormScreen.kt) (Home → Text input → TextFieldState → Form).

---

### 9. [Staff] Quando `LocalInspectionMode` é aceitável em código de produção?

**Resposta curta:** só na **borda** com algo que não existe no preview: mapa, câmera, player, janela da `Activity`. Nunca para trocar a lógica ou o layout da tela. Cada `if (LocalInspectionMode.current)` cria um caminho que o usuário não vê e deixa sem verificação o caminho que ele vê.

**Explicação aprofundada:** o tema do projeto tem um caso legítimo, com a API equivalente das Views:

```kotlin
val view = LocalView.current
if (!view.isInEditMode) {
    SideEffect {
        val window = (view.context as Activity).window
        // ajusta a barra de status
    }
}
```

No preview não há garantia de que o contexto seja uma `Activity`, e o cast falharia. A verificação protege um efeito de plataforma e não muda o que o componente desenha. Ordem de preferência:

1. **Receber de fora.** O mapa vira um slot `map: @Composable () -> Unit`; o preview passa uma caixa cinza.
2. **`CompositionLocal` do próprio design system**, por exemplo para o carregador de imagens, com um substituto no invólucro de preview.
3. **`LocalInspectionMode`**, dentro do componente de borda, uma única vez.

O mesmo tema mostra um limite da proteção: ela cobre só o preview. O cast direto para `Activity` também pode falhar num contexto embrulhado. Percorrer os `ContextWrapper` até achar a `Activity`, com retorno nulo, é mais seguro.

**Follow-ups prováveis:**
- *O screenshot testa o caminho do preview ou o de produção?* → trate-o como preview: se há desvio por `LocalInspectionMode`, a imagem prova o substituto. Confirme com um caso simples na sua ferramenta.
- *Posso usar para dados falsos?* → a documentação mostra essa possibilidade. Em base grande, prefiro dados pelo parâmetro: não deixam dado de exemplo dentro do app.

**O que diferencia uma resposta staff:** definir a regra ("somente nos componentes de borda listados") e fazê-la valer com verificação automática, porque o segundo uso é sempre mais fácil de justificar que o primeiro.

🛠️ Exemplo: `ShowcaseJetpackComposeTheme` em [`Theme.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/core/designsystem/Theme.kt), aplicado em Home → Previews → Multi-preview.

---

### 10. [Sênior] Como funciona o Compose Preview Screenshot Testing?

**Resposta curta:** você anota um preview com `@PreviewTest` no source set `screenshotTest`. Uma tarefa gera as **imagens de referência**, que vão para o repositório. Outra desenha de novo e compara. Se a diferença passa do limite, o teste falha e gera um relatório HTML. Tudo roda na máquina, com Layoutlib, sem emulador.

**Explicação aprofundada:** o arranjo deste projeto, com o plugin separado:

| Peça | Onde está |
|---|---|
| Ativação | `android.experimental.enableScreenshotTest=true` em [`gradle.properties`](../../gradle.properties) e `experimentalProperties` em [`app/build.gradle.kts`](../../app/build.gradle.kts) |
| Plugin | `com.android.compose.screenshot`, versão `0.0.1-alpha16` |
| Dependências | `screenshotTestImplementation` de `screenshot-validation-api` e `ui-tooling` |
| Testes | `app/src/screenshotTest/kotlin/…` |
| Referências | `app/src/screenshotTestDebug/reference/…` |
| Gravar | `./gradlew updateDebugScreenshotTest` |
| Comparar | `./gradlew validateDebugScreenshotTest` |

O nome do arquivo junta a função e um hash dos parâmetros do `@Preview`; quando há `@PreviewParameter`, entram mais um hash e o índice. Por isso, renomear a função ou mudar a anotação desliga a imagem antiga, que fica **órfã**. Há uma aqui: `PhoneScreenDefaultPreview_748aa731_0.png` não tem a parte do parâmetro e é byte a byte igual à `PhoneScreenDefaultPreview_748aa731_75e7ae8b_0.png`. Tudo indica que sobrou de quando a função não recebia parâmetro.

O limite de diferença é ajustável em `testOptions { screenshotTests { imageDifferenceThreshold = 0.0001f } }` e vale para o módulo todo.

**Follow-ups prováveis:**
- *Os previews do `main` são testados?* → não por esse fluxo. É preciso uma função com `@PreviewTest` em `screenshotTest`, que pode chamar o composable do `main`.
- *Que tipo de defeito ele pega que o teste de comportamento não pega?* → cor, espaçamento, corte, sobreposição. E não pega clique, foco, semântica ou navegação.

**O que diferencia uma resposta staff:** explicar o que a ferramenta garante: "não mudou desde a última aprovação". Isso é diferente de "está certo". A imagem escura da pergunta 6 passaria em todas as comparações.

🛠️ Exemplo: [`ButtonsExampleTest.kt`](../../app/src/screenshotTest/kotlin/com/br/showcasejetpackcompose/feature/button/presentation/component/ButtonsExampleTest.kt), que testa `ButtonsExample` (Home → Components → Button → Buttons).

---

### 11. [Staff] O teste de screenshot deste projeto ficou sem compilar. O que isso ensina e o que você faria?

**Resposta curta:** ensina que **teste que ninguém roda no CI apodrece**. `compileDebugScreenshotTestKotlin` falhava porque `PhoneScreenScreenshotTest.kt` chamava `PhoneScreen()` sem `initialValue` e `mask`, que tinham virado obrigatórios. A compilação já foi corrigida; o CI ainda não existe. O caminho completo: eu corrigiria a compilação, revisaria as imagens com olhos humanos e, no mesmo PR, colocaria a tarefa no CI. Sem o terceiro passo, o problema volta.

**Explicação aprofundada:** a falha já existia antes da reorganização do projeto. O mecanismo é comum: `screenshotTest` é um source set separado. Compilar o app ou rodar os testes unitários não o compila. Quem mudou a assinatura de `PhoneScreen` viu tudo verde. O repositório não tem workflow de CI versionado que rode essa tarefa.

As imagens contam o resto da história. As três referências dos testes quebrados (fonte grande, escuro, expandido) mostram `(555) 999-3333`, um valor que tinha sumido do código; foram geradas com uma versão anterior da tela, e a correção devolveu esse valor aos testes. E como havia **um** arquivo quebrado, `ButtonsExampleTest` também não rodava: a compilação é do conjunto inteiro.

Mais uma armadilha: o nome da imagem de um preview com `@PreviewParameter` inclui um hash do nome completo do provider. Mover a classe de pacote faz a validação falhar com "Reference image file does not exist", mesmo sem mudar um pixel; o certo é renomear a referência, não regravá-la.

Plano, em ordem:

1. **Compilar:** passar os parâmetros nas três chamadas. Não devolver valores padrão a `PhoneScreen` só para agradar o teste.
2. **Revisar antes de regenerar.** Rodar a atualização às cegas aprovaria de novo o tema escuro ilegível.
3. **Limpar** referências órfãs.
4. **Barreira barata em todo PR:** a compilação do source set. Ela sozinha teria impedido este caso.
5. **Barreira completa:** a validação das imagens, com o relatório HTML publicado como artefato.

**Follow-ups prováveis:**
- *Se estiver quebrado há meses, vale consertar ou apagar?* → pergunte que risco ele cobre. Teste desligado que parece ligado é pior que nenhum, porque alguém conta com ele. Conserte com CI ou apague com registro.
- *Como descobrir outros casos?* → liste os source sets e as tarefas de verificação de cada módulo e compare com o que o CI executa de fato.

**O que diferencia uma resposta staff:** tratar como falha de sistema, não da pessoa que mudou a assinatura. A regra a propor: nenhum tipo novo de teste entra no repositório sem a tarefa correspondente no CI e um dono.

🛠️ Exemplo: [`PhoneScreenScreenshotTest.kt`](../../app/src/screenshotTest/kotlin/com/br/showcasejetpackcompose/feature/outputtransformation/presentation/component/PhoneScreenScreenshotTest.kt), que testa `PhoneScreen` (Home → Text input → OutputTransformation → Phone mask (BR)).

---

### 12. [Staff] Como manter as imagens de referência confiáveis e determinísticas?

**Resposta curta:** fixando tudo o que influencia o desenho (dados, tempo, cores, fonte, dispositivo, versões e máquina que gera) e tratando a atualização de imagem como **mudança de código**, com revisão. Aumentar o limite de tolerância é o último recurso.

**Explicação aprofundada:** fontes comuns de instabilidade:

| Fonte | Controle |
|---|---|
| Cor dinâmica | `dynamicColor = false` no invólucro de teste |
| Data, UUID, aleatório | valores fixos passados por parâmetro |
| Animação, `LaunchedEffect` | receber o estado final por parâmetro |
| Imagem da rede | desenho local ou carregador falso |
| Dispositivo padrão | declarar `device` ou `widthDp`/`heightDp` |
| Versão da ferramenta | atualizar num PR só para isso, com as imagens novas |
| Sistema operacional | gerar e validar no mesmo ambiente, de preferência o do CI |

Os testes do projeto caem no primeiro item: `ButtonsExampleTest` usa `ShowcaseJetpackComposeTheme { … }`, com cor dinâmica ligada. A imagem de referência mostra botões azuis, enquanto a cor primária do tema claro é `0xFF6750A4`, um roxo. O teste vigia a paleta simulada do renderizador, não a da marca: alguém pode mudar `PrimaryLight` e ele continua verde.

A versão da ferramenta não é detalhe. As notas do `0.0.1-alpha17` dizem que efeitos como `LaunchedEffect` passam a rodar **antes** da captura; as do `alpha18` trocam o dispositivo padrão dos previews sem `device`. As duas avisam que referências podem mudar.

Sobre tolerância: o limite é uma proporção global do módulo. Numa imagem grande e quase vazia, como a de `PhoneScreen` com `fillMaxSize()`, uma mudança visível num campo pequeno representa uma fração mínima da área. Teste o componente do tamanho dele, em vez de afrouxar ou apertar o limite.

**Follow-ups prováveis:**
- *Quem atualiza a referência?* → quem mudou a UI, no mesmo PR, de propósito. Um robô que regrava sozinho quando falha elimina o teste.
- *Imagens incham o repositório?* → podem. Meça o crescimento; Git LFS é a opção usual, e o CI precisa baixar os arquivos reais, não só os ponteiros.

**O que diferencia uma resposta staff:** acompanhar a saúde do conjunto: taxa de falha sem mudança de UI, tempo da tarefa e imagens alteradas por PR. Quando a taxa de alarme falso sobe, o time aprende a aprovar sem olhar, e o investimento se perde.

🛠️ Exemplo: `ButtonsExampleTest` e [`ButtonExamplePreview_748aa731_0.png`](../../app/src/screenshotTestDebug/reference/com/br/showcasejetpackcompose/feature/button/presentation/component/ButtonsExampleTest/ButtonExamplePreview_748aa731_0.png); a paleta está em [`Color.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/core/designsystem/Color.kt).

---

### 13. [Staff] Compose Preview Screenshot Testing, Paparazzi, Roborazzi ou teste instrumentado? E o que fazer com o plugin atual?

**Resposta curta:** para componentes que já têm preview, a ferramenta oficial tem o menor custo de escrita, mas é experimental. Paparazzi e Roborazzi rodam na JVM e são alternativas estabelecidas; Roborazzi se apoia no Robolectric e combina melhor com interação. Teste instrumentado fica para o que depende do aparelho real. Neste projeto, o plugin separado foi descontinuado, então o caminho é migrar para as **test suites** do AGP.

**Explicação aprofundada:**

| Opção | Onde roda | Bom para | Custo |
|---|---|---|---|
| Compose Preview Screenshot Testing | JVM, Layoutlib | reaproveitar previews e multi-previews | experimental; DSL e imagens podem mudar |
| Paparazzi | JVM, Layoutlib | componentes e telas sem interação | teste próprio; depende da compatibilidade com cada SDK |
| Roborazzi | JVM, Robolectric | capturar depois de clicar, digitar, navegar | configuração do Robolectric |
| Instrumentado | emulador ou aparelho | mapa, câmera, efeitos de GPU, integração | mais lento e mais instável |

Situação do plugin em dezembro de 2026, segundo a documentação oficial: `com.android.compose.screenshot` deixou de ser publicado a partir do `0.0.1-alpha17`. A `alpha16`, usada aqui, é a última. A substituição é o suporte nativo do AGP, a partir do 9.5.0-alpha03; o projeto está no 9.5.3. A mudança envolve:

- trocar o plugin e o `screenshotTestImplementation` por `testOptions { screenshotTests.create("screenshotTest") { … } }`, com `engineVersion` e `targetVariants`;
- ligar `android.experimental.testSuiteSupport=true`;
- mudar os nomes das tarefas (`update…TestSuite` e `test…TestSuite`) e a pasta das referências.

Os testes em si continuam com `@PreviewTest`. Eu faria em dois PRs: primeiro a migração com o motor na **mesma** versão, para a comparação de imagens provar que nada mudou; depois a atualização do motor, com as imagens novas revisadas. Antes disso, a suíte precisa compilar (pergunta 11).

**Follow-ups prováveis:**
- *Adotar ferramenta experimental é irresponsável?* → não, se a saída for barata. Testes que são só previews podem ser levados para outra ferramenta; o que se perde são as imagens, que se regeneram.
- *Usar duas ferramentas?* → só com fronteira escrita: por exemplo, previews para o design system e Roborazzi para fluxos com interação.

**O que diferencia uma resposta staff:** decidir por custo de saída e por dono, e não por popularidade; e validar com um teste piloto no CI real antes de recomendar a todos os times.

🛠️ Exemplo: a configuração atual está em [`app/build.gradle.kts`](../../app/build.gradle.kts) e [`libs.versions.toml`](../../gradle/libs.versions.toml). Paparazzi, Roborazzi e test suites: sem exemplo no app ainda.

---

### 14. [Staff] Como usar preview como contrato de design system?

**Resposta curta:** cada componente publica, junto do código, a lista de estados que promete suportar, em previews padronizados. Esses mesmos previews viram documentação, revisão com design e teste de screenshot. O contrato só existe quando quebrá-lo **impede o merge**; sem isso é catálogo.

**Explicação aprofundada:** quatro partes:

1. **Estados obrigatórios.** Para um botão: habilitado, desabilitado, carregando, texto longo. `ButtonsExample` mostra cinco variantes de botão, todas habilitadas e com texto curto; é uma amostra, não um contrato.
2. **Anotação padrão.** Um `@ComponentPreviews` único, para que todos os componentes sejam vistos nas mesmas condições:

```kotlin
@Target(AnnotationTarget.FUNCTION, AnnotationTarget.ANNOTATION_CLASS)
@Retention(AnnotationRetention.BINARY)
@Preview(name = "Claro")
@Preview(name = "Escuro", uiMode = UI_MODE_NIGHT_YES)
@Preview(name = "Fonte 200%", fontScale = 2f)
@Preview(name = "Árabe", locale = "ar")
annotation class ComponentPreviews
```

3. **Invólucro padrão.** Tema da marca, `Surface` e cor dinâmica desligada (pergunta 6).
4. **Verificação.** Screenshot no CI para os componentes públicos, e uma regra de arquitetura que falhe se um componente público não tiver preview.

O que esse contrato **não** cobre: semântica, tamanho da área de toque, ordem de foco e comportamento. Isso pede teste de UI separado. Também não cobre as telas dos consumidores: a mudança pode estar certa no componente e quebrar uma tela com espaço apertado.

**Follow-ups prováveis:**
- *Como lançar uma mudança visual em todos os botões?* → as imagens alteradas no PR do design system mostram o alcance no componente. Para as telas, versão prévia da biblioteca nos apps consumidores, com os screenshots deles, e adoção gradual se a mudança for grande.
- *Design aprova imagem no PR?* → sim para componente novo ou mudança intencional. O relatório HTML precisa estar acessível sem abrir o Studio.
- *E um catálogo dentro do app, como o deste projeto?* → complementa: mostra toque, animação e aparelho real, que a imagem não mostra.

**O que diferencia uma resposta staff:** começar pequeno, com os componentes mais usados, e medir se o contrato reduz regressões visuais e idas e vindas com design. Exigir cobertura total no primeiro dia produz previews vazios só para passar na regra.

🛠️ Exemplo: `ButtonsExample`, com previews claro e escuro, em [`ButtonsExample.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/button/presentation/component/ButtonsExample.kt) (Home → Components → Button → Buttons). `@ComponentPreviews` e a regra automática: sem exemplo no app ainda.

---

### 15. [Staff] Code review: o que está errado neste teste de screenshot?

Trecho reduzido da versão anterior de [`PhoneScreenScreenshotTest.kt`](../../app/src/screenshotTest/kotlin/com/br/showcasejetpackcompose/feature/outputtransformation/presentation/component/PhoneScreenScreenshotTest.kt), com a tela testada, de [`PhoneScreen.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/outputtransformation/presentation/component/PhoneScreen.kt):

```kotlin
@Composable
fun PhoneScreen(initialValue: String, mask: String) {
    val state = rememberTextFieldState(initialText = initialValue)
    Column(modifier = Modifier.fillMaxSize()) {
        OutlinedTextField(
            state = state,
            label = { Text("Phone") },
            outputTransformation = PhoneOutputTransformation(mask = mask),
        )
    }
}

class PhoneScreenScreenshotTest {

    @PreviewTest
    @Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
    @Composable
    fun PhoneScreenDarkModePreview() {
        ShowcaseJetpackComposeTheme {
            PhoneScreen()
        }
    }

    @PreviewTest
    @Preview(showBackground = true, widthDp = 900, heightDp = 1000)
    @Composable
    fun PhoneScreenExpandedPreview() {
        ShowcaseJetpackComposeTheme {
            PhoneScreen()
        }
    }
}
```

**Problemas:**

1. **Não compila.** `PhoneScreen()` não passa `initialValue` nem `mask`. O erro ficou porque nenhuma etapa obrigatória compila esse source set (pergunta 11).
2. **Tema escuro sem fundo escuro.** Falta `Surface`. A referência gravada tem texto claro sobre fundo claro e foi aceita como correta (pergunta 6).
3. **Cor dinâmica ligada.** O tema padrão usa a paleta do papel de parede simulado; mudar a cor da marca não faz o teste falhar (pergunta 12).
4. **Imagem quase vazia.** `fillMaxSize()` faz um campo pequeno ocupar uma imagem de tela inteira. A mudança que importa se dilui no limite proporcional. O caso "Expanded", de 900×1000 dp, não testa adaptação: a tela não tem layout diferente para larguras maiores.
5. **Só o caminho feliz.** O único teste com dados variados usa dois números completos. Vazio e parcial, em que a máscara mostra `_`, não são cobertos.

**Versão corrigida:**

```kotlin
// main: o campo ganha vida própria e aceita Modifier; a tela só o posiciona
@Composable
fun PhoneField(initialValue: String, mask: String, modifier: Modifier = Modifier) {
    val state = rememberTextFieldState(initialText = initialValue)
    OutlinedTextField(
        state = state,
        label = { Text("Phone") },
        outputTransformation = remember(mask) { PhoneOutputTransformation(mask) },
        modifier = modifier,
    )
}

@Composable
fun PhoneScreen(initialValue: String, mask: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxSize()) {
        PhoneField(initialValue = initialValue, mask = mask)
    }
}

// screenshotTest
private const val BR_MASK = "(##) #####-####"

class PhoneCases : PreviewParameterProvider<PhonePreviewParams> {
    private val cases = listOf(
        "completo" to PhonePreviewParams(mask = BR_MASK, initialValue = "11987654321"),
        "parcial" to PhonePreviewParams(mask = BR_MASK, initialValue = "119"),
        "vazio" to PhonePreviewParams(mask = BR_MASK, initialValue = ""),
    )
    override val values = cases.asSequence().map { it.second }
    override fun getDisplayName(index: Int): String? = cases.getOrNull(index)?.first
}

@Composable
private fun ScreenshotFrame(content: @Composable () -> Unit) {
    ShowcaseJetpackComposeTheme(dynamicColor = false) {
        Surface { Box(Modifier.padding(16.dp)) { content() } }
    }
}

class PhoneFieldScreenshotTest {

    @PreviewTest
    @PreviewLightDark
    @Composable
    fun PhoneFieldStates(@PreviewParameter(PhoneCases::class) params: PhonePreviewParams) {
        ScreenshotFrame { PhoneField(params.initialValue, params.mask) }
    }

    @PreviewTest
    @Preview(name = "Fonte 200%", fontScale = 2f, widthDp = 320)
    @Composable
    fun PhoneFieldLargeFont() {
        ScreenshotFrame { PhoneField(initialValue = "11987654321", mask = BR_MASK) }
    }
}
```

O que mudou: os parâmetros são explícitos; o fundo vem do tema; a paleta é a da marca; a imagem tem o tamanho do campo; os três estados aparecem em claro e escuro (3 × 2 = 6 imagens) e a fonte grande é testada numa largura estreita, onde o corte de texto é mais provável. O caso "Expanded" saiu; volta quando houver layout para telas largas. A versão corrigida é uma proposta e ainda não foi compilada no projeto. As referências precisam ser geradas de novo **e olhadas**, e as antigas apagadas. O PR só está completo com a tarefa no CI.

🛠️ Exemplo: `PhoneScreen` em [`PhoneScreen.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/outputtransformation/presentation/component/PhoneScreen.kt) (Home → Text input → OutputTransformation → Phone mask (BR)).

---

**Pergunta-síntese para treinar em voz alta:** *"Você assume o design system de um app com vários times. Há centenas de previews, cada time com suas próprias anotações, e uma pasta de testes de screenshot que não compila há meses. Na última versão, o tema escuro saiu com texto ilegível e ninguém percebeu, embora existisse uma imagem de referência. Explique por que a imagem não ajudou, que matriz de previews você padronizaria e o que cortaria, como as telas precisam estar estruturadas para caber em preview, o que entra como barreira no CI na primeira semana e no primeiro trimestre, como migra a ferramenta de screenshot descontinuada sem perder a confiança nas imagens e que medidas mostram que o contrato funciona."*
