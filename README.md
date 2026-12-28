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

### Regra: `domain` é Kotlin puro

A pasta `domain/` guarda as regras do estudo: modelos, cálculos, casos de uso e interfaces de repositório. Nenhum
arquivo dela pode importar `android.*`, `androidx.*` (o que inclui o Compose) ou `com.google.android.*`.

- **Por quê:** a lógica pode ser testada com JUnit simples, sem Robolectric nem emulador, e não muda quando a UI muda.
- **O que fazer no lugar:** use tipos do Kotlin em `domain` e converta em `presentation` ou `data`.

```kotlin
// Errado: feature/labs/meulab/domain/model/Particle.kt
import androidx.compose.ui.graphics.Color
data class Particle(val color: Color)

// Certo: o domain guarda o valor, e presentation converte com Color(particle.argb)
data class Particle(val argb: Long)
```

`domain/` é opcional: a maioria dos labs só tem `presentation/`. A regra é o teste `domainIsPureKotlin`, em
`ArchitectureRules.kt`. Ela lê os `import`; uma classe usada pelo nome completo no meio do código não é detectada.

## Como adicionar um lab sem quebrar o projeto

O exemplo cria o lab `meulab`. O nome da pasta usa só letras minúsculas e números, sem `_` nem `-`.
Os caminhos partem de `ShowcaseJetpackCompose/`, e o código fica em
`app/src/main/kotlin/com/br/showcasejetpackcompose/`.

**1. Crie o exemplo** em `feature/labs/meulab/presentation/component/MeuLabSample.kt`:

```kotlin
package com.br.showcasejetpackcompose.feature.labs.meulab.presentation.component

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
fun MeuLabSample(modifier: Modifier = Modifier) {
    Text("Meu lab", modifier = modifier)
}
```

**2. Crie o registro** em `feature/labs/meulab/presentation/catalog/MeuLabTopic.kt`. O `id` é o nome da pasta:

```kotlin
package com.br.showcasejetpackcompose.feature.labs.meulab.presentation.catalog

import com.br.showcasejetpackcompose.core.ui.ExampleModel
import com.br.showcasejetpackcompose.core.ui.Topic
import com.br.showcasejetpackcompose.feature.labs.meulab.presentation.component.MeuLabSample

val meuLabTopic = Topic(
    id = "meulab",
    title = "Meu lab",
    examples = listOf(
        ExampleModel(
            title = "Meu Lab Sample",
            description = "MeuLabSample.kt",
            content = { MeuLabSample() },
        ),
    ),
)
```

**3. Ligue o lab à Home:** em `core/navigation/Catalog.kt`, importe `meuLabTopic` e acrescente-o à categoria `labs`.

**4. Documente:** copie `docs/labs/_modelo/` para `docs/labs/meulab/`, preencha o `README.md` e acrescente o lab à
tabela de `docs/labs/README.md`.

**5. Valide:**

```bash
./gradlew :app:validateArchitecture
```

Cuidados conforme o que o lab tiver:

| Se o lab tiver… | Faça assim |
|---|---|
| Activity | Coloque em `presentation/screen/`, declare no `AndroidManifest.xml` e liste em `activities` do `Topic` |
| ViewModel | Coloque em `presentation/viewmodel/` |
| Lógica sem UI | Coloque em `domain/{model,repository,engine,usecase}`, só com Kotlin puro |
| Código de outro lab ou tópico | Não importe: mova o que é compartilhado para `core/` |
| Cores ou tema | Use `core/designsystem`; não crie `Theme.kt`, `Color.kt` nem `Type.kt` |
| Só anotações, sem exemplo que rode | Liste os arquivos em `notes` do `Topic` |
| Testes próprios | Coloque em `app/src/test/kotlin/…/feature/labs/meulab/` e rode `./gradlew :app:testDebugUnitTest` |

### Lab que abre uma Activity

Use uma Activity quando o estudo precisa de uma tela fora da navegação da Home: ciclo de vida real (rotação,
background, "Não manter atividades"), tema ou janela próprios (translúcida, por exemplo) ou `setContent` isolado.
Ao tocar no item, a navegação empilha um `ActivityDestination`, que dispara o `Intent` e sai da pilha. Assim, o
"voltar" da Activity cai de novo no tópico.

Siga os passos 1 a 5 acima e acrescente estes três.

**A. Crie a Activity** em `feature/labs/meulab/presentation/screen/MeuLabActivity.kt`. O nome termina em `Activity`,
e o tema vem de `core/designsystem`:

```kotlin
package com.br.showcasejetpackcompose.feature.labs.meulab.presentation.screen

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import com.br.showcasejetpackcompose.core.designsystem.ShowcaseJetpackComposeTheme
import com.br.showcasejetpackcompose.feature.labs.meulab.presentation.component.MeuLabSample

class MeuLabActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ShowcaseJetpackComposeTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    MeuLabSample(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}
```

**B. Declare a Activity** em `app/src/main/AndroidManifest.xml`, dentro de `<application>`:

```xml
<activity
    android:name=".feature.labs.meulab.presentation.screen.MeuLabActivity"
    android:exported="false"
    android:theme="@style/Theme.ShowcaseJetpackCompose"
    android:windowSoftInputMode="adjustResize" />
```

- `android:name` deve ser o **primeiro atributo** e usar o nome **relativo** (começando por `.`). O `CatalogTest` lê
  o manifesto com uma regex que só reconhece esse formato. Com o nome completo ou outro atributo antes, a Activity
  não é encontrada no manifesto e o teste falha.
- `exported="false"` basta: o app abre a Activity pelo nome da classe, com um `Intent` explícito. Só use `true`, com
  `<intent-filter>`, se ela precisar ser aberta de fora do app (por `adb shell am start`, por exemplo).

**C. Liste a Activity** em `activities` do `Topic`:

```kotlin
import com.br.showcasejetpackcompose.core.ui.ActivityLink
import com.br.showcasejetpackcompose.feature.labs.meulab.presentation.screen.MeuLabActivity

val meuLabTopic = Topic(
    id = "meulab",
    title = "Meu lab",
    examples = listOf(/* opcional: o lab pode ter só Activities */),
    activities = listOf(
        ActivityLink(title = "Meu lab em Activity", activity = MeuLabActivity::class),
    ),
)
```

Na documentação do passo 4, preencha a tabela "Activity (aberta por `ActivityDestination`)" do
`docs/labs/meulab/README.md`, que já vem no modelo.

O que quebra, e quem avisa:

| Erro | Sintoma | Quem pega |
|---|---|---|
| Activity no manifesto e fora de `activities` do `Topic` | Ela existe, mas não aparece na Home | `CatalogTest.everyActivityOfTheManifestIsReachableFromATopic` |
| Activity em `activities` e fora do manifesto | `ActivityNotFoundException` ao tocar no item | O mesmo teste, que compara as duas listas |
| `android:name` com o nome completo ou fora da primeira posição | O teste não reconhece a declaração | O mesmo teste |
| Activity fora de `presentation/screen/` | — | `ArchitectureTest` (`viewModelsAndActivitiesLiveInTheirFolders`) |
| Tema próprio do lab (`Theme.kt`, `Color.kt`) | — | `ArchitectureTest` |

Rode `./gradlew :app:validateArchitecture` antes de abrir o pull request. A task não abre a Activity: confira no
emulador se ela abre e se o "voltar" leva de novo ao tópico.

## Validação da arquitetura

`./gradlew :app:validateArchitecture` verifica o projeto inteiro, inclusive o lab novo. Não precisa de emulador.

| Teste | O que garante |
|---|---|
| `ArchitectureTest` | As 10 regras do Konsist: camadas, pacotes, dependências, `domain` puro, tema e lugar dos labs |
| `CatalogTest` | Todo tópico, lab e Activity do manifesto aparece na Home |
| `CatalogSmokeTest` | Todo exemplo do catálogo compõe sem lançar exceção |
| `DocsTest` | Toda categoria e todo lab têm documentação |

Se falhar, o terminal mostra a regra e o arquivo. O relatório completo fica em
`app/build/reports/tests/validateArchitecture/index.html`. Corrija o lab em vez de afrouxar a regra. Se a regra
precisar mudar, altere `ArchitectureRules.kt`, o contraexemplo em `app/src/test/antipatterns/` e o `ARQUITETURA.md`.

No GitHub, o workflow [`architecture.yml`](.github/workflows/architecture.yml) roda a mesma task em todo pull request
e em todo push na `main`. A task não substitui `testDebugUnitTest`, que roda todos os testes unitários.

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
./gradlew :app:validateArchitecture    # regras de arquitetura, catálogo e documentação
./gradlew testDebugUnitTest            # unitários (JUnit/Robolectric)
./gradlew validateDebugScreenshotTest  # screenshot tests
```
