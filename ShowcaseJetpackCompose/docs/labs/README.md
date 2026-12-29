# Laboratório

Estudos livres: ideias e testes de coisas da documentação.

> No app: **Home → Laboratório** → tópico → galeria de exemplos.
> Perguntas e respostas (sênior → staff): [`02_perguntas_e_respostas.md`](02_perguntas_e_respostas.md).
> Arquitetura do projeto e como adicionar um tópico: [`../../ARQUITETURA.md`](../../ARQUITETURA.md).

## Tópicos

| Tópico | Feature | Exemplos | Activities | Só anotações |
|---|---|---|---|---|
| [Clock view](#clock-view) | `feature/labs/clockview/` | 2 | 3 | 0 |
| [Compose test cheatsheet](#compose-test-cheatsheet) | `feature/labs/composetestcheatsheet/` | 0 | 0 | 2 |
| [Google snippets](#google-snippets) | `feature/labs/googlesnippets/` | 9 | 4 | 2 |
| [Lifecycle aware](#lifecycle-aware) | `feature/labs/lifecycleaware/` | 5 | 1 | 0 |
| [Liquid backdrops](#liquid-backdrops) | `feature/labs/liquidbackdrops/` | 0 | 0 | 1 |
| [Neon indication](#neon-indication) | `feature/labs/neonindication/` | 1 | 0 | 0 |
| [Sonar indication](#sonar-indication) | `feature/labs/sonarindication/` | 2 | 0 | 0 |

## Exemplos por tópico

### Clock view

Pasta: [`feature/labs/clockview/`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/clockview/)

| Exemplo na galeria | Composable | Arquivo |
|---|---|---|
| Simple Clock | `SimpleClockComponent` | [`ClockComponent.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/clockview/presentation/component/ClockComponent.kt) |
| Life Cycle Aware Clock | `LifeCycleAwareClockComponent` | [`ClockComponent.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/clockview/presentation/component/ClockComponent.kt) |

| Activity (aberta por `ActivityDestination`) | Arquivo |
|---|---|
| `LifecycleAwareClockComponentActivity` | [`LifecycleAwareClockComponentActivity.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/clockview/presentation/screen/LifecycleAwareClockComponentActivity.kt) |
| `SimpleClockComponentActivity` | [`SimpleClockComponentActivity.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/clockview/presentation/screen/SimpleClockComponentActivity.kt) |
| `TranslucidTestActivity` | [`TranslucidTestActivity.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/clockview/presentation/screen/TranslucidTestActivity.kt) |

### Compose test cheatsheet

Pasta: [`feature/labs/composetestcheatsheet/`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/composetestcheatsheet/)

Só anotações (sem exemplo executável ainda): [`LoginForm.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/composetestcheatsheet/presentation/component/LoginForm.kt), [`SmartHomeScreen.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/composetestcheatsheet/presentation/component/SmartHomeScreen.kt).

### Google snippets

Pasta: [`feature/labs/googlesnippets/`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/googlesnippets/)

| Exemplo na galeria | Composable | Arquivo |
|---|---|---|
| Directional Motion Blur Image | `DirectionalMotionBlurImageComponent` | [`DirectionalMotionBlur.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/googlesnippets/presentation/component/DirectionalMotionBlur.kt) |
| Rounded Corner Shape Imagem | `RoundedCornerShapeImagemComponent` | [`ProgressiveBlurControlEdgeClipping.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/googlesnippets/presentation/component/ProgressiveBlurControlEdgeClipping.kt) |
| Rectangle Imagem | `RectangleImagemComponent` | [`ProgressiveBlurControlEdgeClipping.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/googlesnippets/presentation/component/ProgressiveBlurControlEdgeClipping.kt) |
| Unbounded Imagem | `UnboundedImagemComponent` | [`ProgressiveBlurControlEdgeClipping.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/googlesnippets/presentation/component/ProgressiveBlurControlEdgeClipping.kt) |
| Vertical Progressive Blur Image | `VerticalProgressiveBlurImageComponent` | [`ProgressiveBlurImageComponent.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/googlesnippets/presentation/component/ProgressiveBlurImageComponent.kt) |
| Horizontal Progressive Blur Image | `HorizontalProgressiveBlurImageComponent` | [`ProgressiveBlurImageComponent.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/googlesnippets/presentation/component/ProgressiveBlurImageComponent.kt) |
| Song List Top Bottom Blur | `SongListTopBottomBlurComponent` | [`SongListTopBottomBlurExample.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/googlesnippets/presentation/component/SongListTopBottomBlurExample.kt) |
| Uniform Blur Image | `UniformBlurImageComponent` | [`UniformBlur.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/googlesnippets/presentation/component/UniformBlur.kt) |
| Using Blur Scope | `UsingBlurScopeComponent` | [`UsingBlurScopeComponent.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/googlesnippets/presentation/component/UsingBlurScopeComponent.kt) |

| Activity (aberta por `ActivityDestination`) | Arquivo |
|---|---|
| `DirectionalMotionBlurImageActivity` | [`DirectionalMotionBlurImageActivity.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/googlesnippets/presentation/screen/DirectionalMotionBlurImageActivity.kt) |
| `GoogleSnippetsStudiesActivity` | [`GoogleSnippetsStudiesActivity.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/googlesnippets/presentation/screen/GoogleSnippetsStudiesActivity.kt) |
| `ProgressiveBlurImageComponentActivity` | [`ProgressiveBlurImageComponentActivity.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/googlesnippets/presentation/screen/ProgressiveBlurImageComponentActivity.kt) |
| `UniformBlurActivity` | [`UniformBlurActivity.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/googlesnippets/presentation/screen/UniformBlurActivity.kt) |

Só anotações (sem exemplo executável ainda): [`PolygonShapesAndMorphing.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/googlesnippets/presentation/component/PolygonShapesAndMorphing.kt), [`ProgressiveBlur.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/googlesnippets/presentation/component/ProgressiveBlur.kt).

### Lifecycle aware

Pasta: [`feature/labs/lifecycleaware/`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/lifecycleaware/) · Guia: [`lifecycleaware/GUIA.md`](lifecycleaware/GUIA.md)

| Exemplo na galeria | Composable | Arquivo |
|---|---|---|
| Lifecycle State Order | `LifecycleStateOrderSample` | [`LifecycleStateOrderSample.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/lifecycleaware/presentation/component/LifecycleStateOrderSample.kt) |
| Lifecycle Events | `LifecycleEventsSample` | [`LifecycleEventsSample.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/lifecycleaware/presentation/component/LifecycleEventsSample.kt) |
| Component Lifecycle Aware | `ComponentLifecycleAwareSample` | [`ComponentLifecycleAwareSample.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/lifecycleaware/presentation/component/ComponentLifecycleAwareSample.kt) |
| Original Vs Improved | `OriginalVsImprovedSample` | [`OriginalVsImprovedSample.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/lifecycleaware/presentation/component/OriginalVsImprovedSample.kt) |
| Collect Effect | `CollectEffectSample` | [`CollectEffectSample.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/lifecycleaware/presentation/component/CollectEffectSample.kt) |

| Activity (aberta por `ActivityDestination`) | Arquivo |
|---|---|
| `LocationMapActivity` | [`LocationMapActivity.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/lifecycleaware/presentation/screen/LocationMapActivity.kt) |

### Liquid backdrops

Pasta: [`feature/labs/liquidbackdrops/`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/liquidbackdrops/)

Só anotações (sem exemplo executável ainda): [`LiquidBackdrops.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/liquidbackdrops/presentation/component/LiquidBackdrops.kt).

### Neon indication

Pasta: [`feature/labs/neonindication/`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/neonindication/)

| Exemplo na galeria | Composable | Arquivo |
|---|---|---|
| Draw Modifier Node | `DrawModifierNodeSample` | [`NeonBorderIndication.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/neonindication/presentation/component/NeonBorderIndication.kt) |

### Sonar indication

Pasta: [`feature/labs/sonarindication/`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/sonarindication/)

| Exemplo na galeria | Composable | Arquivo |
|---|---|---|
| Multi Color Sonar | `MultiColorSonarScreen` | [`MultiColorSonarIndication.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/sonarindication/presentation/component/MultiColorSonarIndication.kt) |
| Sonar Button | `SonarButtonScreen` | [`SonarIndication.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/sonarindication/presentation/component/SonarIndication.kt) |
