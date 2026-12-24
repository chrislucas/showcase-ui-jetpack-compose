# Images — Perguntas e respostas (sênior → staff)

> Leia o [`README.md`](README.md) da categoria antes. **Atenção:** os dois tópicos desta categoria (Image loading e ImageVector) hoje têm só anotações, sem exemplo executável: [`LoadImages.kt`][loadimages] e [`ImageVectorVsPainterResource.kt`][imagevector] guardam os links que o autor está estudando. Por isso, **toda** pergunta abaixo está marcada como "sem exemplo no app ainda" e sugere, em uma linha, o exemplo que demonstraria a resposta.
> Etiquetas: **[Sênior]** domínio da API e das armadilhas · **[Staff]** design, escala (milhões de usuários), migração, observabilidade, influência na organização.
> Versões do projeto: Compose BOM 2026.11 (Compose 1.13), Kotlin 2.4, `minSdk 24`. O Coil está declarado em `gradle/libs.versions.toml` (`coilCompose = "2.7.0"`, artefato `io.coil-kt:coil-compose`) e em `app/build.gradle.kts`, mas **nenhum arquivo do app o importa ainda**. As APIs de Coil citadas são as da linha 2.x. Este documento não traz medições: onde aparece uma conta, ela está marcada como conta.

## Índice

| # | Pergunta | Nível | Exemplo |
|---|---|---|---|
| 1 | `Painter`, `ImageBitmap` e `ImageVector`: o que é cada um? | Sênior | sem exemplo ainda |
| 2 | `ImageVector` × `painterResource`: o que acontece por baixo? | Sênior | sem exemplo ainda |
| 3 | Vetor ou bitmap: como decidir? | Sênior | sem exemplo ainda |
| 4 | `Icon` × `Image`, `tint` e `contentDescription` | Sênior | sem exemplo ainda |
| 5 | `ContentScale` e o tamanho do `Image` | Sênior | sem exemplo ainda (ver labs de blur) |
| 6 | Por que usar uma biblioteca para imagens remotas? | Sênior | sem exemplo ainda |
| 7 | `AsyncImage` × `rememberAsyncImagePainter` × `SubcomposeAsyncImage` | Sênior | sem exemplo ainda |
| 8 | Carregamento, erro e placeholder sem "pulo" de layout | Sênior | sem exemplo ainda |
| 9 | Imagens em `LazyColumn` | Sênior | sem exemplo ainda |
| 10 | Como dimensionar cache de memória e de disco? | Staff | sem exemplo ainda |
| 11 | Quanto de memória um bitmap ocupa? O caso de `res/drawable/` | Staff | sem exemplo ainda (`dog.jpg`, `sunset.jpg`) |
| 12 | `material-icons-extended` e o tamanho do app | Staff | sem exemplo ainda |
| 13 | Migrar de Coil 2 para Coil 3 | Staff | sem exemplo ainda |
| 14 | Como testar telas com imagens remotas? | Staff | sem exemplo ainda |
| 15 | O que monitorar em produção? | Staff | sem exemplo ainda |
| 16 | Code review: item de lista com foto | Staff | sem exemplo ainda |

---

### 1. [Sênior] No Compose existem `Painter`, `ImageBitmap` e `ImageVector`. O que é cada um e como se relacionam?

**Resposta curta:** `ImageBitmap` é uma grade de pixels já decodificada (ocupa memória proporcional a largura × altura). `ImageVector` é a **descrição** de um desenho vetorial (caminhos, grupos, cores), independente de resolução. `Painter` é a abstração de "algo que sabe se desenhar numa área": `Image` e `Icon` recebem um `Painter`, e existem painters para bitmap (`BitmapPainter`), vetor (`rememberVectorPainter`), cor (`ColorPainter`) e os das bibliotecas de carregamento.

**Explicação aprofundada:** `Image` tem sobrecargas que aceitam `ImageBitmap` e `ImageVector` diretamente, mas todas terminam num `Painter`. Um `Painter` informa um `intrinsicSize` (ou `Size.Unspecified`), que o layout usa quando você não fixa tamanho. Essa separação é o que permite trocar a origem da imagem (recurso, vetor em código, rede) sem mudar o composable que a exibe.

**Follow-ups prováveis:**
- *Dá para escrever um `Painter` próprio?* → sim: estenda `Painter` e implemente `intrinsicSize` e `DrawScope.onDraw()`. Útil para marcadores e placeholders desenhados.
- *E `Drawable` do Android?* → não é aceito direto; `painterResource` cobre bitmap e vetor XML. Para outros tipos há adaptadores em bibliotecas (por exemplo, o Accompanist Drawable Painter).

**O que diferencia uma resposta staff:** usar a abstração a favor do design system: componentes recebem `Painter` (ou um tipo próprio de "ícone"), não um `Int` de recurso nem uma URL.

🛠️ Exemplo: **sem exemplo no app ainda** (anotação em [`LoadImages.kt`][loadimages], Home → Images → Image loading). Sugestão: a mesma figura exibida a partir de um `ImageBitmap`, de um `ImageVector` e de um `Painter` próprio, lado a lado.

---

### 2. [Sênior] Qual a diferença entre usar um `ImageVector` em código (`Icons.Default.Add`) e `painterResource(R.drawable.ic_add)`?

**Resposta curta:** o resultado na tela é o mesmo tipo de desenho; muda **de onde vem** a descrição. `Icons.Default.Add` é código Kotlin que monta o `ImageVector` na primeira vez que é lido. `painterResource` de um vetor XML lê e interpreta o XML do recurso em tempo de execução, guarda o `ImageVector` num cache e o embrulha com `rememberVectorPainter`.

**Explicação aprofundada:** conferido no código-fonte do Compose 1.13 (`PainterResources.android.kt`): se o recurso termina em `.xml`, `painterResource` chama `loadVectorResource`, que consulta o `LocalImageVectorCache` com a chave `(theme, id)` antes de interpretar o XML; se não é XML, chama `ImageBitmap.imageResource(res, id)` e devolve um painter de bitmap. Consequências práticas:
- **Vetor em código:** não passa pelo sistema de recursos (sem qualificadores como `-night` ou `-ldrtl`, sem troca por tema via recurso); entra no arquivo DEX, e o R8 remove o que não é referenciado (se a minificação estiver ligada).
- **Vetor em XML:** aceita qualificadores de recurso, é compartilhado com Views e com o `AndroidManifest`, e as ferramentas de design exportam nesse formato.

O artigo que o autor salvou em [`ImageVectorVsPainterResource.kt`][imagevector] discute exatamente essa diferença "por baixo dos panos".

**Follow-ups prováveis:**
- *Existe `ImageVector.vectorResource(id)`?* → sim: carrega o XML e devolve o `ImageVector`, para quando você precisa do objeto e não de um `Painter`.
- *Animated vector drawable?* → há suporte experimental em `animatedVectorResource` + `rememberAnimatedVectorPainter`; para animações complexas, o comum é Lottie ou animação em código.

**O que diferencia uma resposta staff:** escolher **um** caminho para o repositório de ícones da empresa (XML gerado a partir da ferramenta de design, ou código gerado) e automatizar a importação, em vez de deixar cada time decidir.

🛠️ Exemplo: **sem exemplo no app ainda** (anotação em [`ImageVectorVsPainterResource.kt`][imagevector], Home → Images → ImageVector). Sugestão: o mesmo ícone via `Icons.Default.*`, via `painterResource` e via `ImageVector.Builder`, com troca de tema claro/escuro para mostrar quem reage a qualificadores de recurso.

---

### 3. [Sênior] Quando usar vetor e quando usar bitmap?

**Resposta curta:** vetor para ícones e ilustrações simples: um arquivo só serve para qualquer densidade e aceita `tint`. Bitmap (JPEG, PNG, WebP) para fotos e ilustrações com muito detalhe. Um vetor muito complexo é ruim nos dois sentidos: demora para ser interpretado e para ser desenhado.

**Explicação aprofundada:** o vetor é redesenhado a partir dos caminhos, e o custo cresce com o número e a complexidade deles; o bitmap é só copiado e escalado, mas custa memória (pergunta 11) e precisa de versões por densidade ou de escalonamento. Regra de bolso usada em times de plataforma: ícone de até algumas dezenas de dp e poucos caminhos → vetor; ilustração de tela inteira com centenas de caminhos e gradientes → teste, e considere WebP.

**Follow-ups prováveis:**
- *Qual formato de bitmap?* → WebP costuma ser menor que PNG e JPEG com qualidade equivalente e é suportado no `minSdk 24`. AVIF depende de nível de API mais alto; confira antes de adotar.
- *E SVG vindo do servidor?* → não é suportado nativamente; o Coil tem um decodificador em artefato separado (`coil-svg`).

**O que diferencia uma resposta staff:** medir em vez de opinar: tamanho no APK/AAB, tempo de primeiro desenho da tela e memória, com uma regra escrita para o time de design.

🛠️ Exemplo: **sem exemplo no app ainda**. Sugestão: uma ilustração nas duas versões (vetor e WebP) em três tamanhos, mostrando a nitidez e o tamanho de cada arquivo.

---

### 4. [Sênior] Qual a diferença entre `Icon` e `Image`? Quando `contentDescription` deve ser `null`?

**Resposta curta:** `Icon` (Material) é para glifos de uma cor: aplica `tint` (por padrão, `LocalContentColor`) e assume o tamanho padrão de ícone. `Image` é para conteúdo: respeita as cores originais e oferece `contentScale`, `alignment`, `alpha` e `colorFilter`. `contentDescription = null` é correto quando a imagem é **decorativa** ou quando o texto ao lado já diz a mesma coisa.

**Explicação aprofundada:** o parâmetro é obrigatório (sem valor padrão) justamente para forçar a decisão. Um ícone dentro de um botão com rótulo deve ser `null`, senão o leitor de tela fala a mesma informação duas vezes. Um `IconButton` só com ícone precisa de descrição, e ela deve dizer a **ação** ("Fechar"), não a figura ("X"). Texto de descrição vem de `stringResource`, para ser traduzido.

**Follow-ups prováveis:**
- *Posso colorir um `Image`?* → sim, com `colorFilter = ColorFilter.tint(cor)`.
- *Ícone multicolorido em `Icon`?* → use `tint = Color.Unspecified` para manter as cores originais.

**O que diferencia uma resposta staff:** tratar acessibilidade como contrato do componente (o `IconButton` do design system exige descrição no tipo) e ter lint ou teste que barre a falta.

🛠️ Exemplo: **sem exemplo no app ainda** nesta categoria. O lab de blur mostra a inconsistência típica: [`UniformBlur.kt`][uniform] usa `contentDescription = "Dog"` fixo no código, enquanto os outros exemplos usam `stringResource(R.string.dog_image)`. Sugestão: uma linha com ícone decorativo, um `IconButton` com descrição de ação e a leitura do TalkBack de cada um.

---

### 5. [Sênior] O que `ContentScale` faz, e por que ele às vezes "não funciona"?

**Resposta curta:** `ContentScale` decide como a imagem é encaixada **na área que o layout deu ao `Image`**: `Fit` (cabe inteira, pode sobrar espaço), `Crop` (preenche e corta o excesso), `FillBounds` (distorce), `FillWidth`/`FillHeight`, `Inside`, `None`. Ele só tem efeito visível quando a área do `Image` é diferente da proporção da imagem; sem um modifier de tamanho, o `Image` assume o tamanho intrínseco da figura (limitado pelo pai) e não há o que cortar.

**Explicação aprofundada:** os exemplos de blur do lab ([`UniformBlur.kt`][uniform] e irmãos) usam `contentScale = ContentScale.Crop` num `Image` cujo único modifier é o `blur`: sem `size`, `fillMaxSize` ou `aspectRatio`, o `Crop` praticamente não muda nada. O padrão correto é dar ao `Image` uma área (`Modifier.fillMaxWidth().aspectRatio(16f / 9f)`) e então escolher a escala. Para recortar em forma, `Modifier.clip(CircleShape)` depois do tamanho.

**Follow-ups prováveis:**
- *Qual escolher para avatar? E para banner?* → avatar: `Crop` + `clip(CircleShape)` com tamanho fixo. Banner: `Crop` + `aspectRatio`. Logotipo: `Fit`.
- *`alignment`?* → decide qual parte sobrevive ao corte (`Alignment.TopCenter` para rostos, por exemplo).

**O que diferencia uma resposta staff:** reservar a área **antes** de a imagem chegar (tamanho ou proporção fixos), o que também elimina o "pulo" de layout das imagens remotas (pergunta 8).

🛠️ Exemplo: **sem exemplo no app ainda** nesta categoria; os labs de blur usam `ContentScale.Crop` (Home → Laboratório → Google snippets). Sugestão: a mesma foto numa área 16:9 com cada `ContentScale`, e um controle para mudar o `alignment`.

---

### 6. [Sênior] Por que usar uma biblioteca como o Coil para imagens remotas, em vez de baixar e decodificar à mão?

**Resposta curta:** porque "mostrar uma imagem da rede" esconde vários problemas: baixar fora da thread principal, cancelar quando o item sai da tela, decodificar no tamanho da área (e não no tamanho original), guardar em cache de memória e de disco, evitar baixar a mesma URL duas vezes ao mesmo tempo, reaproveitar bitmaps e tratar erro. A biblioteca resolve tudo isso e se integra ao ciclo de vida da composição.

**Explicação aprofundada:** o Coil é escrito em Kotlin sobre coroutines. No Compose, o ponto de entrada é `AsyncImage(model = url, contentDescription = ...)`: quando o composable sai da composição, a requisição é cancelada. O pedido completo é um `ImageRequest` (`ImageRequest.Builder(context).data(url).crossfade(true).build()`), executado por um `ImageLoader`, que é dono dos caches e do cliente HTTP. Fazer à mão com `LaunchedEffect` + `BitmapFactory` funciona numa tela de demonstração e falha em lista, em rotação e em memória.

**Follow-ups prováveis:**
- *Coil ou Glide?* → os dois resolvem. Coil é o mais usado com Compose e é multiplataforma a partir da versão 3; Glide tem longa história com Views. Num app existente, pese o que já está no projeto: duas bibliotecas significam dois caches.
- *O projeto usa qual?* → declara Coil 2.7.0, ainda sem uso.

**O que diferencia uma resposta staff:** pensar no par cliente + servidor: URLs com largura pedida (CDN que redimensiona), formato moderno e cabeçalhos de cache corretos resolvem mais do que qualquer ajuste no app.

🛠️ Exemplo: **sem exemplo no app ainda** (anotação em [`LoadImages.kt`][loadimages]). Sugestão: uma grade de fotos remotas com `AsyncImage`, com um interruptor "sem biblioteca" que mostra o travamento e o consumo de memória da versão ingênua.

---

### 7. [Sênior] `AsyncImage`, `rememberAsyncImagePainter` e `SubcomposeAsyncImage`: quando usar cada um?

**Resposta curta:** `AsyncImage` é o padrão: resolve o tamanho do pedido a partir das restrições do layout e cobre a maioria dos casos. `rememberAsyncImagePainter` devolve um `Painter` para quando você **precisa** de um (por exemplo, para passar a outro componente ou observar o estado). `SubcomposeAsyncImage` permite desenhar composables diferentes para cada estado (carregando, erro, sucesso), ao custo de usar subcomposição.

**Explicação aprofundada:** a documentação do Coil recomenda `AsyncImage` e alerta sobre os outros dois: com `rememberAsyncImagePainter`, a biblioteca não conhece as restrições do layout do mesmo jeito, então o tamanho do pedido precisa de atenção (defina-o no `ImageRequest` quando necessário); e `SubcomposeAsyncImage` é mais lento, o que pesa em listas. Para um indicador de carregamento simples, os parâmetros `placeholder`, `error` e `fallback` do `AsyncImage` (que recebem `Painter`) bastam, sem subcomposição.

**Follow-ups prováveis:**
- *Como reagir ao resultado?* → `AsyncImage` tem `onLoading`, `onSuccess`, `onError` e `onState`; use-os para telemetria ou para trocar um estado, sem lógica pesada.
- *Preciso das cores da imagem (paleta)?* → faça o pedido pelo `ImageLoader` numa camada fora da UI e exponha o resultado como estado.

**O que diferencia uma resposta staff:** embrulhar a escolha num componente do design system (`RemoteImage`), para que placeholder, erro, animação e telemetria sejam iguais em todas as telas e a troca de biblioteca seja um arquivo só.

🛠️ Exemplo: **sem exemplo no app ainda**. Sugestão: os três lado a lado, com rede lenta simulada, e um contador de recomposições em cada um.

---

### 8. [Sênior] Como tratar carregamento e erro sem o layout "pular" quando a imagem chega?

**Resposta curta:** reservando a área antes: tamanho fixo ou `aspectRatio` no modifier do `AsyncImage`. O placeholder ocupa a mesma área e a imagem entra no lugar dele (com `crossfade`, se quiser). Sem área reservada, o composable mede zero (ou o tamanho do placeholder) e cresce quando a imagem chega, empurrando o conteúdo.

**Explicação aprofundada:** a proporção deve vir junto com os dados (largura e altura no JSON), não ser descoberta depois do download. Diferencie três situações: carregando (placeholder neutro), erro (figura de erro e, se fizer sentido, ação de tentar de novo) e dado ausente (`fallback`, quando o `model` é nulo). O projeto já tem um `placeholder.png` em `res/drawable/` que serviria para isso.

**Follow-ups prováveis:**
- *Placeholder desfocado ("blur-up")?* → o servidor manda uma miniatura minúscula ou um hash (BlurHash, ThumbHash) junto com os dados; ela aparece na hora e a imagem real entra por cima.
- *E o TalkBack durante o carregamento?* → a descrição não deve mudar entre os estados; o conteúdo é o mesmo, só ainda não chegou.

**O que diferencia uma resposta staff:** exigir a proporção no contrato da API e medir estabilidade de layout como requisito de qualidade da tela.

🛠️ Exemplo: **sem exemplo no app ainda**. Sugestão: dois cartões com a mesma imagem lenta, um com `aspectRatio` e outro sem, e um texto abaixo para evidenciar o salto.

---

### 9. [Sênior] Que cuidados tomar ao exibir imagens remotas numa `LazyColumn`?

**Resposta curta:** chave estável por item (`key = { it.id }`), área reservada para a imagem, `AsyncImage` em vez de `SubcomposeAsyncImage`, pedido no tamanho da célula (não no tamanho original) e nenhuma transformação pesada recriada a cada recomposição.

**Explicação aprofundada:** em listas, os itens entram e saem da composição o tempo todo. O cancelamento automático evita desperdício, e o cache de memória faz a imagem reaparecer na hora quando o usuário volta. O que derruba a rolagem costuma ser: decodificar imagens enormes para células pequenas, recriar o `ImageRequest` com parâmetros diferentes a cada recomposição (o que muda a chave de cache) e subcomposição por item. Se o `ImageRequest` é montado no composable, envolva-o em `remember(url)`.

**Follow-ups prováveis:**
- *Vale pré-carregar?* → sim, com moderação: `imageLoader.enqueue(request)` para os próximos itens, com o mesmo tamanho que a célula vai pedir (senão o cache não é aproveitado).
- *Como medir?* → Macrobenchmark de rolagem com `FrameTimingMetric` num aparelho de entrada, com rede simulada.

**O que diferencia uma resposta staff:** olhar o conjunto (tamanho pedido ao CDN, formato, cache, pré-carregamento) e ter um benchmark de rolagem no pipeline para a tela principal.

🛠️ Exemplo: **sem exemplo no app ainda**. Sugestão: lista de 500 itens com fotos remotas, com e sem chave e com e sem tamanho fixo.

---

### 10. [Staff] Como você dimensiona os caches de memória e de disco de imagens num app com milhões de usuários?

**Resposta curta:** com um único `ImageLoader` para o app inteiro, cache de memória como **fração** da memória disponível para o app (não um número fixo), cache de disco com teto em bytes ou percentual do armazenamento, e os dois ajustados por classe de aparelho. Depois, medindo taxa de acerto do cache e falhas por falta de memória, em vez de adivinhar.

**Explicação aprofundada:** no Coil 2, o `ImageLoader` é configurado uma vez (a `Application` implementa `ImageLoaderFactory`) com `memoryCache { MemoryCache.Builder(context).maxSizePercent(...).build() }` e `diskCache { DiskCache.Builder().directory(...).maxSizePercent(...).build() }`. Vários `ImageLoader` significam vários caches que não se enxergam: é o erro mais comum em app com muitos módulos. Pontos de projeto:
- O cache de memória guarda bitmaps **decodificados** (caros); o de disco guarda os bytes **baixados** (baratos, mas ocupam armazenamento do usuário).
- A chave do cache de memória inclui o tamanho e as transformações: pedir a mesma URL em dois tamanhos gera duas entradas.
- Reaja à pressão de memória (`onTrimMemory`): a biblioteca já faz isso quando registrada; não segure bitmaps por fora.
- Dado sensível (documento, foto privada) pode exigir desligar o cache de disco para aquele pedido (`diskCachePolicy`).

**Follow-ups prováveis:**
- *O cache de disco respeita os cabeçalhos HTTP?* → depende da configuração e da versão; confira o comportamento de `Cache-Control` da versão em uso antes de assumir.
- *Imagens que mudam mantendo a mesma URL?* → prefira URL versionada (com hash); invalidar cache no cliente é frágil.

**O que diferencia uma resposta staff:** definir o dono do `ImageLoader` (time de plataforma), proibir por lint a criação de outros, e acompanhar taxa de acerto, bytes baixados por sessão e falhas por falta de memória por classe de aparelho.

🛠️ Exemplo: **sem exemplo no app ainda**. Sugestão: uma tela de diagnóstico que mostra o tamanho atual e máximo do cache de memória e de disco e a origem de cada imagem carregada (memória, disco ou rede).

---

### 11. [Staff] Quanto de memória ocupa um bitmap? O que acontece com uma foto JPEG colocada em `res/drawable/`?

**Resposta curta:** a memória depende das **dimensões em pixels**, não do tamanho do arquivo: largura × altura × 4 bytes no formato padrão (`ARGB_8888`). E um bitmap em `res/drawable/` (sem qualificador de densidade) é tratado pelo Android como se fosse de densidade média (mdpi): numa tela mais densa, ele é **ampliado** na decodificação, o que multiplica a memória.

**Explicação aprofundada:** o projeto tem esse caso. `dog.jpg` (640 × 1137 px, 94 KB) e `sunset.jpg` (1628 × 1221 px, 157 KB) estão em `app/src/main/res/drawable/` e são carregados com `painterResource` nos labs de blur. A conta abaixo é **conta, não medição**:
- `dog.jpg` no tamanho original: 640 × 1137 × 4 ≈ 2,9 MB.
- Numa tela xxhdpi (fator 3 em relação a mdpi), pela regra de escalonamento de recursos: 1920 × 3411 × 4 ≈ 26 MB.
- `sunset.jpg` no mesmo aparelho: 4884 × 3663 × 4 ≈ 72 MB.

Para confirmar no aparelho, abra o exemplo e olhe o Memory Profiler do Android Studio (categoria de gráficos/bitmaps). A correção é simples: fotos que não devem ser escaladas por densidade vão em `res/drawable-nodpi/`; ou forneça versões por densidade; ou trate a foto como imagem "remota" e carregue-a com a biblioteca, que decodifica no tamanho da área.

**Follow-ups prováveis:**
- *`painterResource` reduz a imagem para o tamanho do composable?* → não. Para bitmap, ele chama `ImageBitmap.imageResource`, que entrega o bitmap do recurso; o `Image` só o escala ao desenhar. Quem decodifica no tamanho pedido é a biblioteca de carregamento.
- *`RGB_565` ajuda?* → usa metade da memória, sem transparência e com perda de qualidade de cor. Hoje é exceção.
- *Onde fica essa memória?* → desde o Android 8, os pixels ficam na memória nativa, não no heap Java; o erro por falta de memória muda de cara, mas continua existindo.

**O que diferencia uma resposta staff:** transformar isso em regra automática: lint que barra bitmaps grandes fora de `-nodpi`, limite de tamanho de recurso no pipeline e alerta de memória por tela.

🛠️ Exemplo: **sem exemplo no app ainda** nesta categoria; o caso real está em `res/drawable/dog.jpg` e `res/drawable/sunset.jpg`, usados em Home → Laboratório → Google snippets. Sugestão: a mesma foto carregada de `drawable/`, de `drawable-nodpi/` e via Coil, mostrando as dimensões do bitmap resultante em cada caso.

---

### 12. [Staff] O projeto depende de `material-icons-extended`. Qual o problema e o que você faria?

**Resposta curta:** é uma biblioteca com milhares de ícones, cada um como código Kotlin. Sem minificação, todos entram no app; com R8, só os usados ficam, mas a biblioteca ainda pesa no tempo de build. Além disso, a recomendação atual do Google é obter os ícones (Material Symbols) como vector drawables, não por essa biblioteca.

**Explicação aprofundada:** no projeto, `app/build.gradle.kts` declara `material.icons.core` e `material.icons.extended`, e o bloco de release só tem `proguardFiles(...)`: não há `isMinifyEnabled = true`. Ou seja, um build de release hoje carrega o conjunto completo de ícones. Vários exemplos usam `Icons.*` (menu flutuante, navigation drawer, bottom sheet). Alternativas, da mais simples à mais estrutural:
1. Ligar o R8 (`isMinifyEnabled = true`) no release.
2. Trocar os poucos ícones usados por vector drawables (XML) ou por `ImageVector` gerados, e remover a dependência `extended`.
3. Ter um módulo de ícones da empresa, gerado a partir da ferramenta de design.

**Follow-ups prováveis:**
- *Como provar o ganho?* → comparando o tamanho do APK/AAB antes e depois (APK Analyzer, relatório de tamanho no pipeline) e o tempo de build.
- *Ícone em código ou em XML?* → pergunta 2: XML ganha qualificadores de recurso e uso fora do Compose; código dispensa a interpretação do XML.

**O que diferencia uma resposta staff:** orçamento de tamanho do app verificado no pipeline, e a migração feita uma vez, no design system, em vez de tela por tela.

🛠️ Exemplo: **sem exemplo no app ainda** (anotação em [`ImageVectorVsPainterResource.kt`][imagevector]). Sugestão: o mesmo ícone vindo de `Icons.Extended`, de um vector drawable e de um `ImageVector` gerado, com o tamanho do APK de cada variante anotado no README.

---

### 13. [Staff] O projeto declara Coil 2.7.0. Como você conduziria a migração para o Coil 3?

**Resposta curta:** como uma migração de dependência central: primeiro isolar o uso atrás de um componente próprio, depois trocar. As mudanças principais do Coil 3 são: novas coordenadas (`io.coil-kt.coil3`), novos pacotes (`coil3.*`), suporte a Kotlin Multiplatform e a camada de rede em artefato separado (você escolhe OkHttp ou Ktor); sem o artefato de rede, URLs HTTP não carregam.

**Explicação aprofundada:** como o app ainda **não usa** o Coil, a migração aqui é trivial: basta trocar a versão antes de escrever o primeiro exemplo, e é o que eu recomendaria. Num produto com centenas de usos, o plano seria:
1. Criar o componente `RemoteImage` e a fábrica do `ImageLoader` no design system; migrar as telas para eles ainda na versão 2.
2. Trocar a dependência num único módulo e ajustar imports, a configuração do `ImageLoader` e os pontos que usam tipos do Android diretamente (a versão 3 tem um tipo de imagem próprio, por ser multiplataforma).
3. Decidir o que fazer com o cache de disco antigo (reaproveitar o diretório ou limpar) e com interceptadores e cabeçalhos de autenticação.
4. Validar com testes de captura de tela e lançar por etapas, olhando taxa de erro de carregamento e memória.

Antes de executar, leia o guia de migração oficial da versão que for adotar: os detalhes mudam entre versões menores.

**Follow-ups prováveis:**
- *Dá para ter as duas versões ao mesmo tempo?* → os pacotes são diferentes, então tecnicamente sim; mas são dois caches e dois clientes de rede. Só como etapa curta.
- *E se uma biblioteca de terceiros depender do Coil 2?* → é o caso em que a convivência dura mais; registre a pendência e acompanhe a atualização do fornecedor.

**O que diferencia uma resposta staff:** o trabalho de verdade é o passo 1. Com o uso isolado, trocar de versão (ou de biblioteca) deixa de ser um projeto.

🛠️ Exemplo: **sem exemplo no app ainda**; a versão está em `gradle/libs.versions.toml` (`coilCompose = "2.7.0"`). Sugestão: o primeiro exemplo de carregamento já escrito com um `RemoteImage` próprio, para a troca de versão tocar um arquivo só.

---

### 14. [Staff] Como você testa uma tela que carrega imagens da rede?

**Resposta curta:** sem rede. Em teste, o `ImageLoader` real é substituído por um falso que devolve imagens fixas na hora; assim o teste é rápido e determinístico, e a captura de tela não muda a cada execução.

**Explicação aprofundada:** três peças:
1. **Injeção:** o composable não cria `ImageLoader`; usa o do app (ou um fornecido por `CompositionLocal`). O teste registra o falso antes de compor.
2. **Falso:** o Coil tem um artefato de teste (`coil-test`, com `FakeImageLoaderEngine`) que intercepta os pedidos e devolve um `Drawable` ou uma cor por URL. Confira a API na versão em uso.
3. **Estados:** teste carregando, sucesso e erro separadamente. Para previews e testes de captura de tela, respeite `LocalInspectionMode` e mostre um placeholder em vez de tentar a rede.

O projeto roda testes de UI na JVM com Robolectric e tem o Compose Preview Screenshot Testing configurado (veja [`../previews/02_perguntas_e_respostas.md`](../previews/02_perguntas_e_respostas.md)); em ambos, uma imagem remota de verdade tornaria o teste lento e instável.

**Follow-ups prováveis:**
- *E o teste de ponta a ponta?* → servidor local (`MockWebServer`) entregando imagens pequenas, só nos fluxos críticos.
- *Como testar que o item reservou a área?* → asserção de tamanho no nó (`assertHeightIsEqualTo`) antes e depois de a imagem "chegar".

**O que diferencia uma resposta staff:** oferecer isso pronto (regra de teste que instala o `ImageLoader` falso), para que nenhum time precise descobrir sozinho.

🛠️ Exemplo: **sem exemplo no app ainda**. Sugestão: um teste Robolectric do futuro exemplo de `AsyncImage` com o carregador falso, cobrindo sucesso e erro.

---

### 15. [Staff] O que você monitora em produção sobre carregamento de imagens?

**Resposta curta:** taxa de erro de carregamento, tempo até a imagem aparecer, origem (memória, disco, rede), bytes baixados por sessão, memória e falhas por falta de memória, tudo segmentado por tela, tipo de rede e classe de aparelho.

**Explicação aprofundada:** o `ImageLoader` aceita um `EventListener` (por pedido ou global, via `eventListenerFactory`) com retornos de início, decodificação, sucesso, erro e cancelamento; o resultado informa a origem dos dados. Com isso dá para emitir métricas amostradas sem tocar nas telas. O que costuma revelar problemas: imagens muito maiores que a área onde aparecem (desperdício de dados e memória), taxa de acerto de cache baixa (chaves instáveis, pergunta 9) e erros concentrados num domínio ou formato.

**Follow-ups prováveis:**
- *Qual o alerta mais importante?* → taxa de erro por domínio de imagem e falhas por falta de memória por versão do app: são os que indicam regressão de lançamento.
- *Como reduzir o consumo de dados?* → o servidor redimensiona e escolhe o formato; o app pede a largura da área e respeita o modo de economia de dados.

**O que diferencia uma resposta staff:** ligar a métrica técnica a uma de produto (conversão na vitrine, tempo até a primeira tela útil) e a um dono, com meta acordada.

🛠️ Exemplo: **sem exemplo no app ainda**. Sugestão: um `EventListener` que escreve no Logcat a origem e o tempo de cada imagem do exemplo de lista.

---

### 16. [Staff] Code review: o que está errado?

```kotlin
@Composable
fun ProductRow(product: Product) {
  val loader = ImageLoader.Builder(LocalContext.current).build()
  Row {
    SubcomposeAsyncImage(
      model = ImageRequest.Builder(LocalContext.current)
        .data(product.imageUrl)
        .size(Size.ORIGINAL)
        .build(),
      imageLoader = loader,
      contentDescription = "imagem",
      loading = { CircularProgressIndicator() },
    )
    Column {
      Text(product.name)
      Icon(painterResource(R.drawable.ic_cart), contentDescription = "ícone de carrinho")
    }
  }
}
```

**Problemas:**
1. Um `ImageLoader` novo por item e por recomposição: cada um com seu próprio cache de memória e seus recursos de rede. Na prática, não há cache (pergunta 10).
2. `Size.ORIGINAL`: decodifica a imagem inteira para uma célula pequena; memória e tempo desperdiçados em cada item (pergunta 11).
3. `SubcomposeAsyncImage` numa linha de lista só para mostrar um indicador: subcomposição por item, quando `placeholder` resolveria (pergunta 7).
4. O `ImageRequest` é recriado a cada recomposição, sem `remember`.
5. Sem tamanho nem proporção: a linha muda de altura quando a imagem chega (pergunta 8).
6. Acessibilidade: `"imagem"` não descreve nada e está fixo no código; o ícone descreve a figura, não a ação, e nem é clicável (pergunta 4).
7. Falta o parâmetro `modifier`; e não há tratamento de erro.

**Versão corrigida:**

```kotlin
@Composable
fun ProductRow(
  product: Product,
  onAddToCart: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Row(modifier, verticalAlignment = Alignment.CenterVertically) {
    AsyncImage( // usa o ImageLoader único do app
      model = product.imageUrl,
      contentDescription = null, // decorativa: o nome está ao lado
      placeholder = painterResource(R.drawable.placeholder),
      error = painterResource(R.drawable.placeholder),
      contentScale = ContentScale.Crop,
      modifier = Modifier
        .size(72.dp)
        .clip(RoundedCornerShape(8.dp)),
    )
    Text(product.name, Modifier.weight(1f).padding(horizontal = 12.dp))
    IconButton(onClick = onAddToCart) {
      Icon(
        painter = painterResource(R.drawable.ic_cart),
        contentDescription = stringResource(R.string.add_to_cart),
      )
    }
  }
}
```

O tamanho fixo reserva a área e permite à biblioteca decodificar no tamanho da célula. O `ImageLoader` é configurado uma vez, na `Application`. 🛠️ Exemplo: **sem exemplo no app ainda**. Sugestão: as duas versões numa lista longa, com o Memory Profiler aberto.

---

**Pergunta-síntese para treinar em voz alta:** *"Você vai construir a vitrine de um marketplace com 30 milhões de usuários, muitos em aparelhos de entrada e rede móvel instável: uma grade de produtos com foto remota, selo vetorial de promoção e avatar do vendedor. Como você define o componente de imagem do design system, o tamanho pedido ao servidor, os caches de memória e de disco, os estados de carregamento e erro sem salto de layout, a acessibilidade, os testes sem rede, as métricas de produção e o plano para trocar de versão da biblioteca sem tocar nas telas?"*

[loadimages]: ../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/imageloading/presentation/component/LoadImages.kt
[imagevector]: ../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/imagevector/presentation/component/ImageVectorVsPainterResource.kt
[uniform]: ../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/googlesnippets/presentation/component/UniformBlur.kt
