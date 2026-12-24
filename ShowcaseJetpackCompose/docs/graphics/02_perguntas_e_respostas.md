# Graphics — Perguntas e respostas (sênior → staff)

> Leia o [`README.md`](README.md) da categoria antes: ele lista cada exemplo e o arquivo. Cada pergunta indica o exemplo do app que a demonstra (ou avisa quando ainda não há exemplo).
> Etiquetas: **[Sênior]** domínio da API e das armadilhas · **[Staff]** design, escala (milhões de usuários), migração, observabilidade, influência na organização.
> Versões do projeto: Compose BOM 2026.11 (Compose 1.13), Kotlin 2.4, `minSdk 24`. Os níveis de API citados para blur e mesh gradient foram conferidos no código-fonte do Compose 1.13 (`ui/draw/Blur.kt`, `ui/graphics/blur/ProgressiveBlur.kt`, `ui/graphics/MeshGradient*.kt`). Este documento não traz medições: onde aparece uma conta, ela está marcada como conta.

## Índice

| # | Pergunta | Nível | Exemplo |
|---|---|---|---|
| 1 | Como desenhar um hexágono e por que `drawWithCache`? | Sênior | `HexagonShape` |
| 2 | Desenhar um `Path` recorta o toque? `Path` × `Shape` | Sênior | `HexagonShape` |
| 3 | Como animar a transição entre duas formas (morphing)? | Sênior | sem exemplo (anotação `PolygonShapesAndMorphing.kt`) |
| 4 | O que é mesh gradient e quando usar? | Sênior | `MeshGradientSampleComponent` |
| 5 | Grade, coordenadas normalizadas e pontos de controle | Sênior | `MeshGradientSampleComponent` |
| 6 | Mesh gradient com `minSdk 24`: o que roda em cada API e como testar? | Staff | `MeshGradientSampleComponent` + `CatalogSmokeTest` |
| 7 | Como animar um mesh gradient sem recompor? | Staff | sem exemplo (anotações `AnimatedAuroraMeshBackground.kt`, `LiquidBackdrops.kt`) |
| 8 | O que `Modifier.blur` faz por baixo? | Sênior | `UniformBlurImageComponent` |
| 9 | `BlurredEdgeTreatment`: retângulo, forma e `Unbounded` | Sênior | `RectangleImagemComponent` e irmãos |
| 10 | Blur direcional (`radiusX` ≠ `radiusY`) | Sênior | `DirectionalMotionBlurImageComponent` |
| 11 | Blur progressivo com `BlurRadiusSpec` | Sênior | `VerticalProgressiveBlurImageComponent` |
| 12 | Blur com `minSdk 24`: o que o usuário de cada API vê? | Staff | todos os exemplos de blur |
| 13 | Para que serve `Modifier.blur { }` com `BlurScope`? | Sênior | `UsingBlurScopeComponent` |
| 14 | Quanto custa um blur? Camadas, overdraw e listas | Staff | `SongListTopBottomBlurComponent` (vazio) |
| 15 | `graphicsLayer`, `RenderEffect` e `RuntimeShader` | Sênior | exemplos de blur |
| 16 | Como fazer "vidro fosco" (blur do que está atrás)? | Staff | sem exemplo (anotação `LiquidBackdrops.kt`) |
| 17 | Como testar e observar efeitos gráficos? | Staff | `CatalogSmokeTest` |
| 18 | Code review: header premium | Staff | 1–15 |

---

### 1. [Sênior] Como você desenha um hexágono no Compose, e por que o exemplo usa `drawWithCache`?

**Resposta curta:** com a biblioteca `androidx.graphics:graphics-shapes`: `RoundedPolygon(numVertices = 6, radius, centerX, centerY)` gera o polígono, `toPath().asComposePath()` o converte em `Path` do Compose e `drawPath` pinta. O `drawWithCache` existe porque montar o polígono e o `Path` aloca objetos: o bloco de cache roda só quando o tamanho (ou um estado lido nele) muda, e o `onDrawBehind` só desenha.

**Explicação aprofundada:** em `HexagonShape`, o raio é `size.minDimension / 2f` e o centro é o meio da área. Tudo isso depende só de `size`, então o lugar certo é o bloco de cache. Se o mesmo código estivesse num `Canvas { }` ou num `drawBehind { }`, o polígono e o `Path` seriam recriados em **todo** redesenho (por exemplo, a cada frame de uma animação de cor). O nome `RoundedPolygon` engana: sem `rounding = CornerRounding(...)` os cantos são vivos; o arredondamento é opcional.

**Follow-ups prováveis:**
- *E se a cor fosse animada?* → leia o estado da cor dentro do `onDrawBehind`, não no bloco de cache: assim só o desenho roda de novo, e o `Path` continua em cache.
- *Por que não desenhar com `moveTo`/`lineTo`?* → dá, mas você reimplementa trigonometria, arredondamento de cantos e, depois, a interpolação entre formas, que a biblioteca já resolve.

**O que diferencia uma resposta staff:** notar que a dependência está escrita direto no `app/build.gradle.kts` (`"androidx.graphics:graphics-shapes:1.1.0"`), fora do catálogo de versões, e que formas de marca (hexágono, "cookie", estrela) deveriam ser um componente do design system, não um `drawWithCache` copiado por tela.

🛠️ Exemplo: `HexagonShape` em [`ShapesInCompose.kt`][shapes] (Home → Graphics → Shapes).

---

### 2. [Sênior] Se eu colocar um `clickable` nesse hexágono, o toque respeita a forma?

**Resposta curta:** não. `drawPath` só pinta; os limites do nó continuam sendo o retângulo inteiro (no exemplo, `fillMaxSize()`), e é ele que recebe o toque e o ripple. Para a forma valer para toque, recorte e sombra, ela precisa ser um `Shape` aplicado com `clip`/`graphicsLayer(shape, clip = true)`.

**Explicação aprofundada:** `Shape` é a interface que devolve um `Outline` para um tamanho. Para um polígono, crie uma classe que implementa `Shape`, gera o `Path` do `RoundedPolygon` (normalmente um polígono de raio 1 escalado por uma `Matrix` para o tamanho recebido) e devolve `Outline.Generic(path)`. Com `Modifier.clip(esseShape).clickable { }`, o teste de toque passa a respeitar o contorno. A ordem importa: `clip` antes de `clickable`.

**Follow-ups prováveis:**
- *`Outline.Generic` tem custo?* → recorte por `Path` arbitrário é mais caro que retângulo ou retângulo arredondado. Para um avatar isolado, tudo bem; para centenas de itens de lista, pese.
- *E a sombra?* → sombra por elevação depende do `Outline`; contornos não convexos têm suporte limitado em APIs antigas. Teste no menor nível de API que você suporta.

**O que diferencia uma resposta staff:** separar três perguntas que o time costuma misturar: o que é **pintado**, o que é **recortado** e o que é **tocável**, e exigir um teste de toque em coordenadas conhecidas (canto fora da forma) no componente base.

🛠️ Exemplo: `HexagonShape` em [`ShapesInCompose.kt`][shapes] (hoje só pinta; não há versão com `Shape` no app).

---

### 3. [Sênior] Como você anima a transição entre duas formas (um círculo virando estrela, por exemplo)?

**Resposta curta:** com `Morph(start, end)` da `graphics-shapes`: ele recebe dois `RoundedPolygon` e gera o `Path` intermediário para um `progress` entre 0 e 1 (`morph.toPath(progress).asComposePath()`). O `progress` vem de uma animação (`Animatable`, `animateFloatAsState`, `rememberInfiniteTransition`).

**Explicação aprofundada:** o `Morph` casa as curvas das duas formas uma vez, na construção; por isso crie-o com `remember` (ou no bloco de cache do `drawWithCache`) e só gere o `Path` no desenho. O `progress` deve ser lido **no desenho** (`onDrawBehind { }`), para que cada frame redesenhe sem recompor. Como `toPath` aceita um `Path` de destino, dá para reutilizar o mesmo objeto e não alocar por frame.

**Follow-ups prováveis:**
- *Onde isso aparece em produto?* → botões que mudam de forma ao pressionar, indicadores de carregamento, avatares. O Material 3 Expressive usa bastante.
- *O Compose 1.13 trouxe algo novo?* → a anotação do autor aponta o post "Polygon shapes and morphing" da release de novembro de 2026. O app ainda não usa essa API; não descrevo aqui o que não está no código.

**O que diferencia uma resposta staff:** tratar movimento como parte do design system: duração e curva como tokens, e respeito à configuração de "remover animações" do sistema.

🛠️ Exemplo: **sem exemplo no app ainda** (só a anotação [`PolygonShapesAndMorphing.kt`][morphing], em Home → Laboratório → Google snippets). Um exemplo que demonstraria: hexágono ↔ círculo com `Morph` e `Animatable`, ao lado de um contador de recomposições parado em 1.

---

### 4. [Sênior] O que é um mesh gradient e quando ele é melhor que empilhar gradientes lineares e radiais?

**Resposta curta:** é um gradiente definido por uma **grade 2D de vértices**, cada um com posição e cor; as cores são interpoladas dentro de cada célula (patch) da grade. Serve para fundos "orgânicos" com vários pontos de cor. Empilhar vários gradientes radiais com transparência dá um resultado parecido, mas cada camada pinta a área inteira de novo (overdraw) e o resultado é difícil de controlar.

**Explicação aprofundada:** o exemplo cria um `MeshGradientPainter(rows = 1, columns = 1) { setVertex(...) }` com quatro vértices (vermelho, azul, verde, amarelo) e o aplica com `Modifier.paint(painter)`. `rows` e `columns` contam **patches**, não vértices: uma malha 1×1 tem `(1+1) × (1+1) = 4` vértices. O painter não tem tamanho intrínseco (`Size.Unspecified`): ele preenche o que o layout der. O construtor é anotado com `@RememberInComposition`, por isso o exemplo o envolve em `remember`.

**Follow-ups prováveis:**
- *Com 1×1, isso é diferente de um gradiente comum?* → pouco: uma célula só, sem vértice interno e sem pontos de controle, é essencialmente a mistura das quatro cores dos cantos. O ganho aparece com mais células e vértices deslocados.
- *`hasBicubicColor`?* → parâmetro do painter: `true` usa interpolação Catmull-Rom nas cores (transições mais suaves), `false` (padrão) usa bilinear, um pouco mais barata.

**O que diferencia uma resposta staff:** perguntar pelo fallback antes de aprovar o visual: qual nível de API, o que acontece em aparelho de entrada, e se o fundo é decorativo (pode degradar para cor sólida) ou parte da marca.

🛠️ Exemplo: `MeshGradientSampleComponent` em [`MeshGradients.kt`][mesh] (Home → Graphics → Mesh gradient).

---

### 5. [Sênior] Explique os conceitos do mesh gradient: dimensões da grade, coordenadas normalizadas e pontos de controle.

**Resposta curta:** a grade tem `rows × columns` patches e `(rows+1) × (columns+1)` vértices. As posições são **normalizadas**: `(0,0)` é o canto superior esquerdo e `(1,1)` o inferior direito da área desenhada, então o mesmo painter serve para qualquer tamanho. Cada vértice aceita quatro **pontos de controle de Bézier** (`leftControlPoint`, `topControlPoint`, `rightControlPoint`, `bottomControlPoint`), dados como deslocamento relativo à posição do vértice, que curvam as arestas.

**Explicação aprofundada:** quando um ponto de controle fica em `Offset.Unspecified` (o padrão, e o caso do exemplo), o renderizador infere a tangente a partir dos vizinhos para manter a transição suave entre patches. Vértice não configurado fica em `Offset.Zero` com `Color.Transparent`: esquecer um `setVertex` numa grade maior gera um "buraco" puxado para o canto. `setVertex` valida os índices (`row in 0..rows`, `column in 0..columns`) e lança exceção fora disso. As cores são convertidas para sRGB ao serem gravadas.

**Follow-ups prováveis:**
- *Posso pôr um vértice fora de 0..1?* → a posição é só um número; mas a área de desenho é a do nó. Para "vazar" de propósito, confira o recorte do pai.
- *Como fazer o gradiente "respirar"?* → mova os vértices internos e/ou os pontos de controle ao longo do tempo (pergunta 7).

**O que diferencia uma resposta staff:** propor que o designer entregue a malha como dados (lista de vértices e cores), versionada, em vez de valores espalhados no código.

🛠️ Exemplo: `MeshGradientSampleComponent` em [`MeshGradients.kt`][mesh]. A anotação [`AnimatedAuroraMeshBackground.kt`][aurora] registra o plano do autor de implementar os quatro exemplos da documentação e explorar cada um desses conceitos; **ainda não há exemplo** com mais de um patch nem com pontos de controle explícitos.

---

### 6. [Staff] O app tem `minSdk 24`. O mesh gradient funciona em todos os aparelhos? Como você garante isso?

**Resposta curta:** a API é a mesma, mas o caminho de renderização muda por nível de API. No Compose 1.13, em API 34+ o desenho usa a API `Mesh` da plataforma (`android.graphics.MeshSpecification`, com shaders); abaixo disso, o Compose divide a malha em triângulos e desenha com `Canvas.drawVertices`. Mesmo em API 34+, se o canvas não for acelerado por hardware, ele cai no caminho de `drawVertices`. Então funciona, mas o resultado visual e o custo podem diferir: precisa ser visto em aparelho real nos dois lados da fronteira.

**Explicação aprofundada:** fato verificado neste projeto: o exemplo falha no Robolectric com `MeshSpecification construction failed`. Por isso o teste de fumaça do catálogo ([`CatalogSmokeTest.kt`][smoke]) mantém uma lista `needsRealDevice` e pula `graphics/meshgradient/Mesh Gradient Sample`. Isso é uma decisão honesta (o teste diz o que não cobre), mas deixa o exemplo **sem nenhuma verificação automática**. O comentário do código-fonte do Compose diz que `drawVertices` é acelerado por hardware a partir da API 29; abaixo disso, espere o caminho mais lento.

**Follow-ups prováveis:**
- *Como cobrir o buraco no teste?* → teste instrumentado (emulador API 34+ e um abaixo de 34) com captura de tela, ou no mínimo um teste que compõe e não lança exceção nos dois níveis.
- *E o preview do Android Studio?* → não assuma: confira se o preview renderiza o mesmo caminho que o aparelho.
- *Vale uma checagem de versão no código?* → só se o produto quiser um visual diferente em APIs antigas (cor sólida, imagem estática); a biblioteca já escolhe o renderizador.

**O que diferencia uma resposta staff:** transformar "funciona no meu Pixel" numa matriz: nível de API × aceleração por hardware × classe de aparelho, com um responsável por olhar cada célula antes do lançamento, e uma chave remota para desligar o efeito se a taxa de frames lentos subir.

🛠️ Exemplo: `MeshGradientSampleComponent` em [`MeshGradients.kt`][mesh] e a `MeshGradientSampleActivity` (Home → Graphics → Mesh gradient); a exclusão está em [`CatalogSmokeTest.kt`][smoke].

---

### 7. [Staff] Como você animaria um fundo de mesh gradient em tela cheia sem derrubar a taxa de frames?

**Resposta curta:** lendo o estado animado **dentro do bloco** do `MeshGradientPainter`. Esse bloco roda no desenho (`DrawScope`) e observa leituras de estado: quando o valor muda, só o desenho é refeito, sem recomposição nem novo layout. O painter em si fica num `remember` e nunca é recriado.

**Explicação aprofundada:** a documentação do construtor diz isso de forma explícita ("This block is executed in a DrawScope and hence can observe reads to any mutable state"). O erro comum é o inverso: calcular as posições no corpo do composable e recriar o painter a cada frame (`remember(t) { MeshGradientPainter(...) }`), o que recompõe e realoca a configuração 60 a 120 vezes por segundo. Outros cuidados: poucas células (cada patch custa geometria), pausar a animação quando a tela não está visível, e não animar atrás de conteúdo que já tem blur.

**Follow-ups prováveis:**
- *De onde vem o tempo?* → `rememberInfiniteTransition` ou um `withFrameNanos` gravando num `mutableFloatStateOf`; em ambos, a leitura acontece no bloco do painter.
- *E bateria?* → um fundo animado sem fim mantém a GPU acordada. Defina regra de produto: animar por alguns segundos, parar em modo de economia de energia e quando "remover animações" estiver ligado.

**O que diferencia uma resposta staff:** orçamento explícito (tempo de frame no aparelho de entrada, medido com Macrobenchmark e `FrameTimingMetric`), critério de desligamento e métrica de campo, em vez de "ficou liso no meu aparelho".

🛠️ Exemplo: **sem exemplo no app ainda**. As anotações [`AnimatedAuroraMeshBackground.kt`][aurora] e [`LiquidBackdrops.kt`][liquid] (Home → Laboratório → Liquid backdrops) registram a intenção. Um exemplo que demonstraria: malha 3×3 com o vértice central movido por `rememberInfiniteTransition` lido dentro do bloco, com contador de recomposições na tela.

---

### 8. [Sênior] O que `Modifier.blur(radius)` faz por baixo?

**Resposta curta:** desenha o conteúdo do composable numa **camada gráfica separada** (`graphicsLayer`) e aplica nela um `RenderEffect` de blur (`BlurEffect`). Não é um filtro sobre um bitmap na CPU: é um efeito aplicado pela thread de renderização na GPU. O efeito só existe a partir do Android 12 (API 31); em versões anteriores o modifier é ignorado.

**Explicação aprofundada:** no Compose 1.13, a versão com raio em `Dp` é literalmente um `graphicsLayer { renderEffect = BlurEffect(...); shape = ...; clip = ... }`. Dois detalhes do código-fonte: o efeito só é criado se **os dois** raios forem maiores que zero; e, como o blur espalha pixels além dos limites, a camada é recortada nos limites do conteúdo quando o tratamento de borda tem forma. O blur vale para tudo o que o composable desenha: imagem, texto, filhos.

**Follow-ups prováveis:**
- *Ele desfoca o que está atrás do composable?* → não. Desfoca o **próprio** conteúdo. "Vidro fosco" é outro problema (pergunta 16).
- *O raio em `dp` vira o quê?* → pixels, pela densidade. O mesmo `8.dp` é um raio maior em pixels numa tela mais densa, o que mantém a aparência parecida.

**O que diferencia uma resposta staff:** começar pela pergunta "o que o usuário de Android 11 vê?" (pergunta 12) e só depois discutir o efeito.

🛠️ Exemplo: `UniformBlurImageComponent` em [`UniformBlur.kt`][uniform] e a `UniformBlurActivity` (Home → Laboratório → Google snippets → Uniform Blur Image).

---

### 9. [Sênior] Para que serve `BlurredEdgeTreatment`? Qual a diferença entre `Rectangle`, uma forma e `Unbounded`?

**Resposta curta:** ele decide o que acontece nas **bordas**. Com forma (`Rectangle`, que é o padrão, ou `BlurredEdgeTreatment(RoundedCornerShape(16.dp))`), o resultado é recortado na forma e os pixels de fora são amostrados repetindo a borda (`TileMode.Clamp`): a borda fica nítida. Com `Unbounded`, não há recorte e o que está fora é tratado como transparente (`TileMode.Decal`): a borda esfumaça para fora dos limites.

**Explicação aprofundada:** `BlurredEdgeTreatment` é uma `value class` com um `shape: Shape?`; `Unbounded` é `shape = null`. A recomendação da documentação da API: use forma para conteúdo opaco que não deve vazar (uma foto) e `Unbounded` para conteúdo com transparência que deve se espalhar (texto, uma forma solta). O arquivo do lab mostra os três casos lado a lado com a mesma imagem.

**Follow-ups prováveis:**
- *Com `Unbounded`, o blur aparece fora do composable?* → só se nenhum ancestral recortar. Um pai com `clip` ou uma lista com recorte corta o esfumaçado.
- *Por que a foto com `Unbounded` parece escurecer na borda?* → porque ela mistura com transparente; é o comportamento esperado de `Decal`.

**O que diferencia uma resposta staff:** padronizar a escolha no design system (foto = forma; texto e ícone = `Unbounded`) para o time não redescobrir a diferença tela por tela.

🛠️ Exemplo: `RoundedCornerShapeImagemComponent`, `RectangleImagemComponent` e `UnboundedImagemComponent` em [`ProgressiveBlurControlEdgeClipping.kt`][edge] (Home → Laboratório → Google snippets).

---

### 10. [Sênior] Como criar um efeito de movimento (motion blur) numa direção?

**Resposta curta:** passando raios diferentes por eixo: `Modifier.blur(radiusX = 20.dp, radiusY = 5.dp, ...)`. Um raio horizontal bem maior que o vertical dá a impressão de deslocamento lateral.

**Explicação aprofundada:** é o que `DirectionalMotionBlurImageComponent` faz, com `BlurredEdgeTreatment.Unbounded`. Armadilha que o código-fonte mostra: se **um** dos raios for zero, nenhum efeito é criado (a condição exige os dois maiores que zero). Um blur "só horizontal" pede um raio vertical pequeno, não zero. O eixo é sempre X ou Y da camada; para outra direção, o caminho é `BlurRadiusSpec.shader(...)` ou um shader próprio.

**Follow-ups prováveis:**
- *Como ligar isso à velocidade de um scroll ou arrasto?* → o raio precisa mudar por frame; use a variante com bloco (`blur { }`, pergunta 13) e leia a velocidade dentro do bloco para não recompor.

**O que diferencia uma resposta staff:** perguntar se o efeito comunica algo (direção, velocidade) ou só enfeita, porque ele custa uma camada e um passe de GPU por elemento.

🛠️ Exemplo: `DirectionalMotionBlurImageComponent` em [`DirectionalMotionBlur.kt`][directional] e a `DirectionalMotionBlurImageActivity` (Home → Laboratório → Google snippets).

---

### 11. [Sênior] O que é blur progressivo e como o Compose 1.13 o expõe?

**Resposta curta:** é um blur cujo raio **varia ao longo da superfície**: nítido de um lado, desfocado do outro. No Compose 1.13 você passa um `BlurRadiusSpec` para `Modifier.blur`: `BlurRadiusSpec.verticalGradient(startRadius = 0.dp, endRadius = 6.dp)` mantém o topo nítido e desfoca em direção à base.

**Explicação aprofundada:** as fábricas de `BlurRadiusSpec` são `uniform`, `verticalGradient`, `horizontalGradient`, `linearGradient` (entre dois pontos em `DpOffset`), `radialGradient` (a partir de um centro) e `shader` (o canal alfa de um `Shader` qualquer vira a intensidade, de 0 a 1, multiplicada por `maxRadius`). As variantes de gradiente também aceitam uma lista de `BlurStop(fraction, radius)` para vários pontos. Dois limites documentados na própria API: raios que variam no espaço são limitados a 150 px depois de resolvidos (o `uniform` não tem esse teto), e eles exigem API 33+. A mesma sobrecarga aceita `alpha`.

**Follow-ups prováveis:**
- *Por que API 33 e não 31?* → porque o raio variável é implementado com `RuntimeShader` (shaders em AGSL), que só existe a partir do Android 13. O uniforme usa o blur nativo da plataforma, disponível desde a API 31.
- *Onde se usa?* → transição suave sob uma barra superior, legenda sobre foto, bordas de uma lista.

**O que diferencia uma resposta staff:** lembrar que o mesmo código tem comportamentos diferentes conforme a API (com blur progressivo ou sem blur nenhum) e que o layout precisa ser legível em todos.

🛠️ Exemplo: `VerticalProgressiveBlurImageComponent` e `HorizontalProgressiveBlurImageComponent` em [`ProgressiveBlurImageComponent.kt`][progressive] e a `ProgressiveBlurImageComponentActivity` (Home → Laboratório → Google snippets). Observação: o comentário dentro de `HorizontalProgressiveBlurImageComponent` foi copiado da versão vertical e ainda fala em `verticalGradient`.

---

### 12. [Staff] O app tem `minSdk 24`. O que o usuário de cada versão do Android vê nos exemplos de blur, e o que você faria num produto?

**Resposta curta:** abaixo da API 31, **nada** é desfocado: a imagem aparece nítida. Nas APIs 31 e 32, o blur uniforme e o direcional funcionam, mas o progressivo (gradiente ou shader) não: o conteúdo aparece sem blur. A partir da API 33, tudo funciona. O Compose não lança erro nem avisa; o modifier é simplesmente ignorado.

**Explicação aprofundada:** isso está na documentação das funções e na implementação: para raio variável em API menor que 33, o efeito vira um efeito "identidade" (o conteúdo passa inalterado). Nenhum exemplo do app trata o caso: não há checagem de `Build.VERSION.SDK_INT` nem alternativa visual. Para um showcase é aceitável; num produto, há dois riscos:
1. **Legibilidade:** um texto sobre foto que dependia do blur para ter contraste fica ilegível. A alternativa é uma película translúcida (scrim) ou um gradiente escuro, que funcionam em qualquer API.
2. **Privacidade:** se o blur esconde algo (saldo, prévia de conteúdo pago, foto sensível), em Android 11 o dado aparece inteiro. Blur não é controle de acesso: não envie o dado, ou troque por um marcador.

**Follow-ups prováveis:**
- *Dá para desfocar em APIs antigas?* → sim, mas fora da GPU: desfocar o bitmap ao carregar (transformação na biblioteca de imagens, ou imagem já desfocada vinda do servidor). `RenderScript` está descontinuado desde o Android 12. Para conteúdo dinâmico, o custo em CPU raramente compensa.
- *Como centralizar a decisão?* → um modifier do design system (por exemplo, `Modifier.surfaceBlur(...)`) que escolhe entre blur e scrim, com a regra testada num lugar só.

**O que diferencia uma resposta staff:** trazer dados da base de usuários (percentual por nível de API), definir o comportamento degradado junto com design **antes** de implementar, e capturar telas de referência por nível de API.

🛠️ Exemplo: todos os de blur em Home → Laboratório → Google snippets ([`UniformBlur.kt`][uniform], [`DirectionalMotionBlur.kt`][directional], [`ProgressiveBlurImageComponent.kt`][progressive], [`ProgressiveBlurControlEdgeClipping.kt`][edge]). Rode-os num emulador API 30 e num API 32 para ver a diferença.

---

### 13. [Sênior] Para que serve a sobrecarga `Modifier.blur { }` com `BlurScope`, se já existe a versão com parâmetros?

**Resposta curta:** para **animar** o blur sem recompor. O bloco roda quando a camada é configurada e pode ler estado; quando o estado muda, só as propriedades da camada são reaplicadas. `BlurScope` expõe `size` (em `Dp`), `blurRadiusSpec`, `edgeTreatment` e `alpha`, e é um `Density` (dá para usar `.dp` e `toPx()` dentro dele).

**Explicação aprofundada:** a versão com parâmetros apenas chama a versão com bloco. Por dentro, o nó aplica o blur como propriedades de camada via `placeWithLayer`, do mesmo jeito que `graphicsLayer { }`: mudar só o raio empurra um novo `RenderEffect` para a camada existente, sem regravar o conteúdo. O padrão é `BlurRadiusSpec.uniform(0.dp)`, isto é, sem blur. Daí o defeito do exemplo: `UsingBlurScopeComponent` chama `Modifier.blur { }` com o bloco **vazio** (só um comentário). O resultado é uma imagem nítida, numa camada extra com recorte, e três imports sem uso (`RoundedCornerShape`, `BlurredEdgeTreatment`, `BlurRadiusSpec`). O exemplo está no catálogo, mas não demonstra nada ainda.

**Follow-ups prováveis:**
- *Posso criar o `BlurRadiusSpec` dentro do bloco a cada frame?* → para gradientes, o efeito resultante é comparado por valor e reaproveitado se nada mudou. Para `BlurRadiusSpec.shader(...)` não: cada chamada gera uma configuração que nunca é igual a outra; crie o shader uma vez e mude só os uniforms.
- *E se o lambda mudar a cada recomposição?* → o elemento compara o bloco por identidade; um lambda que captura valores instáveis é recriado e atualiza o nó. Prefira ler estado dentro do bloco a capturar valores.

**O que diferencia uma resposta staff:** reconhecer o padrão geral ("leia o estado na fase mais tardia possível") e aplicá-lo na revisão de qualquer efeito animado, não só no blur.

🛠️ Exemplo: `UsingBlurScopeComponent` em [`UsingBlurScopeComponent.kt`][scope] (Home → Laboratório → Google snippets → Using Blur Scope). Para demonstrar de fato: um `Slider` gravando num `mutableFloatStateOf` e `blur { blurRadiusSpec = BlurRadiusSpec.uniform(valor.dp) }`.

---

### 14. [Staff] Quanto custa um blur? O que muda se eu aplicá-lo em cada item de uma lista?

**Resposta curta:** cada composable com blur vira uma camada desenhada fora da tela (uma textura do tamanho do conteúdo) e depois filtrada na GPU. O custo cresce com a **área** da camada, com o raio e com o número de camadas. Um blur de tela cheia é uma coisa; trinta blurs em itens de lista, cada um com sua textura, é outra.

**Explicação aprofundada:** sem números inventados, o raciocínio que vale em entrevista:
- **Memória de GPU:** cada camada guarda uma textura. Uma camada de tela cheia tem o custo de mais uma tela inteira.
- **Overdraw:** a camada é desenhada e depois composta sobre o que está atrás; conteúdo translúcido sobre blur sobre gradiente animado soma passes sobre os mesmos pixels.
- **Invalidação:** se o conteúdo sob o blur muda a cada frame (scroll, vídeo, animação), a camada é regravada **e** filtrada a cada frame. Blur sobre conteúdo parado custa quase só na primeira vez.
- **Raio variável:** o blur progressivo roda shaders próprios em dois passes (horizontal e vertical); é mais caro que o blur uniforme nativo.

Para o caso clássico "bordas de uma lista esfumaçadas", prefira **um** efeito no contêiner (ou só uma faixa no topo e outra na base) a um blur por item. É o exemplo que o autor planejou em `SongListTopBottomBlurComponent`, mas a função está **vazia**: o item aparece na galeria e abre uma tela em branco.

**Follow-ups prováveis:**
- *Como você mede?* → no aparelho: Macrobenchmark com `FrameTimingMetric`, Perfetto (tempo da `RenderThread`), e as opções de desenvolvedor "Depurar overdraw da GPU" e "Criar perfil de renderização da GPU".
- *Um esmaecimento (fade) resolve sem blur?* → muitas vezes sim: um gradiente de alfa na borda é bem mais barato e funciona em qualquer API.

**O que diferencia uma resposta staff:** definir um orçamento ("no máximo um blur de tela cheia por tela; nenhum por item de lista"), colocá-lo na documentação do design system e ter um benchmark que falha quando alguém o estoura.

🛠️ Exemplo: `SongListTopBottomBlurComponent` em [`SongListTopBottomBlurExample.kt`][songlist] (Home → Laboratório → Google snippets → Song List Top Bottom Blur): **composable vazio**, só o link da documentação.

---

### 15. [Sênior] Qual a relação entre `graphicsLayer`, `RenderEffect` e `RuntimeShader`? Quais os níveis de API?

**Resposta curta:** `graphicsLayer` cria uma camada: o conteúdo é gravado nela e pode ser transformado (alfa, escala, rotação, recorte) sem redesenhar. `RenderEffect` é um efeito aplicado à camada inteira (blur, filtro de cor, deslocamento, encadeamento de efeitos) e existe desde a API 31. `RuntimeShader` é um shader escrito em AGSL (a linguagem de shader do Android) que roda por pixel; existe desde a API 33 e pode virar um `RenderEffect`.

**Explicação aprofundada:** no Compose, `graphicsLayer { renderEffect = ... }` recebe um `androidx.compose.ui.graphics.RenderEffect` (por exemplo `BlurEffect(...)`, ou um efeito da plataforma convertido com `asComposeRenderEffect()`). Em API menor que 31, a propriedade é ignorada. Os exemplos do lab usam os dois degraus: blur uniforme é o blur nativo (API 31); blur progressivo usa `RuntimeShader` encadeado (API 33). Outras ferramentas da mesma família: `drawWithCache` + `ShaderBrush` para pintar com shader (sem efeito de camada), e `CompositingStrategy.Offscreen` quando um `BlendMode` precisa de uma camada isolada.

**Follow-ups prováveis:**
- *`graphicsLayer` é sempre "de graça"?* → não. Transformações simples são baratas; forçar camada fora da tela (alfa com sobreposição, `Offscreen`, `renderEffect`) custa textura e passe extra.
- *Como escrever código seguro para API 24?* → isole o uso de `RuntimeShader` numa classe anotada com `@RequiresApi(33)` e escolha a implementação por `Build.VERSION.SDK_INT`, como o próprio Compose faz.

**O que diferencia uma resposta staff:** conhecer a tabela (31: `RenderEffect`; 33: `RuntimeShader`; 34: `Mesh`) de cor e usá-la para dizer **não**, ou "sim, com degradação", a um pedido de design.

🛠️ Exemplo: os de blur em Home → Laboratório → Google snippets ([`UniformBlur.kt`][uniform] para o degrau 31; [`ProgressiveBlurImageComponent.kt`][progressive] para o degrau 33).

---

### 16. [Staff] O designer pede "vidro fosco": um cartão translúcido que desfoca o que passa por trás dele. `Modifier.blur` resolve?

**Resposta curta:** não diretamente. `Modifier.blur` desfoca o conteúdo **do próprio** composable; o cartão não enxerga o que está atrás. Para vidro fosco é preciso capturar o fundo e desenhá-lo desfocado **dentro** da área do cartão, ou usar o blur de janela do sistema.

**Explicação aprofundada:** caminhos possíveis, com seus preços:
1. **Regravar o fundo numa camada** (`rememberGraphicsLayer()` + `record { }` no conteúdo de trás) e desenhá-la no cartão com um `RenderEffect` de blur e recorte. Funciona dentro do Compose, exige API 31+ para o blur e cuidado para não gravar o próprio cartão.
2. **Biblioteca** que encapsula isso (a mais conhecida é a Haze). Reduz código; adiciona dependência e precisa ser avaliada em desempenho.
3. **Blur de janela** (`Window.setBackgroundBlurRadius`, API 31+) para diálogos e painéis em janela própria; depende de o aparelho suportar blur entre janelas.
4. **Fingir:** película translúcida com leve gradiente. Em muitos aparelhos é a única opção, e costuma ser o fallback das outras três.

Como o fundo normalmente rola ou anima, o blur é recalculado a cada frame (pergunta 14): é o cenário mais caro.

**Follow-ups prováveis:**
- *E os "liquid backdrops" da anotação?* → o artigo que o autor salvou trata de fundos com mesh gradient animado. Fundo animado + vidro fosco por cima é a combinação mais pesada: decida qual dos dois o produto realmente precisa.

**O que diferencia uma resposta staff:** negociar o efeito por classe de aparelho (alto desempenho: vidro real; demais: película), com chave remota, e medir antes de ativar para todos.

🛠️ Exemplo: **sem exemplo no app ainda**; só a anotação [`LiquidBackdrops.kt`][liquid] (Home → Laboratório → Liquid backdrops). Um exemplo que demonstraria: lista rolando atrás de uma barra inferior com o fundo regravado e desfocado, e um interruptor para a versão com película.

---

### 17. [Staff] Como você testa e monitora efeitos gráficos como blur e mesh gradient?

**Resposta curta:** em camadas. Teste na JVM (Robolectric) para garantir que a tela compõe e não quebra; teste de captura de tela em aparelho ou emulador para a aparência; benchmark para o custo; e métrica de campo para saber o que acontece nos aparelhos dos usuários. Nenhuma camada sozinha basta, e a JVM é a mais limitada para gráficos.

**Explicação aprofundada:** o projeto já tem a prova do limite: `MeshSpecification construction failed` no Robolectric, e o [`CatalogSmokeTest`][smoke] pula o exemplo com uma lista explícita. Regra prática: tudo o que depende de GPU (`RenderEffect`, `RuntimeShader`, `Mesh`) precisa de aparelho ou emulador com aceleração para ser validado visualmente. O projeto também tem o Compose Preview Screenshot Testing configurado (veja [`../previews/02_perguntas_e_respostas.md`](../previews/02_perguntas_e_respostas.md)), mas não assuma que o renderizador de previews reproduz esses efeitos: verifique antes de confiar numa imagem de referência.

**Follow-ups prováveis:**
- *O que monitorar em produção?* → frames lentos e congelados por tela (Android vitals, `JankStats`), separados por nível de API e modelo; taxa de falhas na tela que usa o efeito.
- *Como lançar?* → atrás de uma chave remota, por porcentagem, começando pelos aparelhos mais fortes.

**O que diferencia uma resposta staff:** aceitar que a lista `needsRealDevice` é dívida visível e dar um destino a ela (um job instrumentado noturno), em vez de deixá-la crescer.

🛠️ Exemplo: [`CatalogSmokeTest.kt`][smoke] (lista `needsRealDevice`).

---

### 18. [Staff] Code review: o que está errado?

```kotlin
@Composable
fun PremiumHeader(scroll: Float, photo: Painter, balance: String, hidden: Boolean) {
  val painter = MeshGradientPainter(rows = 2, columns = 2) {
    setVertex(0, 0, Offset(0f, 0f), Color.Red)
    setVertex(0, 2, Offset(1f, 0f), Color.Blue)
    setVertex(2, 0, Offset(0f, 1f), Color.Green)
    setVertex(2, 2, Offset(1f, 1f), Color.Yellow)
  }
  val radius = (scroll / 10f).dp
  Box(Modifier.fillMaxWidth().height(220.dp).paint(painter)) {
    Image(
      painter = photo,
      contentDescription = null,
      modifier = Modifier.blur(BlurRadiusSpec.verticalGradient(0.dp, radius)),
    )
    Canvas(Modifier.matchParentSize()) {
      val hex = RoundedPolygon(6, size.minDimension / 2f, size.width / 2f, size.height / 2f)
      drawPath(hex.toPath().asComposePath(), Color.White.copy(alpha = 0.2f))
    }
    Text(balance, Modifier.blur(if (hidden) 12.dp else 0.dp))
  }
}
```

**Problemas:**
1. `MeshGradientPainter` criado no corpo, sem `remember`: o construtor é `@RememberInComposition`, e o painter (com seus buffers e renderizador) é recriado a cada recomposição.
2. Malha 2×2 tem 9 vértices e só 4 foram configurados: os outros 5 ficam em `Offset.Zero` com `Color.Transparent`, e o gradiente sai deformado (pergunta 5).
3. `scroll` é lido no corpo e vira um `BlurRadiusSpec` novo: cada pixel de scroll recompõe o header inteiro. O raio deveria ser lido no bloco de `blur { }` (pergunta 13).
4. O blur progressivo exige API 33; com `minSdk 24`, todo aparelho abaixo do Android 13 mostra a foto nítida e não há alternativa de contraste para o texto (pergunta 12).
5. `RoundedPolygon` e `Path` são alocados dentro do `Canvas`, em todo redesenho (que agora acontece a cada frame de scroll): o lugar é `drawWithCache` (pergunta 1).
6. Esconder o saldo com blur: abaixo da API 31 o saldo aparece inteiro, e com TalkBack o texto é lido de qualquer forma. É falha de privacidade, não detalhe visual.
7. Falta o parâmetro `modifier`.

**Versão corrigida:**

```kotlin
@Composable
fun PremiumHeader(
  scroll: () -> Float,
  photo: Painter,
  balance: String,
  hidden: Boolean,
  modifier: Modifier = Modifier,
) {
  val painter = remember {
    MeshGradientPainter(rows = 1, columns = 1) {
      setVertex(0, 0, Offset(0f, 0f), Color.Red)
      setVertex(0, 1, Offset(1f, 0f), Color.Blue)
      setVertex(1, 0, Offset(0f, 1f), Color.Green)
      setVertex(1, 1, Offset(1f, 1f), Color.Yellow)
    }
  }
  Box(modifier.fillMaxWidth().height(220.dp).paint(painter)) {
    Image(
      painter = photo,
      contentDescription = null, // decorativa
      contentScale = ContentScale.Crop,
      modifier = Modifier
        .matchParentSize()
        .blur {
          blurRadiusSpec = BlurRadiusSpec.verticalGradient(0.dp, (scroll() / 10f).dp)
        },
    )
    // Contraste que não depende do nível de API.
    Box(Modifier.matchParentSize().background(Color.Black.copy(alpha = 0.25f)))
    Box(
      Modifier.matchParentSize().drawWithCache {
        val hex = RoundedPolygon(6, size.minDimension / 2f, size.width / 2f, size.height / 2f)
          .toPath().asComposePath()
        onDrawBehind { drawPath(hex, Color.White.copy(alpha = 0.2f)) }
      },
    )
    Text(if (hidden) "••••••" else balance)
  }
}
```

O chamador passa `scroll = { scrollState.value.toFloat() }`; o header não recompõe durante o scroll. Em APIs abaixo da 33, a película garante a leitura. O saldo oculto não chega à árvore de UI. 🛠️ Exemplos relacionados: [`MeshGradients.kt`][mesh], [`ShapesInCompose.kt`][shapes], [`ProgressiveBlurImageComponent.kt`][progressive], [`UsingBlurScopeComponent.kt`][scope].

---

**Pergunta-síntese para treinar em voz alta:** *"A tela inicial de um app de música com 20 milhões de usuários e `minSdk 24` vai ganhar um fundo de mesh gradient animado com as cores da capa do álbum, uma barra de reprodução em vidro fosco e a lista de faixas com as bordas esfumaçadas. Que APIs você usa para cada parte, o que cada faixa de nível de API (24–30, 31–32, 33, 34+) vai ver, onde cada estado é lido para não recompor, qual o orçamento de camadas por tela, como você testa o que o Robolectric não roda e como faz o lançamento?"*

[shapes]: ../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/shapes/presentation/component/ShapesInCompose.kt
[mesh]: ../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/meshgradient/presentation/component/MeshGradients.kt
[aurora]: ../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/meshgradient/presentation/component/AnimatedAuroraMeshBackground.kt
[liquid]: ../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/liquidbackdrops/presentation/component/LiquidBackdrops.kt
[morphing]: ../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/googlesnippets/presentation/component/PolygonShapesAndMorphing.kt
[uniform]: ../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/googlesnippets/presentation/component/UniformBlur.kt
[edge]: ../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/googlesnippets/presentation/component/ProgressiveBlurControlEdgeClipping.kt
[directional]: ../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/googlesnippets/presentation/component/DirectionalMotionBlur.kt
[progressive]: ../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/googlesnippets/presentation/component/ProgressiveBlurImageComponent.kt
[scope]: ../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/googlesnippets/presentation/component/UsingBlurScopeComponent.kt
[songlist]: ../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/googlesnippets/presentation/component/SongListTopBottomBlurExample.kt
[smoke]: ../../app/src/test/kotlin/com/br/showcasejetpackcompose/core/navigation/CatalogSmokeTest.kt
