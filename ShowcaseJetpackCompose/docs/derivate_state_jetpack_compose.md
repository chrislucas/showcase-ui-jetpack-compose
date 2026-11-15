```
Vamos construir um projeto prático em jetpack compose para ficar claro e
didatico quando usar derivedStateOf, derivedStateOf, remember(key), snapshotFlow.
``


## Referêncoas

```
https://gemini.google.com/app/d55ca1e7948f2840
Segue os links de referência
https://composables.com/blog/state
https://proandroiddev.com/deep-dive-into-derivedstateof-and-comparison-with-remember-key-d8469602676
https://developer.android.com/develop/ui/compose/performance/bestpractices
https://developer.android.com/develop/ui/compose/performance.

Adicione esses conceitos que ja foram explicados ao projeto.

Seguir essa arquitetura da imagem: MVVM, com sealed classes para UiState,
e sealed interfaces para effect e events, com um interpreter na(s) ViewModel(s).

Antes de implementar qualquer codigo mande-me sugestões de projetos.
Após eu escolher um para seguirmos quero uma diagrama da arquitetura com um diagrama da
hierarquia de pastas conforme a arquitetura escolhida.
```


+---------------------------------------------------------------------------------------------------+
|                                   PRESENTATION LAYER (MVVM)                                       |
|                                                                                                   |
|  +---------------------------------------------------------------------------------------------+  |
|  | COMPOSE SCREEN & COMPONENTS (InspectorScreen.kt)                                            |  |
|  |                                                                                             |  |
|  |  1. remember { derivedStateOf { listState.firstVisibleItemIndex > 0 } }                     |  |
|  |     -> Alta frequência (Scroll) para Baixa frequência (Boolean do botão "Voltar ao Topo")   |  |
|  |                                                                                             |  |
|  |  2. remember(alertThreshold) { derivedStateOf { errorCount > alertThreshold } }             |  |
|  |     -> Combina parâmetro externo não-State (key) com State reativo de alta frequência       |  |
|  |                                                                                             |  |
|  |  3. remember(packet.id, isHexMode) { formatPayload(packet, isHexMode) }                     |  |
|  |     -> Cálculo custoso 1-para-1 (recalcula apenas quando a chave muda, sem derivedStateOf)  |  |
|  |                                                                                             |  |
|  |  4. Variável Calculada Simples: val headerTitle = "${packet.protocol} • ${packet.ip}"       |  |
|  |     -> Cálculo barato 1-para-1 (sem remember e sem derivedStateOf)                          |  |
|  |                                                                                             |  |
|  |  5. Deferred State Read: Modifier.offset { IntOffset(0, scrollOffset()) }                   |  |
|  |     -> Lê o estado na fase de Layout/Draw, pulando a fase de Composição                     |  |
|  +---------------------------------------------------------------------------------------------+  |
|                  |                                        ^                        ^              |
|     Dispara      | UiEvent (Sealed Interface)             | Coleta                 | Coleta       |
|     Ações        | interpret(event)                       | UiState                | UiEffect     |
|                  v                                        | (Sealed Class)         | (One-off)    |
|  +---------------------------------------------------------------------------------------------+  |
|  | VIEWMODEL + EVENT INTERPRETER (InspectorViewModel.kt)                                       |  |
|  |                                                                                             |  |
|  |  * Interpreter: fun onEvent(event: InspectorEvent) -> Roteia ações para UseCases/States     |  |
|  |                                                                                             |  |
|  |  6. var searchQuery by mutableStateOf("")                                                   |  |
|  |     -> Mantém o cursor do TextField sincronizado sem engasgos (síncrono com a UI)           |  |
|  |                                                                                             |  |
|  |  7. val isRegexValid by derivedStateOf { ... } (Sem remember na ViewModel!)                 |  |
|  |     -> Valida a sintaxe do filtro de busca de forma síncrona e preguiçosa (lazy)            |  |
|  |                                                                                             |  |
|  |  8. snapshotFlow { searchQuery }.debounce(300).distinctUntilChanged()                       |  |
|  |     -> Converte o State do Compose em Kotlin Flow para aplicar operadores assíncronos       |  |
|  |                                                                                             |  |
|  |  9. StateFlow.map / combine + flowOn(Dispatchers.Default) + stateIn(WhileSubscribed(5000))  |  |
|  |     -> Filtra milhares de pacotes e calcula estatísticas em Background Thread               |  |
|  +---------------------------------------------------------------------------------------------+  |
+---------------------------------------------------|-----------------------------------------------+
                                                    | Chama UseCases / Coleta Flows
                                                    v
+---------------------------------------------------------------------------------------------------+
|                                        DOMAIN LAYER                                               |
|                                                                                                   |
|  +------------------------------+  +-------------------------------+  +------------------------+  |
|  | USE CASES                    |  | DOMAIN MODELS (@Immutable)    |  | REPOSITORY INTERFACE   |  |
|  | - ObservePacketStreamUseCase |  | - NetworkPacket               |  | - PacketRepository     |  |
|  | - FilterPacketsUseCase       |  | - PacketMetrics               |  |                        |  |
|  | - ExportLogsUseCase          |  | - ProtocolType / LogSeverity  |  |                        |  |
|  +------------------------------+  +-------------------------------+  +------------------------+  |
+-----------------------------------------------------------------------------------^---------------+
                                                                                    | Implementa
+-----------------------------------------------------------------------------------|---------------+
|                                         DATA LAYER                                |               |
|                                                                                   |               |
|  +------------------------------+  +-------------------------------+  +------------------------+  |
|  | DATA SOURCE (Remote/Sim)     |  | MAPPERS (DTO <-> Domain)      |  | REPOSITORY IMPL        |  |
|  | - LivePacketGeneratorSource  |->| - PacketMapper                |->| - PacketRepositoryImpl |  |
|  |   (Emite pacotes a cada 80ms)|  |                               |  |                        |  |
|  +------------------------------+  +-------------------------------+  +------------------------+  |
+---------------------------------------------------------------------------------------------------+

app/
├── core/                                      # Componentes compartilhados e reutilizáveis[cite: 1]
│   ├── designsystem/                          # Theme, Typography, Colors, Components[cite: 1]
│   │   ├── Theme.kt
│   │   └── Color.kt
│   ├── ui/                                    # Base UI components, extensions[cite: 1]
│   │   ├── RecompositionHighlighter.kt        # Modifier didático que exibe contagem/borda de recomposição
│   │   └── CollectAsEffect.kt                 # Extensão utilitária para coletar UiEffect com segurança de ciclo de vida
│   ├── navigation/                            # NavHost, Destinations, Navigator[cite: 1]
│   │   └── AppNavHost.kt
│   ├── datastore/                             # DataStore preferences (ex: limite de alerta padrão)[cite: 1]
│   │   └── InspectorPreferences.kt
│   └── common/                                # Utils, Constants, Extensions, Resources[cite: 1]
│       └── DispatcherProvider.kt              # Injeção de Dispatchers (Main, Default, IO) para facilitar testes
│
├── feature/                                   # Módulos/Pacotes de features separados por domínio[cite: 1]
│   └── inspector/                             # Feature: Live Log & Network Inspector
│       ├── data/                              # Data Layer[cite: 1]
│       │   ├── remote/                        # APIs, DTOs, gerador contínuo de pacotes[cite: 1]
│       │   │   ├── PacketDto.kt
│       │   │   └── LivePacketDataSource.kt
│       │   ├── mapper/                        # Mappers (DTO <-> Domain)[cite: 1]
│       │   │   └── PacketMapper.kt
│       │   └── repository/                    # Implementações dos repositórios[cite: 1]
│       │       └── PacketRepositoryImpl.kt
│       │
│       ├── domain/                            # Domain Layer[cite: 1]
│       │   ├── model/                         # Modelos de Domínio (Estáveis para o Compose Compiler)[cite: 1]
│       │   │   ├── NetworkPacket.kt
│       │   │   ├── PacketMetrics.kt
│       │   │   └── ProtocolFilter.kt
│       │   ├── repository/                    # Interfaces dos Repositórios[cite: 1]
│       │   │   └── PacketRepository.kt
│       │   └── usecase/                       # Regras de Negócio (Use Cases)[cite: 1]
│       │       ├── ObservePacketStreamUseCase.kt
│       │       ├── FilterPacketsUseCase.kt
│       │       └── ExportLogsUseCase.kt
│       │
│       └── presentation/                      # Presentation Layer - MVVM[cite: 1]
│           ├── state/                         # UI State (ViewModel State)[cite: 1]
│           │   └── InspectorUiState.kt        # Sealed Class (Loading, ActiveStream, Empty, Error)
│           ├── event/                         # UI Events (User Actions)[cite: 1]
│           │   └── InspectorUiEvent.kt        # Sealed Interface (UpdateQuery, ToggleStream, SelectPacket...)
│           ├── effect/                        # One-off Effects (Navigation, Toast/Snackbar)[cite: 1]
│           │   └── InspectorUiEffect.kt       # Sealed Interface (ShowSnackbar, ScrollToTop, NavigateToDetail)
│           ├── viewmodel/                     # ViewModels + Event Interpreter[cite: 1]
│           │   ├── InspectorEventInterpreter.kt # Contrato funcional do Interpreter
│           │   └── InspectorViewModel.kt      # Implementa snapshotFlow, derivedStateOf e StateFlow.map
│           ├── component/                     # Componentes de UI reutilizáveis e isolados[cite: 1]
│           │   ├── SearchAndFilterBar.kt      # Lê mutableStateOf + derivedStateOf da ViewModel
│           │   ├── ErrorThresholdBanner.kt    # Demonstra remember(threshold) { derivedStateOf { ... } }
│           │   ├── PacketRowItem.kt           # Demonstra estabilidade (@Immutable) e variável simples
│           │   └── PacketPayloadInspector.kt  # Demonstra remember(packetId, isHex) para cálculo 1-para-1
│           └── screen/                        # Jetpack Compose Screens (Views)[cite: 1]
│               └── InspectorScreen.kt         # Demonstra remember { derivedStateOf } no LazyListState
│
└── buildSrc/                                  # Configurações de build e dependências[cite: 1]