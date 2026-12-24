# Clock view

Pasta do código: [`feature/labs/clockview/`](../../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/clockview/)

## Objetivo

Observar, com um relógio que emite a hora a cada segundo, **quando a coleta de um `StateFlow` começa e para** conforme o ciclo de vida da tela. O lab compara duas formas de coletar o mesmo fluxo de um `ViewModel`:

- `collectAsStateWithLifecycle(minActiveState = Lifecycle.State.RESUMED)`, em `SimpleClockComponent`;
- um componente próprio, `ComponentLifecycleAware` (`repeatOnLifecycle` dentro de um `LaunchedEffect`), em `LifeCycleAwareClockComponent`. O comentário do código diz que é "só um teste" e que o ideal é a primeira forma.

O botão "Click" abre uma Activity translúcida por cima, para ver a tela de trás cair de `RESUMED` para `STARTED` sem passar por `onStop`.

## Como abrir

- **Home → Laboratório → Clock view** → "Simple Clock" ou "Life Cycle Aware Clock".
- Activities (na lista de Activities do tópico): "Lifecycle Aware Clock", "Simple Clock" e "Translucid Test".

## O que tem

| Exemplo na galeria | Composable | Arquivo |
|---|---|---|
| Simple Clock | `SimpleClockComponent` | [`ClockComponent.kt`](../../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/clockview/presentation/component/ClockComponent.kt) |
| Life Cycle Aware Clock | `LifeCycleAwareClockComponent` | [`ClockComponent.kt`](../../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/clockview/presentation/component/ClockComponent.kt) |

| Activity (aberta por `ActivityDestination`) | Arquivo |
|---|---|
| `LifecycleAwareClockComponentActivity` | [`LifecycleAwareClockComponentActivity.kt`](../../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/clockview/presentation/screen/LifecycleAwareClockComponentActivity.kt) |
| `SimpleClockComponentActivity` | [`SimpleClockComponentActivity.kt`](../../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/clockview/presentation/screen/SimpleClockComponentActivity.kt) |
| `TranslucidTestActivity` | [`TranslucidTestActivity.kt`](../../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/clockview/presentation/screen/TranslucidTestActivity.kt) |

Estado e regra: [`ClockViewModel.kt`](../../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/clockview/presentation/viewmodel/ClockViewModel.kt) (`flow { … }.stateIn(viewModelScope, WhileSubscribed(5000), …)`).

## O que observar

1. **O texto mostra o estado do ciclo de vida** (`currentStateAsState()`), ao lado da hora. Abra a Activity translúcida e veja o que acontece com a tela de trás.
2. **"Simple Clock" congela atrás da Activity translúcida**: a coleta exige `RESUMED`, e a tela de trás fica em `STARTED` (recebeu `onPause`, não `onStop`). Ela continua visível, mas com a hora parada.
3. **"Life Cycle Aware Clock" continua andando** na mesma situação: o padrão de `ComponentLifecycleAware` é `STARTED`.
4. **`WhileSubscribed(5000)`**: sem nenhum coletor, o laço do relógio só para depois de 5 s. Uma rotação de tela reconecta antes disso e o fluxo não reinicia.
5. **Ao voltar, a hora "salta"** para o valor atual: o `StateFlow` guardou o último valor e o fluxo de origem recomeça emitindo na hora.

## Pendências e ideias

- O comentário de `SimpleClockComponent` afirma que tela dividida e "diálogo do sistema" derrubam a tela para `STARTED`. Isso não vale em todos os casos (ver pergunta 4): vale conferir em aparelho com Android 10 ou superior.
- `UiClock` está declarado em `presentation/component/ClockComponent.kt` e é importado pelo `ViewModel`: a dependência está invertida. Mover para `presentation/viewmodel/` (ou um pacote de estado).
- O `ViewModel` chama `LocalTime.now()` direto e usa `delay(1000)` fixo: não dá para testar com tempo controlado e o relógio acumula atraso. Injetar uma fonte de tempo.
- O KDoc de `LifeCycleAwareClockComponent` aponta para `docs/exemplo_view_model_com_state_flow_e_share_in.md`; o arquivo agora está em `docs/state/`.
- `ComponentLifecycleAware` (em `core/common`) captura `onStateActive` e `minActiveState` da primeira composição (ver pergunta 5).
- Ideias: um seletor de `minActiveState` na própria tela; um exemplo com `derivedStateOf` mostrando só `HH:mm`; um teste do `ViewModel` com `runTest`.

## Perguntas relacionadas

[`../02_perguntas_e_respostas.md`](../02_perguntas_e_respostas.md): perguntas **1 a 7** (e a 11, sobre sincronização de testes com o relógio).
