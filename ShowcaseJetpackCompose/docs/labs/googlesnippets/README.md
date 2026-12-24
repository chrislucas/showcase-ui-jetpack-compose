# Google snippets

Pasta do código: [`feature/labs/googlesnippets/`](../../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/googlesnippets/)

## Objetivo

Reproduzir e anotar trechos da documentação e do repositório `android/snippets` do Google. Até aqui o lab cobre as APIs de **desfoque (blur)** do Compose: desfoque uniforme, direcional (raios diferentes em X e Y), progressivo (`BlurRadiusSpec`) e o tratamento das bordas (`BlurredEdgeTreatment`). Há anotações para dois assuntos ainda sem código: formas poligonais com morphing e a lista com desfoque no topo e na base.

O comentário de `GoogleSnippetsStudiesActivity` registra a intenção maior: replicar a tela de índice do projeto de snippets, trocando a navegação por enum pela Navigation 3.

## Como abrir

- **Home → Laboratório → Google snippets** → exemplo na galeria.
- Activities (na lista de Activities do tópico): "Directional Motion Blur Image", "Google Snippets Studies", "Progressive Blur Image" e "Uniform Blur".

## O que tem

| Exemplo na galeria | Composable | Arquivo |
|---|---|---|
| Directional Motion Blur Image | `DirectionalMotionBlurImageComponent` | [`DirectionalMotionBlur.kt`](../../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/googlesnippets/presentation/component/DirectionalMotionBlur.kt) |
| Rounded Corner Shape Imagem | `RoundedCornerShapeImagemComponent` | [`ProgressiveBlurControlEdgeClipping.kt`](../../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/googlesnippets/presentation/component/ProgressiveBlurControlEdgeClipping.kt) |
| Rectangle Imagem | `RectangleImagemComponent` | [`ProgressiveBlurControlEdgeClipping.kt`](../../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/googlesnippets/presentation/component/ProgressiveBlurControlEdgeClipping.kt) |
| Unbounded Imagem | `UnboundedImagemComponent` | [`ProgressiveBlurControlEdgeClipping.kt`](../../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/googlesnippets/presentation/component/ProgressiveBlurControlEdgeClipping.kt) |
| Vertical Progressive Blur Image | `VerticalProgressiveBlurImageComponent` | [`ProgressiveBlurImageComponent.kt`](../../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/googlesnippets/presentation/component/ProgressiveBlurImageComponent.kt) |
| Horizontal Progressive Blur Image | `HorizontalProgressiveBlurImageComponent` | [`ProgressiveBlurImageComponent.kt`](../../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/googlesnippets/presentation/component/ProgressiveBlurImageComponent.kt) |
| Song List Top Bottom Blur | `SongListTopBottomBlurComponent` | [`SongListTopBottomBlurExample.kt`](../../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/googlesnippets/presentation/component/SongListTopBottomBlurExample.kt) |
| Uniform Blur Image | `UniformBlurImageComponent` | [`UniformBlur.kt`](../../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/googlesnippets/presentation/component/UniformBlur.kt) |
| Using Blur Scope | `UsingBlurScopeComponent` | [`UsingBlurScopeComponent.kt`](../../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/googlesnippets/presentation/component/UsingBlurScopeComponent.kt) |

| Activity (aberta por `ActivityDestination`) | Arquivo |
|---|---|
| `DirectionalMotionBlurImageActivity` | [`DirectionalMotionBlurImageActivity.kt`](../../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/googlesnippets/presentation/screen/DirectionalMotionBlurImageActivity.kt) |
| `GoogleSnippetsStudiesActivity` | [`GoogleSnippetsStudiesActivity.kt`](../../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/googlesnippets/presentation/screen/GoogleSnippetsStudiesActivity.kt) |
| `ProgressiveBlurImageComponentActivity` | [`ProgressiveBlurImageComponentActivity.kt`](../../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/googlesnippets/presentation/screen/ProgressiveBlurImageComponentActivity.kt) |
| `UniformBlurActivity` | [`UniformBlurActivity.kt`](../../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/googlesnippets/presentation/screen/UniformBlurActivity.kt) |

Só anotações (sem exemplo executável ainda): [`PolygonShapesAndMorphing.kt`](../../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/googlesnippets/presentation/component/PolygonShapesAndMorphing.kt), [`ProgressiveBlur.kt`](../../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/googlesnippets/presentation/component/ProgressiveBlur.kt).

## O que observar

1. **Uniforme × direcional**: `blur(radius = 8.dp)` desfoca igual nos dois eixos; `blur(radiusX = 20.dp, radiusY = 5.dp)` "borra" mais na horizontal e dá sensação de movimento.
2. **Progressivo**: `BlurRadiusSpec.verticalGradient(0.dp, 6.dp)` mantém o topo nítido e desfoca em direção à base; `horizontalGradient` faz o mesmo da esquerda para a direita.
3. **Borda**: compare "Rectangle Imagem" (padrão: recorta no retângulo), "Rounded Corner Shape Imagem" (recorta na forma) e "Unbounded Imagem" (não recorta; a borda fica esfumada para fora).
4. **Versão do Android**: rode num aparelho abaixo do Android 12 e em outro acima. O `Modifier.blur` clássico é documentado como sem efeito antes do Android 12; o lab não trata esse caso (o projeto tem `minSdk` 24).
5. **Em teste na JVM**: os exemplos de blur progressivo compõem no Robolectric em modo gráfico legado, mas falham com `@GraphicsMode(NATIVE)` (`NoClassDefFoundError` em `LinearBlurPasses`). Ver pergunta 17.

## Pendências e ideias

- `SongListTopBottomBlurComponent` tem o corpo vazio e `UsingBlurScopeComponent` chama `Modifier.blur { }` com o bloco vazio: os dois estão no catálogo e abrem uma tela sem o efeito.
- `GoogleSnippetsStudiesActivity` ainda mostra o "Hello Android!" do modelo do Android Studio.
- `RoundedCornerShapeImagemComponent` é idêntico a `VerticalProgressiveBlurImageComponent`; o comentário de `HorizontalProgressiveBlurImageComponent` foi copiado do vertical (fala em `verticalGradient` e "topo").
- `UniformBlurImageComponent` usa `contentDescription = "Dog"` fixo; os outros usam `stringResource`.
- `PolygonShapesAndMorphing.kt` e `ProgressiveBlur.kt` só têm o link do anúncio da versão.
- Ideias: implementar a lista com desfoque no topo e na base; explorar `BlurScope` e as outras fábricas citadas no comentário (`linearGradient`, `radialGradient`, `uniform`, `shader`); um controle deslizante para o raio; um plano B visual para aparelhos sem suporte.

## Perguntas relacionadas

[`../02_perguntas_e_respostas.md`](../02_perguntas_e_respostas.md): perguntas **13 a 19**.
