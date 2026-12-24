# State

remember, rememberSerializable, derivedStateOf e o sistema de snapshots.

> No app: **Home → State** → tópico → galeria de exemplos.
> Perguntas e respostas (sênior → staff): [`02_perguntas_e_respostas.md`](02_perguntas_e_respostas.md).
> Arquitetura do projeto e como adicionar um tópico: [`../../ARQUITETURA.md`](../../ARQUITETURA.md).

## Tópicos

| Tópico | Feature | Exemplos | Activities | Só anotações |
|---|---|---|---|---|
| [Remember](#remember) | `feature/remember/` | 1 | 0 | 0 |
| [rememberSerializable](#rememberserializable) | `feature/rememberserializable/` | 4 | 0 | 1 |
| [derivedStateOf](#derivedstateof) | `feature/derivedstate/` | 1 | 0 | 0 |
| [Snapshot](#snapshot) | `feature/snapshot/` | 1 | 0 | 3 |

## Exemplos por tópico

### Remember

Pasta: [`feature/remember/`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/remember/)

| Exemplo na galeria | Composable | Arquivo |
|---|---|---|
| Remember Profile | `RememberProfileScreen` | [`RememberComponent.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/remember/presentation/component/RememberComponent.kt) |

### rememberSerializable

Pasta: [`feature/rememberserializable/`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/rememberserializable/)

| Exemplo na galeria | Composable | Arquivo |
|---|---|---|
| Remember Serializable Profile | `RememberSerializableProfileScreen` | [`RememberSerializableComponent.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/rememberserializable/presentation/component/RememberSerializableComponent.kt) |
| Profile | `ProfileScreen` | [`ProfileScreen.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/rememberserializable/presentation/screen/ProfileScreen.kt) |
| Simple Profile View Model | `SimpleProfileViewModelScreen` | [`SimplifyUiStateProfileScreen.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/rememberserializable/presentation/screen/SimplifyUiStateProfileScreen.kt) |
| Simple Profile View Model Saver | `SimpleProfileViewModelSaverScreen` | [`SimplifyUiStateProfileScreen.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/rememberserializable/presentation/screen/SimplifyUiStateProfileScreen.kt) |

Só anotações (sem exemplo executável ainda): [`RememberSerializable.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/rememberserializable/presentation/component/RememberSerializable.kt).

### derivedStateOf

Pasta: [`feature/derivedstate/`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/derivedstate/)

| Exemplo na galeria | Composable | Arquivo |
|---|---|---|
| State Conditioned | `StateConditionedComponent` | [`StateConditionedComponent.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/derivedstate/presentation/component/StateConditionedComponent.kt) |

### Snapshot

Pasta: [`feature/snapshot/`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/snapshot/)

| Exemplo na galeria | Composable | Arquivo |
|---|---|---|
| Cart Component | `CartComponentPreview` | [`SnapshotStateMap.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/snapshot/presentation/component/SnapshotStateMap.kt) |

Só anotações (sem exemplo executável ainda): [`ImproveAppPerformance.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/snapshot/presentation/component/ImproveAppPerformance.kt), [`SnapshotStateList.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/snapshot/presentation/component/SnapshotStateList.kt), [`SnapshotSystem.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/snapshot/presentation/component/SnapshotSystem.kt).

## Notas de estudo desta categoria

- [`derivate_state_jetpack_compose.md`](derivate_state_jetpack_compose.md)
- [`exemplo_view_model_com_state_flow_e_share_in.md`](exemplo_view_model_com_state_flow_e_share_in.md)
- [`mvvm_vs_mvi`](mvvm_vs_mvi)
- [`performance`](performance)
- [`remember_serializable_differences.md`](remember_serializable_differences.md)
- [`stability`](stability)
