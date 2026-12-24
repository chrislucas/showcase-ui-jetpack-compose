# Graphics

Formas, gradientes em malha e blur.

> No app: **Home → Graphics** → tópico → galeria de exemplos.
> Perguntas e respostas (sênior → staff): [`02_perguntas_e_respostas.md`](02_perguntas_e_respostas.md).
> Arquitetura do projeto e como adicionar um tópico: [`../../ARQUITETURA.md`](../../ARQUITETURA.md).

## Tópicos

| Tópico | Feature | Exemplos | Activities | Só anotações |
|---|---|---|---|---|
| [Shapes](#shapes) | `feature/shapes/` | 1 | 0 | 0 |
| [Mesh gradient](#mesh-gradient) | `feature/meshgradient/` | 1 | 1 | 1 |
| [Blur](#blur) | `feature/blur/` | 0 | 0 | 2 |

## Exemplos por tópico

### Shapes

Pasta: [`feature/shapes/`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/shapes/)

| Exemplo na galeria | Composable | Arquivo |
|---|---|---|
| Hexagon Shape | `HexagonShape` | [`ShapesInCompose.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/shapes/presentation/component/ShapesInCompose.kt) |

### Mesh gradient

Pasta: [`feature/meshgradient/`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/meshgradient/)

| Exemplo na galeria | Composable | Arquivo |
|---|---|---|
| Mesh Gradient Sample | `MeshGradientSampleComponent` | [`MeshGradients.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/meshgradient/presentation/component/MeshGradients.kt) |

| Activity (aberta por `ActivityDestination`) | Arquivo |
|---|---|
| `MeshGradientSampleActivity` | [`MeshGradientSampleActivity.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/meshgradient/presentation/screen/MeshGradientSampleActivity.kt) |

Só anotações (sem exemplo executável ainda): [`AnimatedAuroraMeshBackground.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/meshgradient/presentation/component/AnimatedAuroraMeshBackground.kt).

### Blur

Pasta: [`feature/blur/`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/blur/)

Só anotações (sem exemplo executável ainda): [`BlurUseCases.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/blur/presentation/component/BlurUseCases.kt), [`BlurringInCompose.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/blur/presentation/component/BlurringInCompose.kt).
