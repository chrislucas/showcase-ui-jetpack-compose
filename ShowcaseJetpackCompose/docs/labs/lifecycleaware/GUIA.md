# Guia: componentes lifecycle-aware no Compose

> O que tem no lab e como abrir: [`README.md`](README.md).
> ✅ marca o que foi conferido, por teste do lab ou no emulador (API 33). O resto vem da documentação e do código do `lifecycle` 2.11.1.

## 1. O que é

Um componente lifecycle-aware **observa o ciclo de vida de quem o hospeda** e liga ou desliga o próprio trabalho. A tela não precisa lembrar de chamar `start()` e `stop()`.

| Peça | Papel |
|---|---|
| `LifecycleOwner` | Quem tem ciclo de vida: Activity, Fragment, entrada de navegação |
| `Lifecycle.State` | Onde ele está (`STARTED`) |
| `Lifecycle.Event` | A passagem entre estados (`ON_START`) |
| `LocalLifecycleOwner` | O dono mais próximo na árvore do Compose |

**Composição e ciclo de vida são coisas diferentes.** Com o app em segundo plano, a tela continua composta. Um `LaunchedEffect(Unit)` só para quando sai da composição; por isso, continua trabalhando com a tela escondida ✅ (`tickSample_onlyTheAwareCounterStops`).

### Que problemas isso resolve

- GPS, sensores e consultas ligados com a tela escondida (bateria).
- Navegar ou mostrar mensagem com a tela parada.
- `start()` sem `stop()` em algum dos caminhos de saída.

## 2. A ordem de `Lifecycle.State`

O comentário de `core/common` lista a ordem **no tempo**. A ordem de **comparação**, usada por `isAtLeast`, é outra ✅ (`stateOrder_destroyedIsTheLowest`):

```
DESTROYED < INITIALIZED < CREATED < STARTED < RESUMED
```

`DESTROYED` é o menor. Assim, `isAtLeast(CREATED)` é falso depois da destruição.

```
INITIALIZED ─ON_CREATE→ CREATED ─ON_START→ STARTED ─ON_RESUME→ RESUMED
DESTROYED  ←ON_DESTROY─ CREATED ←─ON_STOP─ STARTED ←─ON_PAUSE─ RESUMED
```

`ON_STOP` leva a **CREATED**, e não a um estado "STOPPED": os estados são os degraus, e os eventos, os passos entre eles.

### Um caso de uso para cada estado

Todos estão em "Location Map":

| Estado | Situação | Caso de uso no lab | Onde |
|---|---|---|---|
| `INITIALIZED` | O objeto existe, `onCreate` não rodou | Registrar o pedido de permissão | `LocationMapActivity` |
| `CREATED` | Criada, mas invisível | Manter o `MapView` vivo, sem desenhar | `ForwardLifecycleEffect` |
| `STARTED` | Visível, talvez sem foco | Receber posições do `LocationManager` | `LocationMapScreen` |
| `RESUMED` | Em primeiro plano | Animar a câmera até a posição | `MapLibreLifecycleMap`, `GoogleLifecycleMap` |
| `DESTROYED` | Fim | `MapView.onDestroy()` | `LifecycleForwarder` |

`INITIALIZED` e `DESTROYED` **não servem como `minActiveState`**: `repeatOnLifecycle(INITIALIZED)` lança exceção, e com `DESTROYED` o bloco nunca roda.

**`STARTED` ou `RESUMED`?** Comece por `STARTED`. Use `RESUMED` só para o que não faz sentido com outra janela por cima. O diálogo de permissão mostra a diferença: ele leva a tela a `STARTED`, e o mapa recebe `ON_PAUSE` sem `ON_STOP` ✅.

## 3. Qual ferramenta usar

| Preciso de… | Use |
|---|---|
| Mostrar um `StateFlow` na tela | `collectAsStateWithLifecycle` |
| Tratar evento único (navegar, snackbar) | `CollectEffect` |
| Rodar código suspenso enquanto a tela está ativa | `ComponentLifecycleAware` |
| Par ligar/desligar sem corrotina | `LifecycleStartEffect`, `LifecycleResumeEffect` |
| Reagir a um evento isolado (analytics) | `LifecycleEventEffect` |
| Mostrar o estado atual | `lifecycle.currentStateAsState()` |
| Limitar o ciclo de vida de um pedaço da tela | `rememberLifecycleOwner(maxLifecycle = …)` |
| Trabalho que continua com a tela fechada | **Nenhum destes**: `ViewModel`, WorkManager ou foreground service |

## 4. Como usar `ComponentLifecycleAware`

```kotlin
ComponentLifecycleAware(
    minActiveState = Lifecycle.State.STARTED,
    onStateActive = { viewModel.trackLocation() }, // suspende enquanto a localização está ligada
)
```

1. O bloco **começa do zero** a cada volta ao estado mínimo. Ele não é retomado de onde parou ✅.
2. Parar é **cancelar**. A limpeza vai em `finally` ou no `awaitClose` de um `callbackFlow`.
3. Um bloco que termina só roda de novo no próximo ciclo.

### O exemplo com `LocationManager`

`LocationManagerRepository` não conhece `Lifecycle`. Ele só garante que coletar liga e cancelar desliga:

```kotlin
callbackFlow {
    LocationManagerCompat.requestLocationUpdates(locationManager, provider, request, listener, looper)
    awaitClose { LocationManagerCompat.removeUpdates(locationManager, listener) }
}
```

A tela decide **quando**, com o componente. Em CREATED, o registro some de `adb shell dumpsys location` ✅.

Três cuidados que o exemplo mostra:

- **Não colete em `viewModelScope`.** O `ViewModel` vive mais que a tela visível, e o GPS continuaria ligado.
- **O `if (hasPermission)` é necessário.** O componente não tem chave, e o diálogo de permissão só leva a tela a `STARTED`. Sem o `if`, o bloco não reiniciaria ao receber a permissão.
- **A limpeza por corrotina chega um pouco depois do evento.** No emulador, "LocationManager desligado" apareceu cerca de 20 ms depois do `ON_STOP` ✅. Se a ordem importa, use `LifecycleStartEffect`, que é síncrono.

## 5. Como usar `CollectEffect`

```kotlin
// ViewModel
private val _effects = Channel<LocationMapEffect>(Channel.BUFFERED)
val effects = _effects.receiveAsFlow()

// Tela
CollectEffect(viewModel.effects) { effect ->
    when (effect) {
        LocationMapEffect.LocationUnavailable -> snackbarHostState.showSnackbar("…")
    }
}
```

- **`Channel` ou `SharedFlow`?** Sem coletor, o `Channel` guarda o efeito e o `SharedFlow` sem replay o descarta ✅ (`collectEffectSample_channelDeliversLater_sharedFlowLoses`).
- **Um coletor por `Channel`.** Com dois, cada efeito vai para só um deles.
- **Guarde o `Flow` numa `val`.** Com `get() = _effects.receiveAsFlow()`, cada leitura cria outro `Flow`, a chave muda e a coleta reinicia a cada recomposição.
- **`onEffect` suspende a fila.** Enquanto `showSnackbar` está aberto, o próximo efeito espera.

## 6. Como melhorar os dois

O código completo está em [`ImprovedLifecycleEffects.kt`](../../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/lifecycleaware/presentation/component/ImprovedLifecycleEffects.kt). Cada defeito tem um teste em `LifecycleEffectsTest`.

### `ComponentLifecycleAware`

| Defeito | Sintoma | Correção |
|---|---|---|
| `onStateActive` capturada na primeira composição | Ao voltar à tela, roda a lambda antiga ✅ | `rememberUpdatedState` |
| `minActiveState` não é chave | Trocar o estado mínimo não tem efeito ✅ | Incluí-lo nas chaves |
| Não há como reiniciar por dado | Mudar o id não recarrega | Parâmetro `key` ✅ |
| Aceita `INITIALIZED` e `DESTROYED` | Exceção tardia, ou nada acontece | `require` na entrada ✅ |
| Recebe `content` | Parece um contêiner, mas é um efeito | Remover o parâmetro |

```kotlin
@Composable
fun LifecycleAwareEffect(
    key: Any? = Unit,
    minActiveState: Lifecycle.State = Lifecycle.State.STARTED,
    block: suspend CoroutineScope.() -> Unit,
) {
    requireActiveState(minActiveState)
    val lifecycleOwner = LocalLifecycleOwner.current
    val currentBlock by rememberUpdatedState(block)
    LaunchedEffect(key, lifecycleOwner, minActiveState) {
        lifecycleOwner.lifecycle.repeatOnLifecycle(minActiveState) { currentBlock() }
    }
}
```

**Limite:** uma lambda nova não reinicia um bloco que já está rodando. Se a mudança precisa valer na hora, passe o valor em `key`.

### `CollectEffect`

Ele já acerta em `rememberUpdatedState` e nas chaves. Faltam duas coisas:

| Defeito | Sintoma | Correção |
|---|---|---|
| `STARTED` fixo | Não dá para exigir `RESUMED` | Parâmetro `minActiveState` |
| Coleta no dispatcher do Compose, que agenda a retomada | Efeito enviado logo antes do `ON_STOP` se perde ✅ | `withContext(Dispatchers.Main.immediate)` |

O segundo é sutil. O `Channel` entrega o item, a retomada fica agendada, o `ON_STOP` cancela a coleta e o item some. O teste `effectSentRightBeforeStop_isLostByOriginal_andHandledByImproved` reproduz a perda.

**Isso reduz a perda, mas não a elimina.** Um envio fora da main thread ainda pode cair na janela. Um efeito que não pode se perder (pagamento concluído) deve ser **estado**, marcado como consumido.

### Levar para `core/common`

O lab não altera os originais. `ComponentLifecycleAware` é usado por `ClockComponent.kt` e `StateConditionedComponent.kt`; `CollectEffect`, fora deste lab, por ninguém. Um caminho seguro:

1. Corrija os originais mantendo a assinatura: `rememberUpdatedState`, `minActiveState` nas chaves e `Main.immediate`.
2. Acrescente `key` e `minActiveState` com valor padrão: quem já usa não muda.
3. Rode `./gradlew :app:testDebugUnitTest`. Os testes que comparam original e melhorado vão falhar nas linhas do original. É o esperado: atualize-os.

## 7. Objetos com ciclo de vida próprio: MapLibre e Google Maps

Um `MapView` tem os próprios `onCreate`, `onStart`, `onDestroy`. O `AndroidView` não os chama. `ForwardLifecycleEffect` repassa os eventos e serve para os dois SDKs:

```kotlin
ForwardLifecycleEffect(target = mapView) { event -> mapView.forward(event) }
```

O caso difícil é o mapa **sair da tela com a Activity ativa**: não chega evento nenhum. `LifecycleForwarder.release()` desce os degraus que faltam (`ON_PAUSE`, `ON_STOP`, `ON_DESTROY`), uma vez só ✅. Os defeitos de não fazer isso estão em [`docs/maps`](../../maps/02_perguntas_e_respostas.md), pergunta 3.

| | MapLibre | Google Maps |
|---|---|---|
| Chave de API | Não precisa | `google.maps.key` no `local.properties` |
| Precisa do Google Play Services | Não | Sim |
| Pronto para Compose | — | `maps-compose` já cuida do ciclo de vida |

Em produção, com Google Maps, prefira `maps-compose`. O lab usa o `MapView` porque o repasse é o assunto. Restrinja a chave no Google Cloud ao pacote e ao SHA-1 do app: qualquer chave no APK pode ser extraída.

## 8. Roteiro no aparelho

1. Abra "Location Map" e filtre o Logcat por `LifecycleAwareLab`.
2. Toque em "Permitir localização": o mapa recebe `ON_PAUSE`, sem `ON_STOP`.
3. Escolha STARTED: a localização continua, e a câmera para de seguir. Escolha CREATED: a localização desliga.
4. Vá para a tela inicial e volte: o mesmo caminho, agora com o ciclo de vida real.
5. Toque em "Remover mapa": `DESTROYED` só para o mapa.
6. Saia com "voltar": o `DESTROYED` da Activity aparece no Logcat.

No emulador, envie posições com `adb emu geo fix <longitude> <latitude>`.

## 9. Erros comuns

- Ler `lifecycle.currentState` na composição: não é observável. Use `currentStateAsState()`.
- Dois `collect` seguidos no mesmo bloco: o segundo nunca começa. Use um `launch` para cada.
- Coletar com `RESUMED` "por garantia": a tela congela atrás de uma janela translúcida (lab Clock view).
- Usar estes componentes para salvar dados: o trabalho é cancelado ao sair da tela.
- Pedir localização com qualidade padrão: com `BALANCED`, o provedor `fused` do emulador não entregou nenhuma posição ✅.

## Referências

- [Lifecycle em Compose](https://developer.android.com/topic/libraries/architecture/compose)
- [Componentes lifecycle-aware](https://developer.android.com/topic/libraries/architecture/lifecycle)
- [Efeitos colaterais no Compose](https://developer.android.com/develop/ui/compose/side-effects)
- [Eventos de UI](https://developer.android.com/topic/architecture/ui-layer/events)
