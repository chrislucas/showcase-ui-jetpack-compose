# Showcase UI Jetpack Compose

Um aplicativo Android que funciona como uma vitrine (showcase) interativa dos componentes
e conceitos do toolkit **Jetpack Compose**. O projeto reúne, em um único app navegável,
exemplos práticos de componentes de UI, layouts, gerenciamento de estado, gestos e APIs
modernas do Compose — servindo como laboratório de estudos e material de referência.

## Propósito

- Explorar e documentar na prática todos os componentes do toolkit Jetpack Compose.
- Servir de referência rápida para padrões de UI (Material 3, layouts adaptativos, estado, etc.).
- Experimentar APIs recentes do ecossistema Android: Navigation 3, `TextFieldState`,
  `rememberSerializable`, layouts adaptativos (`ListDetailPaneScaffold`), snapshot system,
  animações e gráficos (`graphics-shapes`).
- Apoiar preparação técnica (o repositório vive sob `android-interviews`), com exemplos
  isolados e previews para cada conceito.

## Principais tecnologias

| Área | Tecnologia |
|------|------------|
| Linguagem | Kotlin 2.4.10 (JVM toolchain 17) |
| Build | Android Gradle Plugin 9.5.0-alpha10, Gradle Kotlin DSL, catálogo de versões (`libs.versions.toml`), `buildSrc` |
| UI | Jetpack Compose + Material 3 (via Compose BOM) |
| Navegação | Jetpack Navigation 3 (`navigation3-runtime` / `navigation3-ui`) |
| Estado / Dados | DataStore Preferences, Room, ViewModel, Coroutines/Flow |
| Rede | Retrofit, OkHttp, Moshi, Coil (carregamento de imagens) |
| Adaptativo | `material3-adaptive`, window size class, CameraX, Accompanist Permissions |
| Qualidade | detekt (+ compose-rules), ktlint, Robolectric, Compose UI Test, Screenshot Testing, MockK |

## Arquitetura

O projeto é um módulo único de aplicação (`app`) organizado por **feature/conceito**, com uma
separação clara entre a casca de navegação e o catálogo de exemplos.

- **Camada de entrada** — `MainActivity` habilita edge-to-edge e define o conteúdo com
  `MainScreen`.
- **Casca de navegação (shell)** — `MainScreen` monta o `ModalNavigationDrawer` + `Scaffold`
  + `TopAppBar` e usa o **Navigation 3** (`NavDisplay` / `rememberNavBackStack`) para alternar
  entre as categorias definidas em `navigation/Destination.kt` (`Components`, `FoundationLayout`,
  `LayoutApp`, `TouchAndInput`, `Settings`).
- **Telas de categoria** — `ui/screens/CategoryScreens.kt` agrupa exemplos em listas de
  `ExampleModel` e os renderiza através do componente reutilizável `ExampleGallery`.
  `SettingsScreen` controla tema (claro/escuro) e cor primária.
- **Catálogo de exemplos** — `ui/examples/**` contém dezenas de composables independentes,
  cada um demonstrando um conceito (botões, cards, layouts, gestos, text fields, animações,
  snapshot state, etc.). Cada exemplo tende a ter `@Preview` próprio.
- **Tema** — `ui/theme/**` define esquema de cores dinâmico/estático, tipografia e opções de tema.
- **Persistência de preferências** — `data/SettingsStore.kt` usa **DataStore** para guardar
  modo escuro e índice da cor do tema, expostos como `Flow` e coletados reativamente na UI.
- **Infra de build** — `buildSrc` fornece um plugin Gradle customizado (`com.br.customplugin`);
  a qualidade de código é garantida por detekt/ktlint com baseline e configuração em `config/detekt`.

Fluxo de dados (preferências → UI):

```
SettingsStore (DataStore)  ──Flow──►  MainScreen (collectAsState)  ──►  ShowcaseJetpackComposeTheme
        ▲                                        │
        └────────── setDarkMode / setThemeColor ─┘  (via SettingsScreen)
```

Fluxo de navegação:

```
Drawer item  ──►  backStack (Navigation 3)  ──►  NavDisplay/entryProvider  ──►  *Screen()  ──►  ExampleGallery(List<ExampleModel>)
```

## Hierarquia de arquivos

```
showcase-ui-jetpack-compose/
├── README.md
└── ShowcaseJetpackCompose/                 # Raiz do projeto Gradle
    ├── build.gradle.kts                     # Build raiz
    ├── settings.gradle.kts
    ├── gradle.properties
    ├── gradle/
    │   └── libs.versions.toml               # Catálogo de versões (dependências/plugins)
    ├── buildSrc/                            # Lógica de build + plugin Gradle customizado
    │   └── src/main/kotlin/GreetingPlugin.kt
    ├── config/
    │   └── detekt/                          # detekt.yml + baseline.xml
    ├── docs/                                # Notas de estudo e arquitetura
    │   ├── breadcrumbs_and_gallery_architecture.md
    │   ├── saved_state_handle_textfieldstate_approaches.md
    │   ├── remember_serializable_differences.md
    │   └── mvvm_vs_mvi ...
    └── app/
        ├── build.gradle.kts                 # Build do módulo app (deps, detekt, screenshot test)
        └── src/
            ├── main/
            │   ├── AndroidManifest.xml
            │   ├── res/                      # Recursos (strings, cores, ícones, temas, xml)
            │   └── java/com/br/showcasejetpackcompose/
            │       ├── MainActivity.kt       # Ponto de entrada (edge-to-edge + setContent)
            │       ├── navigation/
            │       │   └── Destination.kt    # Rotas (NavKey) do Navigation 3
            │       ├── data/
            │       │   └── SettingsStore.kt  # Preferências via DataStore
            │       └── ui/
            │           ├── MainScreen.kt     # Shell: Drawer + Scaffold + NavDisplay
            │           ├── theme/            # Cores, tipografia, temas
            │           │   ├── ShoeCaseTheme.kt
            │           │   ├── Theme.kt
            │           │   ├── Type.kt
            │           │   ├── Color.kt
            │           │   └── ThemeConfig.kt
            │           ├── screens/
            │           │   ├── CategoryScreens.kt  # Telas de categoria (listas de ExampleModel)
            │           │   └── SettingsScreen.kt   # Tema/cor
            │           ├── components/
            │           │   └── ExampleGallery.kt   # Galeria reutilizável de exemplos
            │           ├── utils/            # ModifierExtension, MaterialColors
            │           ├── multiplespreviews/ # Variações de @Preview
            │           └── examples/         # Catálogo de exemplos (≈130 arquivos .kt)
            │               ├── ExampleModel.kt
            │               ├── foundation/   # Box, Column, Row, Spacer, Grid, menus
            │               ├── layouts/      # Flow, Adaptive, Constraints, Intrinsics, custom
            │               ├── components/   # Buttons, Cards, Chips, Dialog, Sliders,
            │               │                 #   BottomSheets, NavigationDrawer/Rail,
            │               │                 #   DatePicker/TimePicker, animação, imagens...
            │               ├── input/        # Gestos, clickable, text fields (state, transformações)
            │               ├── runtime/      # remember, rememberSerializable, lifespan de estado
            │               ├── states/       # Snapshot system (list/map)
            │               ├── graphics/     # Shapes (graphics-shapes)
            │               └── google/       # Snippets de estudo oficiais
            ├── test/                         # Testes unitários (JUnit, Robolectric)
            ├── androidTest/                  # Testes instrumentados (Espresso, Compose UI Test, MockK)
            └── screenshotTest/               # Testes de screenshot (Compose Preview Screenshot Testing)
```

> O catálogo em `ui/examples/` contém cerca de 130 arquivos Kotlin, cada um isolando um
> componente ou conceito do Compose com seus respectivos `@Preview`.

## Como executar

Pré-requisitos: Android Studio recente, JDK 17 e um SDK compatível (compileSdk 37, minSdk 24).

```bash
cd ShowcaseJetpackCompose

# Compilar
./gradlew assembleDebug

# Instalar em um dispositivo/emulador conectado
./gradlew installDebug

# Qualidade de código
./gradlew detekt
./gradlew ktlintCheck

# Testes
./gradlew testDebugUnitTest            # unitários (JUnit/Robolectric)
./gradlew validateDebugScreenshotTest  # screenshot tests
```

## Estrutura de navegação do app

O menu lateral (drawer) expõe as categorias principais:

- **Components** — componentes Material 3 (botões, cards, chips, …).
- **Foundation Layout** — primitivos de layout (Box, Column, Row, Spacer, Grid).
- **Layout App** — layouts de aplicação (listas, flow, adaptativo, intrinsic size).
- **Touch and Input** — gestos e entrada (tap, double tap, long press, drag).
- **Settings** — alternância de tema (claro/escuro) e cor primária, persistidos via DataStore.
