# Text — Perguntas e respostas (sênior → staff)

> Leia o [`README.md`](README.md) da categoria antes: ele lista cada exemplo e o arquivo. Pratique no app (**Home → Text**): cada pergunta indica o exemplo que a demonstra.
> Etiquetas: **[Sênior]** domínio da API e das armadilhas · **[Staff]** design, escala (milhões de usuários), migração, observabilidade, influência na organização.
> Versões do projeto: Compose BOM 2026.11 (Compose 1.13), Kotlin 2.4. Este documento não traz medições: onde um comportamento depende de aparelho ou de fonte, o texto diz como verificar.

## Índice

| # | Pergunta | Nível | Exemplo |
|---|---|---|---|
| 1 | O que `TextAutoSize.StepBased` faz? | Sênior | `BasicTextAutoSize` |
| 2 | E quando o texto não cabe nem no tamanho mínimo? | Sênior | `BasicTextAutoSize` |
| 3 | `autoSize` × `fontSize` × `maxLines` × `softWrap` | Sênior | `AutoSizingBasicText` |
| 4 | `BasicText` × `Text` do Material: o que muda? | Sênior | `AutoSizingBasicText` |
| 5 | Quanto custa o auto size numa lista? | Staff | `BasicTextAutoSize` |
| 6 | Auto size e tamanho de fonte do sistema (acessibilidade) | Staff | `AutoSizingBasicText` |
| 7 | `LineBreak.Simple` × `Paragraph` × `Heading` | Sênior | `InsertLineBreakText` |
| 8 | Como montar um `LineBreak` sob medida? | Sênior | anotação `TextCustomLineBreak.kt` |
| 9 | Hifenização: como ligar e o que pode dar errado? | Sênior | sem exemplo no app ainda |
| 10 | Onde a quebra de linha deveria ser decidida num app grande? | Staff | `InsertLineBreakText` |
| 11 | `TextStyle(...)` novo × `typography.x.copy(...)` | Sênior | `TextSample` |
| 12 | `MaterialTheme { }` dentro de um componente | Sênior | `TextSample` |
| 13 | `Row` com `weight`: em que ordem os filhos são medidos? | Sênior | `TextSample` |
| 14 | Texto que muda a cada frame sem recompor | Staff | sem exemplo no app ainda |
| 15 | Como testar texto (truncamento, quebra, tamanho)? | Staff | anotação `EmailTextComponent.kt` |
| 16 | Idiomas: texto longo, RTL e CJK | Staff | sem exemplo no app ainda |
| 17 | Code review: título de card com auto size | Staff | `BasicTextAutoSize`, `TextSample` |

---

### 1. [Sênior] O que `TextAutoSize.StepBased` faz e quais são os parâmetros?

**Resposta curta:** é a configuração de tamanho automático do `BasicText` (parâmetro `autoSize`). Ela escolhe o **maior** tamanho de fonte, entre `minFontSize` e `maxFontSize`, em passos de `stepSize`, com que o texto cabe no espaço que o layout deu. Os padrões são 12 sp, 112 sp e 0,25 sp.

**Explicação aprofundada:** o texto precisa de um espaço **limitado** para ter contra o que se ajustar: no exemplo, uma `Box` de 200 × 50 dp. O primeiro exemplo usa `StepBased()` com os padrões e `maxLines = 3`; o segundo fixa `minFontSize = 12.sp`, `maxFontSize = 32.sp`, `stepSize = .25.sp` e `maxLines = 1`. "Caber" significa não estourar a largura nem a altura; com `TextOverflow.Ellipsis`, significa não precisar de reticências (está na documentação do próprio `StepBased`). Os tamanhos candidatos são `minFontSize + n × stepSize`. Se `stepSize` for maior que a diferença entre mínimo e máximo, o mínimo é usado; `minFontSize` maior que `maxFontSize` lança `IllegalArgumentException`.

**Follow-ups prováveis:**
- *O que acontece se o pai não limita a altura (por exemplo, dentro de uma `Column` com scroll)?* → sem limite de altura, só a largura (e `maxLines`) restringe; o texto tende ao maior tamanho que a largura permite. Limite o espaço com `size`, `height` ou `maxLines`.
- *Dá para escrever outra estratégia?* → `TextAutoSize` é uma interface; `StepBased` é a implementação pronta. Uma implementação própria precisa de `equals`/`hashCode` corretos, porque a interface é usada em caminhos sensíveis a desempenho.

**O que diferencia uma resposta staff:** dizer para que o recurso serve (rótulos curtos em espaço fixo: valor de saldo, título de card, botão) e para que não serve (texto corrido, onde a resposta certa é quebrar linha ou rolar).

🛠️ Exemplo: `BasicTextAutoSize` e `AutoSizingBasicText` em [`BasicTextAutoSize.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/autosize/presentation/component/BasicTextAutoSize.kt). No app: Home → Text → Auto size.

---

### 2. [Sênior] E quando o texto não cabe nem no tamanho mínimo?

**Resposta curta:** o texto fica no `minFontSize` e passa a valer a regra de `overflow` (cortar ou reticências). O auto size não garante que o texto cabe: garante só que tentou até o mínimo.

**Explicação aprofundada:** o exemplo `BasicTextAutoSize` mostra como detectar: `onTextLayout` entrega um `TextLayoutResult`, e `didOverflowHeight || didOverflowWidth` diz se sobrou texto. O exemplo só escreve no log (`Log.i`). Em produto, isso vira uma decisão: mostrar reticências (`TextOverflow.Ellipsis`), abrir o texto completo em outro lugar ou aumentar o espaço. O parâmetro `overflow` não é passado no exemplo, então vale o padrão do `BasicText` (corte).

**Follow-ups prováveis:**
- *Posso guardar "truncou" num estado dentro de `onTextLayout`?* → pode, mas `onTextLayout` roda durante o layout; escrever um estado ali provoca nova composição. Guarde só o booleano e compare antes de escrever, para não entrar em laço.
- *`hasVisualOverflow` serve?* → sim, é o atalho de `TextLayoutResult` para "estourou largura ou altura".

**O que diferencia uma resposta staff:** tratar truncamento como dado de produto: registrar (em build de teste ou por amostragem) em quais telas e idiomas o texto trunca, em vez de descobrir por captura de tela de usuário.

🛠️ Exemplo: `BasicTextAutoSize` em [`BasicTextAutoSize.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/autosize/presentation/component/BasicTextAutoSize.kt). No app: Home → Text → Auto size.

---

### 3. [Sênior] Como `autoSize` se combina com `fontSize`, `maxLines` e `softWrap`?

**Resposta curta:** com `autoSize`, o tamanho calculado substitui o `fontSize` do estilo. `maxLines` e `softWrap` continuam valendo e entram na conta de "cabe": com `maxLines = 1`, o texto encolhe até caber numa linha; com `maxLines = 3`, ele pode quebrar em até três linhas antes de encolher.

**Explicação aprofundada:** os dois exemplos mostram os dois casos. `AutoSizingBasicText` (`maxLines = 1`, teto de 32 sp) é o caso típico de título. `BasicTextAutoSize` (`maxLines = 3`, `softWrap = true`, teto padrão de 112 sp) deixa o texto ocupar três linhas na maior fonte possível. Sem `maxLines`, só a altura disponível limita o número de linhas. `lineHeight` em `sp` fixo não acompanha a fonte calculada; se o estilo tiver `lineHeight`, prefira `em` para que a altura da linha acompanhe.

**Follow-ups prováveis:**
- *E `softWrap = false`?* → o texto vira uma linha de largura ilimitada; o auto size encolhe até caber na largura ou chegar ao mínimo.
- *O tamanho calculado anima?* → não; a troca é direta. Se o texto muda com frequência (um contador), o tamanho pode "pular" entre atualizações.

**O que diferencia uma resposta staff:** fixar `maxFontSize` no valor do estilo do design system (o auto size só **reduz**), em vez de deixar o padrão de 112 sp fazer um rótulo crescer além da tipografia do produto.

🛠️ Exemplo: `AutoSizingBasicText` em [`BasicTextAutoSize.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/autosize/presentation/component/BasicTextAutoSize.kt). No app: Home → Text → Auto size.

---

### 4. [Sênior] Os exemplos usam `BasicText`. O que muda em relação ao `Text` do Material?

**Resposta curta:** `BasicText` (pacote `foundation`) não conhece o tema: sem `style` nem `color`, usa `TextStyle.Default`, e a cor padrão é preta. O `Text` do Material lê `LocalTextStyle` e `LocalContentColor`, então acompanha tipografia e tema claro/escuro.

**Explicação aprofundada:** nos dois exemplos de auto size, o `BasicText` não recebe `style` e a borda é `Color.Black` fixo. Em tema escuro, texto e borda pretos sobre fundo escuro ficam ilegíveis: é o tipo de defeito que só aparece quando alguém abre a tela no modo escuro. O `Text` do Material 3 também aceita `autoSize` nas versões recentes, e é a escolha natural dentro de uma tela com tema. `BasicText` faz sentido em biblioteca de design system própria, que não depende do Material.

**Follow-ups prováveis:**
- *Como o `Text` do Material decide a cor?* → parâmetro `color`; se não vier, `style.color`; se não vier, `LocalContentColor`.
- *Como pegar isso antes do usuário?* → preview em tema claro e escuro (o projeto tem a anotação `UiModePreview`) e teste de captura de tela nos dois temas.

**O que diferencia uma resposta staff:** regra de arquitetura: telas de feature usam o componente de texto do design system; `BasicText` direto só dentro do próprio design system. Isso pode ser verificado por regra de lint ou de arquitetura.

🛠️ Exemplo: `AutoSizingBasicText` em [`BasicTextAutoSize.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/autosize/presentation/component/BasicTextAutoSize.kt). No app: Home → Text → Auto size.

---

### 5. [Staff] Quanto custa o auto size? Você usaria em cada item de uma lista longa?

**Resposta curta:** custa layouts de texto a mais: para achar o maior tamanho que cabe, o texto precisa ser medido em mais de um tamanho candidato. Num rótulo isolado é irrelevante; em todos os itens de uma lista que rola, eu mediria antes de adotar.

**Explicação aprofundada:** medir texto (quebrar em linhas, posicionar glifos) é das operações mais caras de uma tela comum. O auto size repete essa medição para tamanhos diferentes sempre que o texto ou as constraints (limites de largura e altura que o pai impõe) mudam. O número de candidatos cresce com `(maxFontSize − minFontSize) / stepSize`: os padrões (12 a 112 sp, passo de 0,25 sp) dão um espaço de busca bem maior que o de um título que só varia entre 12 e 16 sp com passo de 1 sp. Não tenho número medido neste projeto; a forma de obter é um macrobenchmark de rolagem (frame timing) com e sem auto size, em aparelho de entrada.

Alternativas mais baratas quando o conteúdo é previsível: escolher entre dois estilos por comprimento do texto, limitar a `maxLines` com reticências, ou calcular o tamanho uma vez fora da lista quando todos os itens têm o mesmo espaço.

**Follow-ups prováveis:**
- *Como reduzir o custo mantendo o recurso?* → intervalo estreito e passo maior (menos candidatos), e `key`/`contentType` corretos na lista para reaproveitar itens.
- *Como você saberia que piorou em produção?* → métrica de frames lentos por tela (JankStats ou a do seu fornecedor de monitoramento), comparando a versão com e sem a mudança.

**O que diferencia uma resposta staff:** não afirmar "é lento" nem "é rápido": propor o experimento, o aparelho, a métrica e o critério de decisão; e limitar o uso por regra do design system (auto size só em componentes aprovados).

🛠️ Exemplo: `BasicTextAutoSize` em [`BasicTextAutoSize.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/autosize/presentation/component/BasicTextAutoSize.kt) (usa os padrões, o caso de maior espaço de busca). No app: Home → Text → Auto size.

---

### 6. [Staff] O usuário aumentou a fonte do sistema. O auto size ajuda ou atrapalha?

**Resposta curta:** os dois. Ele evita corte quando a fonte cresce, mas também pode **desfazer** a escolha do usuário: se o espaço é fixo, o texto encolhe de volta até caber. O piso (`minFontSize`) é o que protege a leitura.

**Explicação aprofundada:** `minFontSize` e `maxFontSize` são em `sp`, unidade que acompanha a escala de fonte do sistema; então o piso também cresce com a preferência do usuário. Isso é bom (o mínimo respeita a escolha) e cria o caso difícil: com fonte grande, o mínimo pode não caber no espaço fixo de 200 × 50 dp do exemplo, e o texto trunca (pergunta 2). A resposta de layout é deixar o **espaço** crescer (altura mínima em vez de altura fixa, permitir segunda linha) e usar auto size só como ajuste fino.

**Follow-ups prováveis:**
- *Como testar?* → preview e teste de captura de tela com `fontScale` alto (o `@Preview` aceita `fontScale`), e uma passada manual com a fonte do sistema no máximo.
- *Posso usar `dp` no tamanho de fonte para "travar" o layout?* → tecnicamente dá para converter, mas isso ignora a preferência de acessibilidade; só se justifica em casos raros e documentados (um logotipo em texto, por exemplo).

**O que diferencia uma resposta staff:** transformar isso em critério de aceite do componente ("legível com fonte do sistema no máximo, sem truncar o valor principal") e em teste automatizado, não em revisão visual ocasional.

🛠️ Exemplo: `AutoSizingBasicText` em [`BasicTextAutoSize.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/autosize/presentation/component/BasicTextAutoSize.kt). No app: Home → Text → Auto size.

---

### 7. [Sênior] Qual a diferença entre `LineBreak.Simple`, `LineBreak.Paragraph` e `LineBreak.Heading`?

**Resposta curta:** são três configurações prontas de como o texto é quebrado em linhas. `Simple` é a mais rápida: preenche cada linha e passa para a próxima. `Paragraph` gasta mais processamento para melhorar a legibilidade de texto longo. `Heading` equilibra o comprimento das linhas, para títulos curtos.

**Explicação aprofundada:** `lineBreak` é uma propriedade de `TextStyle`. O exemplo põe o mesmo texto longo em duas colunas de 130 dp, uma com `Simple` e outra com `Paragraph`, justamente uma largura estreita em que a diferença aparece: a quebra simples decide linha a linha; a de parágrafo considera o parágrafo inteiro e pode quebrar mais cedo numa linha para evitar uma linha seguinte ruim. `Heading` não está no exemplo: é o que evita um título com uma palavra sozinha na última linha. O padrão do `Text` é `Simple`.

**Follow-ups prováveis:**
- *Quando eu não usaria `Paragraph`?* → em texto que muda muito ou em campos de edição, em que o texto é refeito a cada tecla; e em itens de lista com muito texto, sem medir antes.
- *O resultado é igual em todo aparelho?* → não necessariamente: a quebra é feita pelo mecanismo de texto da plataforma, e fonte, idioma e versão do Android influenciam. Compare em captura de tela, não de memória.

**O que diferencia uma resposta staff:** associar cada configuração a um papel tipográfico (corpo, título) e decidir isso uma vez, nos estilos do design system (pergunta 10).

🛠️ Exemplo: `InsertLineBreakText` em [`TextLineBreak.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/linebreak/presentation/component/TextLineBreak.kt). No app: Home → Text → Line break.

---

### 8. [Sênior] Como montar um `LineBreak` sob medida?

**Resposta curta:** `LineBreak` é a combinação de três eixos: `strategy` (algoritmo), `strictness` (rigor das regras de quebra) e `wordBreak` (onde uma palavra pode ser partida). Você cria um com o construtor ou parte de um pronto com `copy`.

**Explicação aprofundada:**

```kotlin
val bodyLineBreak = LineBreak(
    strategy = LineBreak.Strategy.HighQuality,
    strictness = LineBreak.Strictness.Strict,
    wordBreak = LineBreak.WordBreak.Phrase,
)
```

- `Strategy`: `Simple`, `HighQuality` (otimiza o parágrafo, é o de `Paragraph`) e `Balanced` (linhas de comprimento parecido, é o de `Heading`).
- `Strictness`: `Default`, `Loose`, `Normal`, `Strict`. Pesa principalmente em idiomas como japonês e chinês, que têm regras sobre quais caracteres podem iniciar ou terminar uma linha.
- `WordBreak`: `Default` ou `Phrase`, que tenta não separar unidades de sentido (útil em japonês e coreano).

O arquivo `TextCustomLineBreak.kt` ainda é só uma anotação com o link da documentação: é o próximo exemplo natural do tópico.

**Follow-ups prováveis:**
- *Todos os eixos funcionam em todas as versões do Android?* → não conte com isso: parte do comportamento depende do que a plataforma oferece em cada versão. Onde não há suporte, o texto usa a quebra disponível. Valide nas versões mínimas do seu app.

**O que diferencia uma resposta staff:** saber que esses eixos existem por causa de idiomas específicos e envolver localização e design na escolha, em vez de copiar um valor da documentação.

🛠️ Exemplo: sem exemplo executável ainda; a anotação está em [`TextCustomLineBreak.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/linebreak/presentation/component/TextCustomLineBreak.kt). O par `Simple` × `Paragraph` está em Home → Text → Line break.

---

### 9. [Sênior] Como ligar hifenização e o que pode dar errado?

**Resposta curta:** `TextStyle(hyphens = Hyphens.Auto)` permite partir palavras no fim da linha com hífen; `Hyphens.None` desliga. A hifenização depende do idioma do texto, então o idioma precisa estar certo.

**Explicação aprofundada:** hifenização e quebra de linha se combinam: em colunas estreitas (como os 130 dp do exemplo de quebra de linha), hifenizar reduz os "buracos" à direita. O idioma vem da configuração do aparelho ou de `localeList` no estilo (ou num trecho do `AnnotatedString`). Texto em português exibido com idioma inglês pode ser partido em lugares errados ou não ser partido.

**Follow-ups prováveis:**
- *Texto que mistura idiomas?* → marque os trechos com `SpanStyle(localeList = …)` num `AnnotatedString`.
- *Custa desempenho?* → acrescenta trabalho à quebra de linha; vale a mesma cautela da estratégia de parágrafo em listas.

**O que diferencia uma resposta staff:** lembrar que nomes próprios, códigos e valores (um código de boleto, um e-mail) não devem ser hifenizados, e tratar esses campos com estilo próprio.

🛠️ Exemplo: sem exemplo no app ainda (bom candidato para o tópico Line break).

---

### 10. [Staff] Num app grande, onde a regra de quebra de linha deveria ser decidida?

**Resposta curta:** nos estilos de tipografia do design system, uma vez: corpo de texto com a configuração de parágrafo, títulos com a de título, e texto de interface curto com a simples. As telas só escolhem o papel (`bodyMedium`, `titleLarge`), não a quebra.

**Explicação aprofundada:** o exemplo cria um `TextStyle(fontSize = 14.sp, lineBreak = …)` dentro da tela, o que serve para estudar a diferença. Em produto, isso espalhado gera inconsistência (cada tela quebra de um jeito) e custo escondido (alguém liga a estratégia de parágrafo num item de lista). Colocando `lineBreak` e `hyphens` dentro dos estilos da `Typography`, a decisão fica revisável num lugar só e muda para todo o app de uma vez.

**Follow-ups prováveis:**
- *Como migrar um app que já tem estilos soltos?* → inventário dos `TextStyle(` criados fora do design system (busca ou regra de lint), troca por estilos do tema em lotes, e teste de captura de tela para ver o que mudou.
- *E campos de edição?* → mantenha a quebra simples: o texto muda a cada tecla.

**O que diferencia uma resposta staff:** dono definido (time de design system), regra automatizada que impede `TextStyle` literal em telas de feature, e comparação de capturas de tela como rede de segurança da mudança.

🛠️ Exemplo: `InsertLineBreakText` em [`TextLineBreak.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/linebreak/presentation/component/TextLineBreak.kt). No app: Home → Text → Line break.

---

### 11. [Sênior] Qual o problema de passar `style = TextStyle(textAlign = …, fontSize = …)` para um `Text`?

**Resposta curta:** um `TextStyle(...)` novo **substitui** o estilo que viria do tema (`LocalTextStyle`); ele não é somado. Fonte, peso, altura de linha e espaçamento entre letras do tema se perdem; só o que você declarou fica.

**Explicação aprofundada:** `TextSample` faz isso no rótulo:

```kotlin
style = TextStyle(
    textAlign = TextAlign.Center,
    fontSize = MaterialTheme.typography.bodyMedium.fontSize,
)
```

O código pega só o `fontSize` do `bodyMedium` e descarta o resto do estilo. O jeito correto é partir do estilo completo: `MaterialTheme.typography.bodyMedium.copy(textAlign = TextAlign.Center)`, ou usar os parâmetros do próprio `Text` (`textAlign = TextAlign.Center`), que são mesclados sobre o estilo. A cor ainda funciona porque o `Text` do Material cai em `LocalContentColor` quando o estilo não define cor.

**Follow-ups prováveis:**
- *`copy` × `merge`?* → `copy` troca campos de um estilo; `a.merge(b)` aplica sobre `a` só os campos que `b` define. Para "tema + ajustes", os dois servem.
- *E os exemplos de quebra de linha, que criam `TextStyle(fontSize = 14.sp, lineBreak = …)`?* → mesmo efeito: perdem a tipografia do tema. Para comparar quebras, o correto seria `bodyMedium.copy(lineBreak = …)`.

**O que diferencia uma resposta staff:** enxergar o padrão (estilo literal em tela) como dívida que cresce com o número de times e propor a regra automatizada da pergunta 10.

🛠️ Exemplo: `TextSample` em [`TextLineBreak.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/linebreak/presentation/component/TextLineBreak.kt). No app: Home → Text → Line break.

---

### 12. [Sênior] Um componente de exemplo abre `MaterialTheme { }` por conta própria. O que isso causa?

**Resposta curta:** `MaterialTheme { }` sem argumentos aplica o tema **padrão** do Material (cores, tipografia e formas de fábrica) ao conteúdo. Dentro de um app com tema próprio, esse trecho passa a ignorar o tema do app, inclusive o modo escuro definido por ele.

**Explicação aprofundada:** `TextSample` envolve o conteúdo em `MaterialTheme { … }` e pinta o fundo com `MaterialTheme.colorScheme.background`. Quando é chamado pela galeria do app (que já está dentro de `ShowcaseJetpackComposeTheme`), o tema do app é sobrescrito naquele trecho: o fundo e o texto usam o esquema de cores claro padrão mesmo com o app em tema escuro. O preview `TextSamplePreview` ainda aplica `ShowcaseJetpackComposeTheme` por fora, que é anulado logo em seguida. Componente não deve escolher tema; quem escolhe é a raiz (a Activity ou o preview).

**Follow-ups prováveis:**
- *Quando aninhar tema é legítimo?* → quando a intenção é mudar o tema de uma região: um card sempre escuro, uma área de marca. Aí o tema aninhado é explícito e parte do tema atual (por exemplo, copiando o `colorScheme`).
- *Outro detalhe da assinatura?* → `samples: Map<String, @Composable () -> Unit>`: a ordem de exibição depende de o mapa preservar a ordem de inserção (o `mapOf` preserva), e `Map` não é um tipo que o compilador do Compose trate como estável. Uma lista de pares ou de um tipo próprio expressa melhor a intenção.

**O que diferencia uma resposta staff:** regra simples e verificável: `MaterialTheme(` só aparece no módulo de design system e nas raízes (Activity, preview, teste).

🛠️ Exemplo: `TextSample` em [`TextLineBreak.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/linebreak/presentation/component/TextLineBreak.kt). No app: Home → Text → Line break.

---

### 13. [Sênior] Num `Row` com `weight`, em que ordem os filhos são medidos?

**Resposta curta:** primeiro os filhos **sem** `weight`, na ordem de declaração, cada um com o espaço que ainda resta. Depois, o espaço que sobrou é dividido entre os filhos **com** `weight`, na proporção dos pesos.

**Explicação aprofundada:** em `TextSample`, o rótulo e o conteúdo têm `weight(1f)`: cada um recebe metade da largura, não importa o tamanho do conteúdo. O comentário dentro do `Row` descreve outra coisa (um `fillMaxWidth()` no rótulo e o conteúdo medido primeiro): ficou de uma versão anterior e não corresponde mais ao código. Vale como alerta de revisão: comentário que explica mecanismo precisa ser atualizado junto com o código, ou engana quem estuda por ele.

Sem `weight`, um `Text` longo declarado primeiro pode ocupar toda a largura e deixar zero para o irmão seguinte. As saídas são `weight(1f)` no texto (ele fica com o que sobra depois dos irmãos fixos) ou `weight(1f, fill = false)` (ocupa até esse espaço, sem esticar).

**Follow-ups prováveis:**
- *Texto longo ao lado de um ícone fixo?* → `Text(modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)` e o ícone sem peso: o ícone é medido primeiro e nunca some.

**O que diferencia uma resposta staff:** explicar pela regra de medição (uma passada, constraints de pai para filho), e não por tentativa e erro com modifiers.

🛠️ Exemplo: `TextSample` em [`TextLineBreak.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/linebreak/presentation/component/TextLineBreak.kt). No app: Home → Text → Line break.

---

### 14. [Staff] Um texto muda a cada frame (cor animada, contador). Como evitar recompor a tela inteira?

**Resposta curta:** separando o que muda. Cor animada: use a variante de `BasicText` que recebe a cor como função (`ColorProducer`), lida só na fase de desenho. Conteúdo que muda (contador): isole o `Text` num composable pequeno e leia o estado o mais perto possível dele, para que só ele recomponha.

**Explicação aprofundada:** o Compose tem três fases: composição (o que mostrar), layout (medir e posicionar) e desenho. Um estado lido no corpo de um composable invalida a composição daquele escopo; lido só no desenho, invalida só o desenho. Passar `color = animatedColor.value` como parâmetro lê o estado na composição, a cada frame. Mudar o **conteúdo** do texto sempre exige novo layout do texto: não há como evitar, só como restringir o alcance. Para texto desenhado em `Canvas`, `rememberTextMeasurer()` com `drawText` dá controle total, ao custo de você cuidar de acessibilidade.

**Follow-ups prováveis:**
- *Como provar que melhorou?* → contagem de recomposições no Layout Inspector para o diagnóstico, e teste que conta recomposições ou benchmark de frames para impedir regressão.
- *Números que mudam de largura fazem o layout "tremer"?* → use algarismos de largura fixa (`fontFeatureSettings = "tnum"`), se a fonte tiver esse recurso.

**O que diferencia uma resposta staff:** medir antes de otimizar e escolher o nível certo de solução: muitas vezes basta mover a leitura do estado; texto em `Canvas` é o último recurso.

🛠️ Exemplo: sem exemplo no app ainda.

---

### 15. [Staff] Como você testa texto: truncamento, quebra de linha e tamanho calculado?

**Resposta curta:** em três camadas. Conteúdo e semântica com teste de UI do Compose (`assertTextEquals`, `onNodeWithText`). Geometria com o `TextLayoutResult` (número de linhas, overflow, tamanho de fonte usado). Aparência com teste de captura de tela em combinações de tema, escala de fonte e idioma.

**Explicação aprofundada:** o `TextLayoutResult` pode ser obtido no teste pela ação de semântica `GetTextLayoutResult`; o projeto já faz isso em outro tópico, no teste do campo seguro (`StateBasedStatefulBasicSecurityTextFieldTest`, função `displayedText()`), para ler o texto realmente desenhado. A mesma técnica responde "truncou?" (`hasVisualOverflow`), "quantas linhas?" (`lineCount`) e "que fonte o auto size escolheu?" (`layoutInput.style.fontSize`). Esses testes rodam na JVM com Robolectric, mas a medição de texto na JVM não usa as fontes do aparelho: sirvem para regra ("uma linha só", "não trunca com este texto"), não para pixel exato. Para pixel, captura de tela em emulador fixo.

O tópico Text style ainda só tem uma anotação, e ela aponta para um material sobre testes em Compose: é um bom lugar para o primeiro exemplo com teste.

**Follow-ups prováveis:**
- *Que combinações cobrir em captura de tela?* → no mínimo tema claro/escuro, escala de fonte padrão e máxima, e o idioma de textos mais longos que o app suporta.
- *Teste de texto fica instável?* → fica se depender de fonte do sistema. Fixe o emulador e empacote a fonte no app.

**O que diferencia uma resposta staff:** definir o que roda em cada PR (regras na JVM, segundos) e o que roda por componente do design system (capturas), com dono para aprovar diferenças.

🛠️ Exemplo: sem exemplo de teste nesta categoria; a anotação está em [`EmailTextComponent.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/textstyle/presentation/component/EmailTextComponent.kt), e a técnica de `TextLayoutResult` está no teste do tópico Secure text field (Home → Text input → Secure text field).

---

### 16. [Staff] O app vai para outros idiomas. O que muda nas decisões de texto?

**Resposta curta:** três coisas: o comprimento (traduções podem ficar bem mais longas que o original), a direção (árabe e hebraico são da direita para a esquerda, RTL) e as regras de quebra (chinês, japonês e coreano não separam palavras com espaço). Layout com largura fixa e texto de uma linha é o primeiro a quebrar.

**Explicação aprofundada:** para comprimento: evitar largura fixa (os 200 dp e 130 dp dos exemplos são didáticos), permitir segunda linha, e usar auto size só como ajuste (perguntas 1 e 6). Para direção: `TextAlign.Start`/`End` em vez de `Left`/`Right`, e `padding(start = …)`. Para quebra: `LineBreak.Strictness` e `WordBreak.Phrase` existem para esses idiomas (pergunta 8), e `Hyphens.Auto` depende do idioma certo (pergunta 9). Texto com variáveis ("Você tem 3 mensagens") vem de recursos com plurais, nunca de concatenação.

**Follow-ups prováveis:**
- *Como achar problemas sem falar o idioma?* → pseudolocalização (idiomas de teste do Android que alongam o texto e invertem a direção) em capturas de tela automáticas.
- *Números e moeda?* → formatadores com `Locale`, não `String.format` fixo.

**O que diferencia uma resposta staff:** colocar pseudolocalização e RTL no pipeline de capturas de tela dos componentes base, para o problema aparecer no PR e não na loja.

🛠️ Exemplo: sem exemplo no app ainda.

---

### 17. [Staff] Code review: o que está errado?

```kotlin
@Composable
fun ProductCardTitle(product: Product, isHighlighted: Boolean) {
    MaterialTheme {
        Row(Modifier.fillMaxWidth()) {
            BasicText(
                text = product.name,
                autoSize = TextAutoSize.StepBased(),
                style = TextStyle(
                    fontSize = MaterialTheme.typography.titleMedium.fontSize,
                    lineBreak = LineBreak.Paragraph,
                ),
                onTextLayout = { result ->
                    if (result.hasVisualOverflow) Log.i("Card", "truncou: ${product.name}")
                },
            )
            Icon(Icons.Filled.Star, contentDescription = null)
        }
    }
}
```

**Problemas:**
1. `MaterialTheme { }` dentro do componente: troca o tema do app pelo padrão (pergunta 12).
2. `BasicText` sem cor: texto preto em qualquer tema; e `TextStyle(...)` novo, que descarta a tipografia do `titleMedium` e só aproveita o `fontSize`, que o `autoSize` ainda substitui (perguntas 4 e 11).
3. `StepBased()` com os padrões e sem `maxLines` nem altura limitada: o título pode crescer até 112 sp ou nem ter contra o que se ajustar; e o intervalo largo com passo de 0,25 sp é o caso mais caro, num item de lista (perguntas 1, 3 e 5).
4. `LineBreak.Paragraph` num título de uma linha em lista: custo sem benefício; para título, a configuração é `Heading` (pergunta 7).
5. O texto sem `weight` é medido antes do ícone: um nome longo empurra o ícone para fora (pergunta 13). O ícone decorativo com `contentDescription = null` está correto, mas `isHighlighted` nunca é usado.
6. `modifier` não é parâmetro, e o log de truncamento escreve o nome do produto a cada layout.

**Versão corrigida:**

```kotlin
@Composable
fun ProductCardTitle(
    name: String,
    isHighlighted: Boolean,
    modifier: Modifier = Modifier,
) {
    val titleStyle = MaterialTheme.typography.titleMedium
    Row(modifier = modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = name,
            modifier = Modifier.weight(1f),
            style = titleStyle.copy(lineBreak = LineBreak.Heading),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            autoSize = TextAutoSize.StepBased(
                minFontSize = 12.sp,
                maxFontSize = titleStyle.fontSize,
                stepSize = 1.sp,
            ),
        )
        if (isHighlighted) {
            Icon(Icons.Filled.Star, contentDescription = null)
        }
    }
}
```

O tema vem de fora; o auto size só reduz a partir do tamanho do estilo, com poucos candidatos; o ícone é medido primeiro e o texto fica com o resto. Se "destacado" for informação relevante para leitor de tela, ela entra na descrição do card, não no ícone. 🛠️ Exemplo: `BasicTextAutoSize` em [`BasicTextAutoSize.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/autosize/presentation/component/BasicTextAutoSize.kt) e `TextSample` em [`TextLineBreak.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/linebreak/presentation/component/TextLineBreak.kt). No app: Home → Text → Auto size e Line break.

---

**Pergunta-síntese para treinar em voz alta:** *"Desenhe o componente de título e descrição de um card de produto usado por 30 telas, em 12 idiomas (um deles RTL), numa lista com milhares de itens: o nome precisa caber em uma linha sem ficar ilegível, a descrição tem até três linhas bem quebradas, e tudo deve respeitar a fonte do sistema no máximo e o tema escuro. Que estilos, que regras de quebra e de tamanho automático, o que fica no design system, e que testes impedem regressão?"*
