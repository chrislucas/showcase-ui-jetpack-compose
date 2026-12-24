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

Módulo único (`app`), organizado por feature: cada **tópico** é uma pasta em `feature/`, e os tópicos são
agrupados em **categorias** na Home. As regras são verificadas por testes com Konsist. Detalhes, e o passo a
passo para criar um tópico ou um lab, em [`ARQUITETURA.md`](ShowcaseJetpackCompose/ARQUITETURA.md).

```
ShowcaseJetpackCompose/
├── ARQUITETURA.md
├── docs/<categoria>/            README + perguntas e respostas (sênior → staff)
├── docs/labs/<lab>/             uma pasta por laboratório
├── docs/geral/                  notas que não são de uma categoria
└── app/src/
    ├── main/kotlin/…/core/      designsystem, ui, navigation, datastore, di, common
    ├── main/kotlin/…/feature/   <topico>/ e labs/<lab>/
    ├── test/                    unitários, navegação, catálogo e regras de arquitetura
    ├── androidTest/             instrumentados
    └── screenshotTest/          screenshots de previews
```

Navegação: **Home (categorias) → tópicos → galeria de exemplos ou Activity**.

## Categorias

| Categoria | Documentação | Perguntas e respostas |
|---|---|---|
| **Foundation**: Blocos básicos de layout: Box, Column, Row, Spacer e Grid | [README](ShowcaseJetpackCompose/docs/foundation/README.md) | [Q&A](ShowcaseJetpackCompose/docs/foundation/02_perguntas_e_respostas.md) |
| **Layouts**: Listas, fluxo, layouts adaptativos, medidas intrínsecas e layouts customizados | [README](ShowcaseJetpackCompose/docs/layouts/README.md) | [Q&A](ShowcaseJetpackCompose/docs/layouts/02_perguntas_e_respostas.md) |
| **Components**: Componentes do Material 3 | [README](ShowcaseJetpackCompose/docs/components/README.md) | [Q&A](ShowcaseJetpackCompose/docs/components/02_perguntas_e_respostas.md) |
| **Text**: Estilo, tamanho automático e quebra de linha | [README](ShowcaseJetpackCompose/docs/text/README.md) | [Q&A](ShowcaseJetpackCompose/docs/text/02_perguntas_e_respostas.md) |
| **Text input**: TextFieldState, transformações de entrada e saída, campos seguros | [README](ShowcaseJetpackCompose/docs/textinput/README.md) | [Q&A](ShowcaseJetpackCompose/docs/textinput/02_perguntas_e_respostas.md) |
| **Gestures**: Toque, clique, pressionar e resposta háptica | [README](ShowcaseJetpackCompose/docs/gestures/README.md) | [Q&A](ShowcaseJetpackCompose/docs/gestures/02_perguntas_e_respostas.md) |
| **Modifiers**: Modifiers customizados e Indication com Modifier.Node | [README](ShowcaseJetpackCompose/docs/modifiers/README.md) | [Q&A](ShowcaseJetpackCompose/docs/modifiers/02_perguntas_e_respostas.md) |
| **Animation**: Spring, easing, APIs de baixo nível e vetores animados | [README](ShowcaseJetpackCompose/docs/animation/README.md) | [Q&A](ShowcaseJetpackCompose/docs/animation/02_perguntas_e_respostas.md) |
| **Graphics**: Formas, gradientes em malha e blur | [README](ShowcaseJetpackCompose/docs/graphics/README.md) | [Q&A](ShowcaseJetpackCompose/docs/graphics/02_perguntas_e_respostas.md) |
| **Images**: Carregamento de imagens e ImageVector × painterResource | [README](ShowcaseJetpackCompose/docs/images/README.md) | [Q&A](ShowcaseJetpackCompose/docs/images/02_perguntas_e_respostas.md) |
| **State**: remember, rememberSerializable, derivedStateOf e o sistema de snapshots | [README](ShowcaseJetpackCompose/docs/state/README.md) | [Q&A](ShowcaseJetpackCompose/docs/state/02_perguntas_e_respostas.md) |
| **Maps**: Mapas com MapLibre | [README](ShowcaseJetpackCompose/docs/maps/README.md) | [Q&A](ShowcaseJetpackCompose/docs/maps/02_perguntas_e_respostas.md) |
| **Previews**: Anotações de multi-preview | [README](ShowcaseJetpackCompose/docs/previews/README.md) | [Q&A](ShowcaseJetpackCompose/docs/previews/02_perguntas_e_respostas.md) |
| **Laboratório**: Estudos livres: ideias e testes de coisas da documentação | [README](ShowcaseJetpackCompose/docs/labs/README.md) | [Q&A](ShowcaseJetpackCompose/docs/labs/02_perguntas_e_respostas.md) |

## Como executar

Pré-requisitos: Android Studio recente, JDK 17 e um SDK compatível (compileSdk 37.1, minSdk 24).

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
