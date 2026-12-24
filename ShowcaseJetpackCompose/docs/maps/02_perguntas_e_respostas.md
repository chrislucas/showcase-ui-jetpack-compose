# Maps — Perguntas e respostas (sênior → staff)

> Leia o [`README.md`](README.md) da categoria antes: ele lista cada exemplo e o arquivo. Pratique no app (**Home → Maps → MapLibre**): cada pergunta indica o exemplo que a demonstra.
> Etiquetas: **[Sênior]** domínio da API e das armadilhas · **[Staff]** design, escala (milhões de usuários), migração, observabilidade, influência na organização.
> Versões do projeto: MapLibre Android 13.7.1, Compose BOM 2026.11 (Compose 1.13), Kotlin 2.4, Lifecycle 2.11, minSdk 24. Quando a resposta diz "na 13.7.1", o comportamento foi conferido no bytecode do AAR dessa versão: é detalhe interno e pode mudar. Este documento não traz medições: onde um número seria necessário, a resposta diz como medir.

## Índice

| # | Pergunta | Nível | Exemplo |
|---|---|---|---|
| 1 | Como o `AndroidView` hospeda um `MapView` e por que o `remember`? | Sênior | `SimpleMapLibreViewActivity` |
| 2 | Como encaminhar o ciclo de vida para o `MapView`? | Sênior | `MapLibreWithViewModelScreen` |
| 3 | `onDestroy()` no observador **e** no `onDispose`: o que pode dar errado? | Staff | `MapLibreWithViewModelScreen` |
| 4 | Por que `getMapAsync` não pode ficar no corpo do composable? | Sênior | `SimpleMapLibreScreen` |
| 5 | Como transformar os callbacks do mapa em corrotinas? | Sênior | `MapLibreWithListSaverScreen` |
| 6 | Como funciona o `listSaver` da câmera? | Sênior | `MapLibreWithListSaverScreen` |
| 7 | `rememberSaveable` + `listSaver` ou `ViewModel` + `SavedStateHandle`? | Staff | as duas telas de câmera |
| 8 | Em que momento gravar a posição da câmera? | Sênior | `MapLibreWithViewModelScreen` |
| 9 | O que se perde na restauração e como evoluir o formato salvo? | Staff | `MapCameraStateSaver` |
| 10 | Como carregar o estilo de um JSON em `assets`? | Sênior | `readMapLibreStyle` |
| 11 | O aviso "mapa indisponível" aparece quando a rede falha? | Staff | `MapLibreLoadFromJsonScreen` |
| 12 | Mover o mapa ou abrir o menu recompõe a tela? | Sênior | `MapLibreWithListSaverScreen` |
| 13 | Por que o mapa aparece com margens grandes demais? | Sênior | `MapLibreWithListSaverScreen` |
| 14 | Como pedir permissão e mostrar a localização do usuário? | Sênior | sem exemplo no app ainda |
| 15 | O que o AAR do mapa acrescenta ao manifesto? | Staff | `AndroidManifest.xml` |
| 16 | Como testar uma tela com mapa se o Robolectric não carrega a biblioteca nativa? | Staff | `MapUnavailableNotice` |
| 17 | Onde inicializar o SDK e como isolá-lo do resto do app? | Staff | `CustomApplication` |
| 18 | Code review: tela de mapa | Staff | `SimpleMapLibreScreen` |

---

### 1. [Sênior] Como o `AndroidView` hospeda um `MapView` e por que a instância fica em `remember`?

**Resposta curta:** `AndroidView` insere uma `View` clássica na árvore do Compose. O bloco `factory` roda uma vez, quando o nó é criado, e `update` roda depois da criação e sempre que um estado lido dentro dele muda. O exemplo cria o `MapView` fora do `factory` porque outros efeitos (ciclo de vida, `getMapAsync`) precisam da mesma referência, e o `remember` garante que ela não mude a cada recomposição.

**Explicação aprofundada:** nas quatro Activities do tópico, o código é `val mapView = remember { MapView(context) }`, passado à tela, que faz `AndroidView(factory = { mapView })`. Sem `remember`, cada recomposição daquele ponto criaria outro `MapView`: o `AndroidView` continuaria exibindo o primeiro (o `factory` não roda de novo), enquanto os efeitos com chave `mapView` passariam a falar com o novo. O resultado é um mapa na tela que ninguém controla e outro controlado que ninguém vê.

`remember` não atravessa a recriação da `Activity`. Isso é o desejado: a `View` guarda o `Context` da `Activity` e tem de morrer com ela. O que atravessa a rotação é o **estado** da câmera, não a `View`.

**Follow-ups prováveis:**
- *Posso guardar o `MapView` no `ViewModel` para não recarregá-lo na rotação?* → não. O `ViewModel` sobrevive à `Activity`; a `View` seguraria a `Activity` antiga, o que é um vazamento.
- *Para que servem `onRelease` e `onReset`?* → `onRelease` avisa que a `View` saiu definitivamente da composição. `onReset`, quando fornecido, permite reaproveitar a `View` em listas lazy.
- *E um mapa por item de `LazyColumn`?* → evite: cada um tem superfície de desenho e recursos nativos. Use imagem estática na lista e abra o mapa interativo no detalhe.

**O que diferencia uma resposta staff:** separar três tempos de vida (a `View`, o mapa nativo por trás dela e o estado da câmera) e dizer quem é o dono de cada um antes de escrever código.

🛠️ Exemplo: `SimpleMapLibreViewActivity` em [`SimpleMapLibreViewActivity.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/maplibre/presentation/screen/SimpleMapLibreViewActivity.kt) (Home → Maps → MapLibre → Simple Map Libre View).

---

### 2. [Sênior] Como encaminhar o ciclo de vida da tela para o `MapView`?

**Resposta curta:** com um `DisposableEffect` que registra um observador no `Lifecycle` e chama `onStart`, `onResume`, `onPause`, `onStop` e `onDestroy` do `MapView`. O `onDispose` remove o observador. O `AndroidView` não faz isso sozinho: ele cuida de medir, desenhar e anexar a `View`, não do contrato próprio do SDK do mapa.

**Explicação aprofundada:** o efeito roda depois da composição, quando a `Activity` já pode estar em `RESUMED`. Não se perde nada: ao ser adicionado, o observador recebe os eventos necessários para alcançar o estado atual (`ON_CREATE`, `ON_START`, `ON_RESUME`, em ordem).

Duas lacunas nas telas do projeto:

1. **`onCreate` não é encaminhado** (o `when` cai no `else`). Na 13.7.1 esse método só guarda o `Bundle` para restaurar o estado interno do mapa; a superfície é criada no construtor. Por isso os exemplos funcionam. É uma dependência de detalhe interno: chamar `mapView.onCreate(null)` cumpre o contrato e custa uma linha.
2. **`onLowMemory` não é encaminhado.** O `MapView` expõe o método, mas o `Lifecycle` não tem esse evento; é preciso registrar um `ComponentCallbacks` no `Context`.

**Follow-ups prováveis:**
- *Por que `LocalLifecycleOwner` e não a `Activity`?* → porque o dono pode ser mais estreito, por exemplo uma entrada da pilha de navegação. O mapa deve pausar quando **aquela** tela pausa.
- *`LifecycleStartEffect` e `LifecycleResumeEffect` servem?* → sim. Cada um junta o par (`onStart`/`onStop`, `onResume`/`onPause`) e também executa a limpeza quando o composable sai da tela, o que resolve parte do problema da pergunta 3.

**O que diferencia uma resposta staff:** escrever esse encaminhamento uma vez, num componente do time. Aqui ele está copiado em quatro telas, e um defeito precisa ser corrigido quatro vezes.

🛠️ Exemplo: `MapLibreWithViewModelScreen` em [`MapLibreWithViewModelScreen.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/maplibre/presentation/screen/MapLibreWithViewModelScreen.kt) (Home → Maps → MapLibre → Map Libre With View Model).

---

### 3. [Staff] As telas chamam `mapView.onDestroy()` no `ON_DESTROY` **e** no `onDispose`. O que pode dar errado?

**Resposta curta:** há dois problemas. O visível é a destruição em dobro quando a `Activity` termina. O mais sério é o caminho oposto: se o composable sai da tela com a `Activity` ainda ativa, o `onDispose` chama `onDestroy()` **sem** `onPause()` e `onStop()`, e o que o `onStart()` ativou fica ativo.

**Explicação aprofundada:**

- **Destruição em dobro.** No fim da `Activity`, os observadores são avisados na ordem inversa do registro. O do mapa, registrado depois, recebe `ON_DESTROY` e destrói; em seguida a composição é descartada e o `onDispose` destrói de novo. Na 13.7.1 a segunda chamada é tolerada para o mapa nativo, porque a referência já foi anulada. Isso não é um contrato documentado.
- **Saída sem `onStop()`.** Na 13.7.1, `MapView.onStart()` ativa o `ConnectivityReceiver` (um singleton do processo que conta ativações) e o `FileSource`; só o `onStop()` desativa. Pular o `onStop()` deixa o contador desbalanceado, e o receptor de conectividade continua registrado depois que o mapa sumiu. Ele usa o `Context` da aplicação, então não segura a `Activity`, mas o trabalho em segundo plano continua.
- **Troca de `lifecycleOwner`.** A chave do efeito é só `lifecycleOwner`. Se ela mudar, o `onDispose` destrói o `mapView` lembrado, e o novo efeito continua usando a mesma instância já destruída.

No app atual cada mapa ocupa uma `Activity` inteira, então os dois últimos casos não ocorrem. Eles aparecem no dia em que a tela virar um destino de navegação comum, ou ficar dentro de um `if`.

A correção é um observador que sabe em que estado está e termina o ciclo na ordem, uma única vez:

```kotlin
private class MapLifecycleDriver(
    private val mapView: MapView,
    private val beforeStop: () -> Unit,
) : DefaultLifecycleObserver {
    private var started = false
    private var resumed = false
    private var destroyed = false

    override fun onCreate(owner: LifecycleOwner) = mapView.onCreate(null)
    override fun onStart(owner: LifecycleOwner) { mapView.onStart(); started = true }
    override fun onResume(owner: LifecycleOwner) { mapView.onResume(); resumed = true }
    override fun onPause(owner: LifecycleOwner) = pause()
    override fun onStop(owner: LifecycleOwner) = stop()
    override fun onDestroy(owner: LifecycleOwner) = release()

    fun release() {
        if (destroyed) return
        pause()
        stop()
        destroyed = true
        mapView.onDestroy()
    }

    private fun pause() {
        if (!resumed) return
        resumed = false
        mapView.onPause()
    }

    private fun stop() {
        if (!started) return
        started = false
        beforeStop()
        mapView.onStop()
    }
}
```

**Follow-ups prováveis:**
- *Por que não apagar só o `onDestroy()` do `onDispose`?* → porque então a saída do composable com a `Activity` viva não destruiria nada, e o mapa nativo vazaria. Os dois caminhos precisam existir e precisam ser idempotentes (repetir não muda o resultado).
- *Como você provaria o vazamento?* → abrindo e fechando a tela várias vezes e comparando heap dumps (procurar `MapView` e `MapLibreMap` retidos) e a memória nativa em `adb shell dumpsys meminfo <pacote>`. LeakCanary vê objetos Java, mas não a memória alocada pelo código nativo. O projeto não inclui LeakCanary.

**O que diferencia uma resposta staff:** listar **todos** os caminhos de saída (rotação, voltar, navegação, condição na tela), achar o que hoje está escondido pela arquitetura de uma `Activity` por mapa e tratá-lo como risco da migração para navegação única.

🛠️ Exemplo: `MapLibreWithViewModelScreen` em [`MapLibreWithViewModelScreen.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/maplibre/presentation/screen/MapLibreWithViewModelScreen.kt) (Home → Maps → MapLibre → Map Libre With View Model). O mesmo trecho existe nas outras três telas.

---

### 4. [Sênior] Quando o callback de `getMapAsync` é chamado e por que ele não pode ficar no corpo do composable?

**Resposta curta:** ele é chamado quando o mapa fica pronto, ou **na hora** se já estiver pronto. No corpo do composable, cada recomposição pede o mapa de novo e reexecuta o callback: a câmera volta para a posição inicial e o estilo é recarregado. Registro de callback é efeito colateral e pertence a um efeito.

**Explicação aprofundada:** na primeira versão de `SimpleMapLibreScreen.kt`, a chamada ficava solta no corpo (hoje está num `LaunchedEffect(mapView)`):

```kotlin
mapView.getMapAsync { map ->
    mapLibreMap = map
    map.cameraPosition = CameraPosition.Builder().target(LatLng(-23.5053423, -46.3602821)).zoom(4.0).build()
    map.setStyle(Style.Builder().fromUri("https://demotiles.maplibre.org/style.json")) { }
}
```

A sequência na 13.7.1: na primeira composição o mapa não existe e o callback entra numa fila. O mapa só é criado depois que a superfície de desenho nasce, ou seja, depois que a `View` está na tela. Então o callback roda e escreve `mapLibreMap`. Como o corpo lê esse estado em `remember(mapLibreMap)`, ele recompõe; agora o mapa existe e o callback roda de forma **síncrona, durante a composição**. O estilo é definido duas vezes já na abertura. Não vira laço porque a segunda escrita grava a mesma referência. A partir daí, qualquer recomposição do corpo joga fora a posição escolhida pelo usuário.

As outras três telas usam `DisposableEffect(mapView) { ... onDispose { } }`, que resolve a repetição. O `onDispose` vazio indica que o efeito adequado é outro: `LaunchedEffect(mapView)`, como na pergunta 5.

**Follow-ups prováveis:**
- *O callback pode chegar depois do fim da tela?* → na 13.7.1, `onDestroy()` limpa a fila de callbacks pendentes e os ouvintes de câmera. Se a tela não chamar `onDestroy()`, não há essa proteção.
- *E se a `View` nunca for anexada?* → sem superfície, o mapa não é criado e o callback não chega. Um teste que espera por ele sem exibir a `View` trava até o tempo limite.

**O que diferencia uma resposta staff:** reconhecer a classe do erro ("efeito colateral na composição") e não só este caso, e notar que ele passa despercebido porque o mapa parece funcionar até algo recompor.

🛠️ Exemplo: `SimpleMapLibreScreen` em [`SimpleMapLibreScreen.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/maplibre/presentation/screen/SimpleMapLibreScreen.kt) (Home → Maps → MapLibre → Simple Map Libre View).

---

### 5. [Sênior] Como transformar `getMapAsync` e os ouvintes de câmera em código com corrotinas?

**Resposta curta:** um callback que responde uma vez vira função `suspend` com `suspendCancellableCoroutine`. Um ouvinte que responde muitas vezes vira `Flow` com `callbackFlow`, removendo o ouvinte em `awaitClose`. Tudo roda num `LaunchedEffect(mapView)`, na thread principal.

**Explicação aprofundada:**

```kotlin
suspend fun MapView.awaitMap(): MapLibreMap = suspendCancellableCoroutine { cont ->
    getMapAsync { map -> cont.resume(map) }
}

fun MapLibreMap.cameraIdle(): Flow<CameraPosition> = callbackFlow {
    val listener = MapLibreMap.OnCameraIdleListener { trySend(cameraPosition) }
    addOnCameraIdleListener(listener)
    awaitClose { removeOnCameraIdleListener(listener) }
}

LaunchedEffect(mapView) {
    val map = mapView.awaitMap()
    map.cameraPosition = initialCamera.toCameraPosition()
    map.setStyle(Style.Builder().fromUri(styleUri))
    map.cameraIdle().collect { onCameraIdle(it.toState()) }
}
```

Ganhos: o código fica em ordem de leitura e o ouvinte passa a ter dono. Nas telas atuais, `addOnCameraIdleListener` nunca tem um `removeOnCameraIdleListener` correspondente; a limpeza depende do `onDestroy()` do mapa. Retomar uma continuação já cancelada é ignorado, então a chegada tardia do mapa não causa erro. O registro em `getMapAsync`, porém, não pode ser desfeito: não há método para isso, e o callback fica na fila até o mapa responder ou ser destruído.

**Follow-ups prováveis:**
- *Posso chamar o mapa em `Dispatchers.Default`?* → não. Na 13.7.1 as chamadas ao mapa nativo verificam a thread e lançam `CalledFromWorkerThreadException` fora da thread que o criou.
- *E o evento de câmera em movimento?* → dispara com muita frequência. Use `conflate()` ou `sample()` e não grave estado persistido a cada evento.
- *`onCameraIdle` pode capturar uma lambda velha?* → sim, porque o `LaunchedEffect` não reinicia quando ela muda. Use `rememberUpdatedState`.

**O que diferencia uma resposta staff:** colocar esses adaptadores num módulo único com testes, e saber o que eles **não** resolvem: cancelar a corrotina não desfaz trabalho já iniciado no lado nativo.

🛠️ Exemplo: compare com o `DisposableEffect(mapView)` de `MapLibreWithListSaverScreen` em [`MapLibreWithListSaverScreen.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/maplibre/presentation/screen/MapLibreWithListSaverScreen.kt) (Home → Maps → MapLibre → Map Libre With List Saver).

---

### 6. [Sênior] Como funciona o `listSaver` usado para a câmera e qual é o contrato dele?

**Resposta curta:** `listSaver` cria um `Saver`: uma função transforma o objeto em lista de valores que cabem no `Bundle`, a outra o reconstrói. O contrato é a **ordem** da lista, que o compilador não verifica.

**Explicação aprofundada:**

```kotlin
val MapCameraStateSaver = listSaver(
    save = { state -> listOf(state.latitude, state.longitude, state.zoom) },
    restore = { list -> MapCameraState(list[0], list[1], list[2]) },
)

var cameraState: MapCameraState by rememberSaveable(stateSaver = MapCameraStateSaver) {
    mutableStateOf(MapCameraState(...))
}
```

O parâmetro é `stateSaver`, não `saver`: ele recebe o `Saver` do **valor** e cuida do `MutableState` em volta. Com `saver`, seria preciso escrever um conversor para o `MutableState` inteiro.

O maior risco é inverter latitude e longitude. Os dois são `Double`, o código compila e o mapa abre em outro lugar. Note que o próprio projeto convive com duas convenções: o `LatLng` recebe latitude primeiro, e o GeoJSON (como em `maplibre_style.json`) escreve longitude primeiro.

**Follow-ups prováveis:**
- *Alternativas?* → `mapSaver` (chaves com nome, mais legível e tolerante a campos novos), `@Parcelize` ou `rememberSerializable`. `CameraPosition` do MapLibre já é `Parcelable` e poderia ser salvo direto; o custo é prender o estado salvo ao formato da biblioteca.
- *Por que não salvar o `MapView` ou o `MapLibreMap`?* → são objetos vivos com recursos nativos. Só dado entra no estado salvo.

**O que diferencia uma resposta staff:** preferir um formato que torne o erro impossível ou visível (chaves nomeadas, tipos próprios para coordenada) e exigir um teste de ida e volta, que custa poucas linhas.

🛠️ Exemplo: `MapCameraStateSaver` em [`MapLibreWithListSaverScreen.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/maplibre/presentation/screen/MapLibreWithListSaverScreen.kt) (Home → Maps → MapLibre → Map Libre With List Saver). Sobre as APIs de estado salvo em geral, veja [`../state/02_perguntas_e_respostas.md`](../state/02_perguntas_e_respostas.md).

---

### 7. [Staff] Para a câmera, `rememberSaveable` + `listSaver` ou `ViewModel` + `SavedStateHandle`?

**Resposta curta:** os dois sobrevivem a rotação e morte de processo, porque ambos terminam no estado salvo da `Activity`. A diferença é **quem precisa do dado**. Se só a tela usa a câmera, `rememberSaveable`. Se a posição alimenta regra de negócio (buscar lojas na área visível), ela pertence ao `ViewModel`.

**Explicação aprofundada:**

| Critério | `rememberSaveable` + `listSaver` | `ViewModel` + `SavedStateHandle` |
|---|---|---|
| Rotação e morte de processo | sobrevive | sobrevive |
| Usuário fecha a tela | descartado | descartado |
| Quem lê | a composição | qualquer lógica do `ViewModel` |
| Teste | `StateRestorationTester` | teste JVM com `SavedStateHandle(mapOf(...))` |
| Acoplamento | nenhum além do Compose | exige um dono de `ViewModel` |

Em `MapCameraViewModel` o estado é exposto por três propriedades que leem o `SavedStateHandle` a cada acesso. Isso basta para o uso atual (ler uma vez ao abrir), mas elas **não são observáveis**: se outra parte do app mudar a posição, a tela não reage. Para isso seria um `StateFlow` com um único objeto de câmera, em vez de três chaves gravadas separadamente.

Há uma decisão mais funda: quem é a fonte da verdade durante o gesto? O usuário arrasta e o **mapa** decide a posição. O estado do app é uma cópia tirada quando a câmera para. Tentar controlar a câmera por estado a cada quadro cria um ciclo (estado move o mapa, mapa escreve estado). O caminho estável é separar **comando** ("vá para este ponto", evento) de **observação** ("o mapa parou aqui", estado).

**Follow-ups prováveis:**
- *Como distinguir movimento do usuário de movimento do app?* → `OnCameraMoveStartedListener` informa o motivo: gesto (`REASON_API_GESTURE`) ou animação. Só um gesto deve desligar o modo "seguir minha localização".
- *E lembrar a posição na próxima abertura do app?* → aí é preferência persistida (DataStore), não estado salvo. É também dado sensível: a área que alguém observa pode revelar onde mora.

**O que diferencia uma resposta staff:** recusar a pergunta "qual é melhor" e responder pela posse do dado, além de definir comando × observação antes que cada time de mapa invente a própria sincronização.

🛠️ Exemplo: `MapCameraViewModel` em [`MapCameraViewModel.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/maplibre/presentation/viewmodel/MapCameraViewModel.kt) (Home → Maps → MapLibre → Map Libre With View Model) e `MapLibreWithListSaverScreen` em [`MapLibreWithListSaverScreen.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/maplibre/presentation/screen/MapLibreWithListSaverScreen.kt) (Home → Maps → MapLibre → Map Libre With List Saver).

---

### 8. [Sênior] Em que momento gravar a posição da câmera?

**Resposta curta:** quando a câmera para (`OnCameraIdleListener`) e, como garantia, antes de a tela parar (`ON_STOP`). O primeiro cobre o uso normal; o segundo cobre a rotação no meio de uma animação, quando o "parou" ainda não veio.

**Explicação aprofundada:** as telas gravam em três pontos: câmera parada, `ON_PAUSE` e `ON_STOP`. O último é o que importa para a restauração. A partir do Android 9, `onSaveInstanceState` acontece depois de `onStop`; antes disso, acontecia antes. O `ComponentActivity` lida com a diferença levando o `Lifecycle` para `CREATED` antes de salvar, então o observador recebe `ON_STOP` a tempo nas duas situações. A gravação em `ON_PAUSE` é redundante para esse fim, embora barata.

A ordem dentro do evento também conta: as telas leem a câmera **antes** de `mapView.onStop()`. Ler depois de `onDestroy()` seria erro: a biblioteca considera uso após destruição uma violação e a registra em log.

**Follow-ups prováveis:**
- *Se o mapa ainda não carregou quando a tela para?* → `mapLibreMap` é nulo, nada é gravado e o valor restaurado anterior permanece. É o comportamento certo; gravar a posição padrão nesse caso apagaria a do usuário.
- *Gravar a cada movimento custa caro?* → a escrita em memória é barata, mas o evento é frequente e, se algo na composição ler o valor, cada escrita recompõe. Câmera parada é a granularidade certa.

**O que diferencia uma resposta staff:** descrever a janela de perda exata (animação em andamento + rotação) e o teste que a cobre, em vez de gravar "em todo lugar, por garantia".

🛠️ Exemplo: `saveCurrentCamera` em [`MapLibreWithViewModelScreen.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/maplibre/presentation/screen/MapLibreWithViewModelScreen.kt) (Home → Maps → MapLibre → Map Libre With View Model). Toque em zoom e gire o aparelho durante a animação.

---

### 9. [Staff] O usuário gira e inclina o mapa, depois gira o aparelho. O que se perde, e como você evolui o formato salvo?

**Resposta curta:** perdem-se rotação (`bearing`) e inclinação (`tilt`): o estado guarda só latitude, longitude e zoom. Acrescentar os campos exige compatibilidade, porque o estado salvo por uma versão do app pode ser lido por outra.

**Explicação aprofundada:** `MapCameraState` e `MapCameraViewModel` têm três campos. Em `MapLibreFromJsonScreen.kt` a perda está escrita no código: a restauração aplica `.bearing(0.0).tilt(0.0)`. É um defeito de produto num app de navegação, em que o mapa costuma estar girado na direção do trajeto.

Uma restauração ingênua com `list[3]` lança exceção ao ler uma lista antiga de três posições. Isso pode acontecer se o app for atualizado enquanto estava em segundo plano. A versão tolerante:

```kotlin
val MapCameraStateSaver = listSaver<MapCameraState, Double>(
    save = { listOf(it.latitude, it.longitude, it.zoom, it.bearing, it.tilt) },
    restore = { list ->
        if (list.size < 3) null
        else MapCameraState(
            latitude = list[0],
            longitude = list[1],
            zoom = list[2],
            bearing = list.getOrElse(3) { 0.0 },
            tilt = list.getOrElse(4) { 0.0 },
        )
    },
)
```

Devolver `null` na restauração faz o `rememberSaveable` usar o valor inicial, em vez de quebrar a abertura da tela.

A alternativa é deixar o SDK cuidar: `MapView.onSaveInstanceState(bundle)` guarda a câmera e configurações de interface, e `MapView.onCreate(bundle)` as recupera. As telas não chamam nenhum dos dois. Adotar esse caminho pede integração com o `SavedStateRegistry` e, sobretudo, escolher **um** dono: com os dois mecanismos ativos, a tela sobrescreve o que o SDK restaurou.

**Follow-ups prováveis:**
- *O que mais o usuário espera reencontrar?* → marcador selecionado, painel aberto, filtros e modo "seguir". Guarde ids, não objetos do mapa.
- *Marcadores e camadas voltam sozinhos?* → não. Pertencem ao estilo carregado e precisam ser recriados a partir do dado do app no callback de estilo pronto. O mesmo vale ao trocar de estilo, por exemplo claro para escuro.

**O que diferencia uma resposta staff:** tratar o estado salvo como formato com versão e decidir com produto o que "continuar de onde parei" significa, antes de listar campos.

🛠️ Exemplo: `MapCameraState` em [`MapLibreWithListSaverScreen.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/maplibre/presentation/screen/MapLibreWithListSaverScreen.kt) (Home → Maps → MapLibre → Map Libre With List Saver).

---

### 10. [Sênior] Como carregar o estilo do mapa a partir de um JSON em `assets`?

**Resposta curta:** há dois caminhos. Ler o arquivo fora da thread principal e passar o texto a `Style.Builder().fromJson(json)`, ou entregar o endereço `asset://maplibre/mapstyle/maplibre_style.json` a `fromUri` e deixar a biblioteca ler. O segundo é mais simples quando o JSON não precisa ser alterado.

**Explicação aprofundada:** a tela `MapLibreLoadFromJsonScreen`, apesar do nome, **não** carrega o JSON local. A leitura está comentada e o estilo vem de uma URL (`TestStyles.getPredefinedStyleWithFallback("Streets")`). Nenhum dos dois arquivos em `assets/maplibre/mapstyle/` é usado; `style_americano.json` tem mais de 1 MB e vai no APK sem função.

A função de leitura também tem um defeito:

```kotlin
return try {
    context.assets.open("maplibre/mapstyle/maplibre_style.json").bufferedReader().use { it.readText() }
} finally {
    ""   // valor descartado: `finally` não muda o resultado do `try`
}
```

A intenção era devolver texto vazio em caso de erro, mas a exceção continua subindo. O certo seria `catch (e: IOException)`, e ainda assim devolver `""` esconderia a falha: na 13.7.1, um estilo vazio vira um mapa em branco, sem erro. Melhor falhar de forma explícita:

```kotlin
suspend fun readMapLibreStyle(context: Context): Result<String> = withContext(Dispatchers.IO) {
    try {
        Result.success(
            context.assets.open("maplibre/mapstyle/maplibre_style.json").bufferedReader().use { it.readText() }
        )
    } catch (e: IOException) {
        Result.failure(e)
    }
}
```

Por fim, "estilo local" não é "mapa offline". O `maplibre_style.json` do projeto aponta para blocos do mapa (`tiles.json`) e fontes em `demotiles.maplibre.org`: sem rede, só aparece o que estiver embutido ou em cache.

**Follow-ups prováveis:**
- *Por que ler o JSON fora da thread principal, se é local?* → porque continua sendo acesso a disco e decodificação de texto. O callback de `getMapAsync` roda na thread principal, então ler ali atrasa quadros.
- *Quando vale ler o texto em vez de usar `asset://`?* → quando o app altera o estilo antes de aplicar (idioma dos rótulos, cores do tema, chave de acesso).

**O que diferencia uma resposta staff:** discutir de onde o estilo deve vir em produção: embutido (estável, só muda com release) ou remoto (muda sem release, mas precisa de versão, cache e estilo reserva). E incluir os limites de uso do servidor de blocos: os servidores de demonstração não são para tráfego de produção.

🛠️ Exemplo: `readMapLibreStyle` em [`ReadMockMapLibreStyle.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/maplibre/data/local/ReadMockMapLibreStyle.kt) e `MapLibreLoadFromJsonScreen` em [`MapLibreFromJsonScreen.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/maplibre/presentation/screen/MapLibreFromJsonScreen.kt) (Home → Maps → MapLibre → Map Libre Load From Json).

---

### 11. [Staff] A tela tem um aviso "Não foi possível carregar o mapa". Ele aparece quando a rede falha?

**Resposta curta:** não. O `try/catch` em volta de `map.setStyle(...)` só pega erro lançado **naquele instante**. O download é assíncrono, e a falha chega por um ouvinte do `MapView` que a tela não registra. Na prática, o usuário sem rede vê um mapa vazio, sem explicação.

**Explicação aprofundada:** o código atual:

```kotlin
try {
    map.setStyle(Style.Builder().fromUri(STYLE_URL))
} catch (_: Exception) {
    errorOnLoadMap.value = true
}
```

O sinal correto é `MapView.addOnDidFailLoadingMapListener`, que entrega uma mensagem de erro. O callback de `setStyle(builder) { style -> }` só avisa sucesso; na falha ele é descartado em silêncio. A tela precisa de três estados, não de um booleano:

```kotlin
sealed interface MapStatus {
    data object Loading : MapStatus
    data object Ready : MapStatus
    data class Failed(val reason: String) : MapStatus
}

DisposableEffect(mapView) {
    val onFail = MapView.OnDidFailLoadingMapListener { status = MapStatus.Failed(it) }
    val onReady = MapView.OnDidFinishLoadingStyleListener { status = MapStatus.Ready }
    mapView.addOnDidFailLoadingMapListener(onFail)
    mapView.addOnDidFinishLoadingStyleListener(onReady)
    onDispose {
        mapView.removeOnDidFailLoadingMapListener(onFail)
        mapView.removeOnDidFinishLoadingStyleListener(onReady)
    }
}
```

Mesmo assim há casos em que nenhum dos dois chega em tempo útil (rede lenta). Um limite de tempo na tela, com botão "tentar de novo", cobre essa faixa. E "estilo pronto" não quer dizer "blocos visíveis": as imagens do mapa ainda podem falhar depois.

O mesmo arquivo esconde outra falha: `TestStyles.getPredefinedStyleWithFallback` captura qualquer exceção e troca o estilo sem registrar nada. Na 13.7.1, um nome inexistente lança `IllegalArgumentException`. Pelo que conheço, o servidor padrão do MapLibre não oferece "Streets"; nesse caso a tela usa sempre o estilo reserva, e ninguém fica sabendo. Confirme com `Style.getPredefinedStyles()`.

**Follow-ups prováveis:**
- *Como reproduzir?* → modo avião com os dados do app limpos (a biblioteca guarda cache em disco) ou uma URL de estilo inválida.
- *O que medir em produção?* → proporção de aberturas que chegam a "estilo pronto", tempo até lá e motivo das falhas, por versão do app e tipo de rede. Sem coordenadas nos eventos.

**O que diferencia uma resposta staff:** perceber que um caminho de erro nunca exercitado é pior que nenhum, porque dá falsa segurança, e exigir que cada estado de erro tenha um teste ou uma forma de provocá-lo.

🛠️ Exemplo: `MapLibreLoadFromJsonScreen` em [`MapLibreFromJsonScreen.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/maplibre/presentation/screen/MapLibreFromJsonScreen.kt) (Home → Maps → MapLibre → Map Libre Load From Json). O aviso isolado: Home → Maps → MapLibre → Map Unavailable Notice.

---

### 12. [Sênior] Mover o mapa ou abrir o menu de zoom recompõe a tela inteira?

**Resposta curta:** não. O Compose invalida quem **lê** o estado. `cameraState` só é lido em callbacks, então gravá-lo não recompõe nada. `isMenuExpanded` é lido dentro do bloco do botão flutuante, então só esse trecho recompõe. O movimento do mapa é desenhado pela biblioteca, fora da composição.

**Explicação aprofundada:** o comentário em `MapLibreWithListSaverActivity.kt` diz que "tema, padding, menu FAB, idle da câmera recompõem com frequência" o ponto em que o `MapView` é criado. Tema e padding podem afetar aquele ponto; menu e câmera parada, não, pelo motivo acima. A conclusão do comentário (usar `remember`) continua certa: basta **uma** recomposição para o defeito aparecer.

O estado que de fato recompõe o corpo da tela é `mapLibreMap`, lido em `remember(mapLibreMap) { listOf(FabMenuItem(...)) }`. Ele muda uma vez, de nulo para o mapa.

Isso muda se alguém exibir as coordenadas na tela. `Text("${cameraState.latitude}")` no corpo passa a recompor tudo a cada parada. A solução é ler o valor no ponto mais baixo possível, passando uma lambda (`camera = { cameraState }`) ao componente que mostra o texto.

**Follow-ups prováveis:**
- *Como confirmar?* → contagem de recomposições no Layout Inspector enquanto você move o mapa e abre o menu.
- *Um balão do Compose preso a uma coordenada?* → converta coordenada em pixel com `map.projection` a cada movimento e aplique em `Modifier.offset { }`, que lê o estado na fase de posicionamento e evita recompor. Pode haver um pequeno descompasso com o mapa, que desenha em outra superfície. Se for perceptível, use uma camada de símbolos do próprio mapa.

**O que diferencia uma resposta staff:** corrigir a explicação sem descartar a prática, e decidir por medição se marcadores em Compose são viáveis para a quantidade que o produto exige.

🛠️ Exemplo: `MapLibreWithListSaverScreen` em [`MapLibreWithListSaverScreen.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/maplibre/presentation/screen/MapLibreWithListSaverScreen.kt) e o comentário em [`MapLibreWithListSaverActivity.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/maplibre/presentation/screen/MapLibreWithListSaverActivity.kt) (Home → Maps → MapLibre → Map Libre With List Saver).

---

### 13. [Sênior] O mapa aparece com margens grandes demais no topo e embaixo. Por quê?

**Resposta curta:** porque o espaço das barras do sistema é descontado mais de uma vez. Há um `Scaffold` na `Activity` e outro na tela, e o mesmo `modifier` (que já traz o padding de fora) é aplicado ao `Scaffold` interno **e** ao `AndroidView`.

**Explicação aprofundada:** seguindo o código da tela com `listSaver`: (1) a `Activity` passa `Modifier.padding(innerPadding)`; (2) a tela aplica esse `modifier` no `Scaffold`; (3) o `AndroidView` usa `modifier.padding(paddingValues)`, ou seja, o padding externo de novo **mais** o interno. São três descontos. Em `MapLibreLoadFromJsonScreen` há ainda um `Box` com `padding(paddingValues)`, e são quatro.

O `Scaffold` interno calcula as barras outra vez porque `Modifier.padding` só afasta o conteúdo; ele não informa aos filhos que o espaço já foi tratado. Quem faz isso é `Modifier.consumeWindowInsets(innerPadding)`.

A regra: o `modifier` recebido vai **só** no elemento raiz do composable; os filhos começam de `Modifier`. E deve haver um único `Scaffold` por tela. Para um mapa, o desenho melhor costuma ser ocupar a tela toda, por baixo das barras, e afastar apenas os controles:

```kotlin
Scaffold(modifier = modifier, floatingActionButton = { /* menu */ }) { paddingValues ->
    AndroidView(factory = { mapView }, modifier = Modifier.fillMaxSize())
    // logotipo, atribuição e bússola: afastar com paddingValues
}
```

**Follow-ups prováveis:**
- *Se o mapa vai por baixo das barras, o que acontece com o crédito dos dados?* → o texto de atribuição e o logotipo podem ficar cobertos. Ajuste as margens em `map.uiSettings`; a exibição da atribuição costuma ser exigência de licença dos dados.
- *E se um painel cobre metade do mapa?* → informe a área coberta ao mapa por meio do padding da câmera, para o "centro" ser o da área visível.

**O que diferencia uma resposta staff:** tratar "o `modifier` do chamador só no nó raiz" como regra verificável por lint, não como preferência de revisão.

🛠️ Exemplo: `MapLibreWithListSaverScreen` em [`MapLibreWithListSaverScreen.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/maplibre/presentation/screen/MapLibreWithListSaverScreen.kt) (Home → Maps → MapLibre → Map Libre With List Saver).

---

### 14. [Sênior] Como você pede permissão de localização e mostra o usuário no mapa?

**Resposta curta:** peço no momento em que a pessoa toca em "minha localização", com `RequestMultiplePermissions` para precisa e aproximada juntas. O mapa funciona sem a permissão. Só ativo o `LocationComponent` quando há permissão **e** o estilo terminou de carregar.

**Explicação aprofundada:** o manifesto do projeto declara `ACCESS_FINE_LOCATION` e `ACCESS_COARSE_LOCATION`, mas nenhum código as solicita nem usa a localização. Declarar não concede: desde o Android 6 essas permissões são pedidas em tempo de execução. A partir do Android 12, a pessoa pode conceder só a aproximada mesmo que o app peça a precisa, e pedir apenas a precisa não é aceito.

```kotlin
val launcher = rememberLauncherForActivityResult(RequestMultiplePermissions()) { result ->
    val granted = result.values.any { it }   // aproximada já serve para centralizar
    if (granted) onLocationGranted() else onLocationDenied()
}

@SuppressLint("MissingPermission") // verificado por quem chama
fun MapLibreMap.showUser(context: Context, style: Style) {
    locationComponent.activateLocationComponent(
        LocationComponentActivationOptions.builder(context, style).build()
    )
    locationComponent.isLocationComponentEnabled = true
}
```

O `Style` precisa estar completamente carregado: na 13.7.1, `build()` lança `IllegalArgumentException` caso contrário. São duas esperas independentes (permissão e estilo), que podem terminar em qualquer ordem. Modele as duas como estado e ative quando ambas forem verdadeiras, em vez de aninhar callbacks. Ao trocar o estilo, verifique se o indicador continua correto.

**Follow-ups prováveis:**
- *A pessoa revogou a permissão nas configurações. E agora?* → o sistema encerra o processo do app, e a volta passa pela restauração do estado salvo. Verifique a permissão a cada retorno à tela; não guarde "concedida" como estado persistido.
- *E se ela negou de vez?* → a solicitação deixa de abrir a caixa de diálogo. Explique o benefício e ofereça o atalho para as configurações, sem bloquear o mapa.
- *Permissão concedida, mas sem posição?* → a localização do aparelho pode estar desligada, ou ainda não haver leitura. São estados diferentes de "negada" e pedem mensagens diferentes.

**O que diferencia uma resposta staff:** começar pela necessidade (centralizar num bairro pede só a aproximada), pedir o mínimo e definir por quanto tempo e para onde a posição vai antes de coletá-la.

🛠️ Exemplo: sem exemplo no app ainda. As permissões estão em [`AndroidManifest.xml`](../../app/src/main/AndroidManifest.xml); o ponto de encaixe seria o callback de estilo pronto em [`SimpleMapLibreScreen.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/maplibre/presentation/screen/SimpleMapLibreScreen.kt) (Home → Maps → MapLibre → Simple Map Libre View).

---

### 15. [Staff] Você apaga as permissões de localização do manifesto, já que ninguém as usa. O APK deixa de pedi-las?

**Resposta curta:** não. O AAR do MapLibre 13.7.1 declara as mesmas permissões, e a junção de manifestos as traz de volta. Para removê-las é preciso `tools:node="remove"`. O mesmo AAR declara o Vulkan como recurso obrigatório, o que pode restringir em quais aparelhos a loja oferece o app.

**Explicação aprofundada:** o manifesto do AAR 13.7.1 contém `INTERNET`, `ACCESS_NETWORK_STATE`, `ACCESS_WIFI_STATE`, `ACCESS_COARSE_LOCATION` e `ACCESS_FINE_LOCATION`, além de:

```xml
<uses-feature
    android:name="android.hardware.vulkan.version"
    android:required="true"
    android:version="0x400003" />
```

**Permissões.** Se o app não mostra a localização, remova de forma explícita:

```xml
<uses-permission android:name="android.permission.ACCESS_FINE_LOCATION" tools:node="remove" />
<uses-permission android:name="android.permission.ACCESS_COARSE_LOCATION" tools:node="remove" />
```

Uma permissão sensível sem uso precisa ser explicada na loja e desgasta a confiança de quem instala.

**Vulkan.** `required="true"` faz a Google Play filtrar aparelhos que não declaram o recurso. O `minSdk` 24 do projeto inclui aparelhos antigos, e parte deles pode ficar de fora. Trocar por `required="false"` com `tools:replace` só desloca o problema: a loja passa a oferecer o app, e o mapa pode falhar ao abrir. É preciso esconder o recurso nesses aparelhos ou usar uma variante da biblioteca com OpenGL ES, se a versão escolhida a publicar. Confirme nas notas de versão.

**Follow-ups prováveis:**
- *Como ver o manifesto final?* → aba "Merged Manifest" do Android Studio, ou o relatório de junção em `app/build/outputs/logs`, que mostra de onde veio cada linha.
- *Como quantificar o impacto antes de lançar?* → comparar o catálogo de aparelhos compatíveis no Play Console entre as duas versões e cruzar com a base instalada.
- *Como evitar a surpresa na próxima atualização?* → um passo no CI que compara as permissões e os `uses-feature` do manifesto final com uma lista aprovada e falha quando algo novo aparece.

**O que diferencia uma resposta staff:** saber que uma dependência altera o contrato do app com a loja e com o usuário, e colocar uma barreira automática em vez de confiar na leitura do changelog.

🛠️ Exemplo: [`AndroidManifest.xml`](../../app/src/main/AndroidManifest.xml) do app. As telas afetadas estão em Home → Maps → MapLibre.

---

### 16. [Staff] O Robolectric não carrega a biblioteca nativa do MapLibre. Como você testa essas telas?

**Resposta curta:** divido em camadas. O que é lógica (câmera, conversores, estados de erro) sai de perto do mapa e roda na JVM. O mapa real fica atrás de um ponto de troca, substituído por um componente falso nos testes de tela. Poucos testes instrumentados cobrem a integração verdadeira em aparelho ou emulador.

**Explicação aprofundada:** o Robolectric simula o Android na JVM do computador, e o código nativo do MapLibre é compilado para Android. `MapLibre.getInstance` falha com `UnsatisfiedLinkError`. Como `CustomApplication.onCreate` chama esse método, **todos** os testes com Robolectric quebrariam, mesmo os que nada têm com mapas. A solução do projeto está em `app/src/test/resources/robolectric.properties`: `application=android.app.Application`.

Um detalhe importante: `UnsatisfiedLinkError` é um `Error`, não uma `Exception`. `catch (_: Exception)` não o captura.

As camadas:

1. **`ViewModel`:** JVM pura, com `MapCameraViewModel(SavedStateHandle(mapOf("camera_lat" to 1.0)))`. Verificar valor restaurado, valor padrão e gravação.
2. **`Saver`:** ida e volta, com valores diferentes em cada campo, para acusar a troca de latitude por longitude.
3. **Tela sem mapa:** a tela recebe o mapa como conteúdo (`map: @Composable (Modifier) -> Unit`) e o teste passa um `Box`. Assim dá para testar aviso de erro, menu de zoom e restauração com `StateRestorationTester`.
4. **Instrumentado:** abre a `Activity`, espera o estilo ficar pronto por um sinal explícito (nunca com espera fixa), gira e confere a câmera. Use estilo local para não depender de rede. O emulador precisa atender ao requisito de Vulkan (pergunta 15).

Hoje as quatro telas recebem `MapView` como parâmetro obrigatório, então a camada 3 não é possível sem refatorar. O que já roda no Robolectric é `MapUnavailableNotice`, composto por `CatalogSmokeTest`. Há uma fragilidade aí: o aviso mora no mesmo arquivo de `private val STYLE_URL`, que é inicializado ao carregar a classe e chama o MapLibre. Sem a inicialização do SDK, a biblioteca lança uma exceção de configuração, que `TestStyles` captura. O teste passa graças a um `catch` genérico. Mover o aviso para um arquivo próprio em `component/` elimina a dependência.

**Follow-ups prováveis:**
- *Trocar a `Application` nos testes não esconde defeitos?* → esconde os da própria `CustomApplication`: seu `onCreate` não é exercitado na JVM. Um teste instrumentado de abertura do app cobre isso.
- *Teste de captura de tela com o mapa?* → instável: blocos, fontes e ordem de carga variam. Compare capturas dos controles em volta do mapa e verifique o mapa por estado (câmera, camadas presentes).
- *E o `@Preview`?* → na 13.7.1 o `MapView` não inicializa o mapa em modo de edição. Prefira checar `LocalInspectionMode` e mostrar um retângulo.

**O que diferencia uma resposta staff:** usar a dificuldade de teste como sinal de projeto. Se a tela só pode ser testada com GPU, a fronteira está no lugar errado.

🛠️ Exemplo: `MapUnavailableNotice` em [`MapLibreFromJsonScreen.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/maplibre/presentation/screen/MapLibreFromJsonScreen.kt) (Home → Maps → MapLibre → Map Unavailable Notice), com [`CatalogSmokeTest.kt`](../../app/src/test/kotlin/com/br/showcasejetpackcompose/core/navigation/CatalogSmokeTest.kt) e [`robolectric.properties`](../../app/src/test/resources/robolectric.properties).

---

### 17. [Staff] `MapLibre.getInstance(this)` está no `Application.onCreate`. Você manteria? E como isolaria o SDK num app grande?

**Resposta curta:** num app em que o mapa é uma tela entre muitas, não manteria: todo usuário paga a carga da biblioteca nativa na abertura, mesmo sem ver mapa. Inicializaria sob demanda, antes do primeiro `MapView`, e deixaria o SDK dentro de um único módulo com uma interface própria.

**Explicação aprofundada:** o que a biblioteca exige na 13.7.1: `MapLibre.getInstance` precisa ter rodado antes de construir o `MapView`, que do contrário lança `MapLibreConfigurationException`, e deve ser chamado na thread principal (ela verifica). Mover para uma corrotina em segundo plano, portanto, não é opção. O caminho é adiar:

```kotlin
val mapView = remember {
    MapLibre.getInstance(context.applicationContext) // reaproveita a instância existente
    MapView(context)
}
```

O custo muda de lugar: sai da abertura do app e entra na abertura do mapa. Meça os dois com Macrobenchmark (tempo até a primeira tela, com e sem a chamada) antes de decidir. Atenção ao `STYLE_URL` da pergunta 16, que também depende do SDK inicializado: com inicialização tardia, o `catch` silencioso mudaria o estilo escolhido sem ninguém notar.

Para isolar: um módulo `:core:map` com um composable `AppMap(camera, markers, onEvent)` e tipos próprios (`GeoPoint`, `MapCamera`). As features não importam `org.maplibre`. A regra pode ser verificada pelo Konsist, que o projeto já usa para arquitetura. O ganho concreto é ter um só lugar para corrigir o ciclo de vida (pergunta 3), atualizar versão, registrar métricas e trocar o mapa por um falso em teste.

Não prometa troca transparente de fornecedor. Estilos, camadas, agrupamento de marcadores e mapas offline são diferentes entre SDKs. Uma interface que tenta cobrir tudo vira o mínimo denominador comum. Cubra o que as telas usam hoje.

**Follow-ups prováveis:**
- *Onde fica a chave do provedor?* → `TestStyles.kt` já teve uma chave do Protomaps escrita no código; hoje ela vem de `protomaps.key` no `local.properties`, via `BuildConfig`. A antiga continua no histórico do Git, então precisa ser trocada no provedor. Qualquer chave no APK pode ser extraída, então a proteção real é restringi-la no provedor (por app, com cota) ou passar por um servidor próprio. Tirá-la do repositório ajuda na troca e na separação por ambiente.
- *Como fazer a migração de quatro telas copiadas?* → criar o componente, migrar uma tela de baixo risco, comparar falhas e tempo de carga e só então migrar o resto e ligar a regra de arquitetura.

**O que diferencia uma resposta staff:** decidir com medição, conhecer as restrições reais do SDK antes de propor "mover para background" e limitar a abstração ao que paga o próprio custo.

🛠️ Exemplo: [`CustomApplication.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/CustomApplication.kt) e [`TestStyles.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/maplibre/data/local/TestStyles.kt) (Home → Maps → MapLibre → Map Libre Load From Json).

---

### 18. [Staff] Code review: o que está errado nesta tela de mapa?

Trecho reduzido que junta problemas de versões atuais e anteriores de [`SimpleMapLibreScreen.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/maplibre/presentation/screen/SimpleMapLibreScreen.kt) e [`MapLibreFromJsonScreen.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/maplibre/presentation/screen/MapLibreFromJsonScreen.kt):

```kotlin
@Composable
fun MapScreen(modifier: Modifier, mapView: MapView) {
    val lifecycleOwner = LocalLifecycleOwner.current
    var hasError by remember { mutableStateOf(false) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> mapView.onStart()
                Lifecycle.Event.ON_RESUME -> mapView.onResume()
                Lifecycle.Event.ON_PAUSE -> mapView.onPause()
                Lifecycle.Event.ON_STOP -> mapView.onStop()
                Lifecycle.Event.ON_DESTROY -> mapView.onDestroy()
                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            mapView.onDestroy()
        }
    }

    mapView.getMapAsync { map ->
        map.cameraPosition = CameraPosition.Builder()
            .target(LatLng(-23.5053423, -46.3602821)).zoom(4.0).build()
        try {
            map.setStyle(Style.Builder().fromUri(STYLE_URL))
        } catch (_: Exception) {
            hasError = true
        }
    }

    Scaffold(modifier = modifier) { paddingValues ->
        AndroidView(factory = { mapView }, modifier = modifier.padding(paddingValues))
        if (hasError) MapUnavailableNotice()
    }
}
```

**Problemas:**

1. **`getMapAsync` na composição.** Cada recomposição reposiciona a câmera e recarrega o estilo (pergunta 4; já corrigido em `SimpleMapLibreScreen.kt`).
2. **Ciclo de vida incompleto na saída.** `onDestroy()` pode rodar duas vezes e, se o composable sair com a `Activity` ativa, roda sem `onPause()`/`onStop()` (pergunta 3).
3. **Erro assíncrono tratado com `try/catch`.** A falha de rede não passa por ali; o aviso não aparece (pergunta 11).
4. **Câmera não é preservada.** A posição é um literal; girar o aparelho leva o usuário de volta ao início (perguntas 6 a 9).
5. **`modifier` reutilizado no filho.** O padding externo é aplicado duas vezes (pergunta 13).

**Versão corrigida** (usa `MapLifecycleDriver` da pergunta 3, `awaitMap` e `cameraIdle` da pergunta 5 e o `MapCameraStateSaver` de cinco campos da pergunta 9):

```kotlin
@Composable
fun MapScreen(styleUri: String, modifier: Modifier = Modifier) {
    var camera by rememberSaveable(stateSaver = MapCameraStateSaver) {
        mutableStateOf(MapCameraState(-23.5053423, -46.3602821, zoom = 4.0, bearing = 0.0, tilt = 0.0))
    }
    var hasError by remember(styleUri) { mutableStateOf(false) }

    Scaffold(modifier = modifier) { paddingValues ->
        Box(Modifier.fillMaxSize().padding(paddingValues)) {
            MapLibreView(
                initialCamera = { camera },
                styleUri = styleUri,
                onCameraSettled = { camera = it },
                onLoadFailed = { hasError = true },
                modifier = Modifier.fillMaxSize(),
            )
            if (hasError) MapUnavailableNotice(Modifier.align(Alignment.Center))
        }
    }
}

@Composable
fun MapLibreView(
    initialCamera: () -> MapCameraState,
    styleUri: String,
    onCameraSettled: (MapCameraState) -> Unit,
    onLoadFailed: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    // Um ciclo de vida novo pede um mapa novo: o anterior é destruído no onDispose.
    val mapView = remember(lifecycle) { MapView(context) }
    var map by remember(mapView) { mutableStateOf<MapLibreMap?>(null) }
    val currentOnSettled by rememberUpdatedState(onCameraSettled)
    val currentOnFailed by rememberUpdatedState(onLoadFailed)

    DisposableEffect(mapView) {
        val onFail = MapView.OnDidFailLoadingMapListener { currentOnFailed(it) }
        val driver = MapLifecycleDriver(
            mapView = mapView,
            beforeStop = { map?.let { currentOnSettled(it.cameraPosition.toState()) } },
        )
        mapView.addOnDidFailLoadingMapListener(onFail)
        lifecycle.addObserver(driver)
        onDispose {
            lifecycle.removeObserver(driver)
            mapView.removeOnDidFailLoadingMapListener(onFail)
            driver.release()
        }
    }

    LaunchedEffect(mapView) {
        val ready = mapView.awaitMap()
        ready.cameraPosition = initialCamera().toCameraPosition()
        map = ready
        ready.cameraIdle().collect { currentOnSettled(it.toState()) }
    }

    LaunchedEffect(map, styleUri) {
        map?.setStyle(Style.Builder().fromUri(styleUri))
    }

    key(mapView) {
        AndroidView(factory = { mapView }, modifier = modifier)
    }
}

private fun MapCameraState.toCameraPosition(): CameraPosition = CameraPosition.Builder()
    .target(LatLng(latitude, longitude)).zoom(zoom).bearing(bearing).tilt(tilt).build()

private fun CameraPosition.toState() = MapCameraState(
    latitude = target?.latitude ?: 0.0,
    longitude = target?.longitude ?: 0.0,
    zoom = zoom,
    bearing = bearing,
    tilt = tilt,
)
```

O que mudou: a tela não recebe mais um `MapView`, então ninguém de fora precisa conhecer o contrato dele; o encerramento segue a ordem certa e acontece uma vez; trocar `styleUri` recarrega só o estilo, sem mexer na câmera; a falha vem do ouvinte. A câmera inicial é passada como lambda para ser lida só dentro do efeito, o que evita recompor a tela a cada parada do mapa.

O trecho é didático e não foi compilado no projeto. Dois pontos a melhorar antes de usar em produção: `toState()` troca um alvo nulo por (0, 0), quando o melhor é não gravar nada, como as telas atuais fazem; e faltam o estado de carregamento e o "tentar de novo".

**Follow-ups prováveis:**
- *Qual problema você corrigiria primeiro?* → o 1 e o 4, que o usuário sente a cada uso. O 2 vem antes de qualquer migração para navegação única.
- *Quais desses uma ferramenta pegaria?* → reutilizar `modifier` pode virar regra de lint. Os demais pedem teste (rotação, modo avião) ou o componente único que torna o erro difícil de escrever.

**O que diferencia uma resposta staff:** ordenar por impacto no usuário, corrigir a causa (contrato do SDK espalhado pelas telas) e não só os sintomas, e declarar o que a correção ainda não cobre.

🛠️ Exemplo: `SimpleMapLibreScreen` em [`SimpleMapLibreScreen.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/maplibre/presentation/screen/SimpleMapLibreScreen.kt) (Home → Maps → MapLibre → Simple Map Libre View) e `MapLibreLoadFromJsonScreen` em [`MapLibreFromJsonScreen.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/maplibre/presentation/screen/MapLibreFromJsonScreen.kt) (Home → Maps → MapLibre → Map Libre Load From Json).

---

**Pergunta-síntese para treinar em voz alta:** *"Seu app de entregas tem quatro telas com mapa, cada uma na própria `Activity` e com o código de ciclo de vida copiado. A empresa quer navegação única em Compose. Usuários reclamam que o mapa volta ao início quando giram o aparelho e que, sem rede, veem uma tela vazia; o time suspeita de vazamento ao abrir e fechar o mapa. Diga quem é o dono da `View`, da câmera e do estilo, o que entra no estado salvo e em que momento, como o mapa é encerrado em cada caminho de saída, como o erro assíncrono chega à tela, quando a permissão de localização é pedida, o que roda na JVM e o que exige aparelho, e que métricas mostram que a migração deu certo."*
