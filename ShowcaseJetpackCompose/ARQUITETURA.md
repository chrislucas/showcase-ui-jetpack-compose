# ARQUITETURA — Showcase Jetpack Compose

> Segue a arquitetura dos laboratórios do kit `create-lab-handson` (`ARQUITETURA.md`): feature primeiro,
> `core/` compartilhado, Navigation 3 e DI manual. Aqui está só o que é **deste** projeto.

## 1. Estrutura

```
app/src/main/kotlin/com/br/showcasejetpackcompose/
├── CustomApplication.kt        cria o AppContainer e inicializa o MapLibre
├── MainActivity.kt             setContent { AppNavigation() }
├── core/
│   ├── designsystem/           o único tema do app
│   ├── ui/                     Category, Topic, ActivityLink, ExampleModel, ExampleGallery, slots
│   │   ├── preview/            anotações de multi-preview
│   │   └── sample/             peças usadas por exemplos de mais de um tópico
│   ├── navigation/             AppDestinations, AppNavigation, Catalog
│   ├── datastore/              SettingsStore
│   ├── di/                     AppContainer
│   └── common/                 modifiers, transformações, efeitos com ciclo de vida
└── feature/
    ├── home/  settings/        infraestrutura do app
    ├── <topico>/               um tópico = uma feature
    │   ├── presentation/{component,screen,viewmodel,state,event,effect}
    │   ├── presentation/catalog/<Topico>Topic.kt     registro do tópico
    │   └── domain/ · data/     só quando houver o que pôr nelas
    └── labs/<lab>/             um laboratório; mesma forma de um tópico
```

**Categoria não é pasta de código.** Ela agrupa tópicos na Home (`core/navigation/Catalog.kt`) e tem uma
pasta em `docs/<categoria>/`.

## 2. Navegação

```
HomeDestination → CategoryDestination(id) → TopicDestination(id) → ActivityDestination(className)
```

`ActivityDestination` dispara o `Intent` e sai da pilha: ao voltar da Activity, a pessoa cai no tópico.

## 3. Como adicionar um tópico

1. Crie `feature/<topico>/presentation/component/` com o exemplo.
2. Crie `feature/<topico>/presentation/catalog/<Topico>Topic.kt` com `val <topico>Topic = Topic(id = "<topico>", …)`.
   O `id` é o nome da pasta. Exemplos em `examples`, Activities em `activities`, arquivos só com anotações em `notes`.
3. Acrescente `<topico>Topic` à categoria em `core/navigation/Catalog.kt`.
4. Atualize `docs/<categoria>/README.md`.

Categoria nova: uma entrada em `Catalog.kt` e `docs/<categoria>/` com `README.md` e `02_perguntas_e_respostas.md`.

## 4. Como criar um lab

1. Crie `feature/labs/<lab>/`, com a mesma forma de um tópico, e o `presentation/catalog/<Lab>Topic.kt`.
2. Acrescente-o à categoria `labs` em `Catalog.kt`.
3. Copie `docs/labs/_modelo/` para `docs/labs/<lab>/` e preencha.
4. Acrescente o lab à tabela de `docs/labs/README.md`.
5. Rode `./gradlew :app:validateArchitecture`: os testes abaixo dizem o que faltou.

Passo a passo com código: [README do projeto](../README.md#como-adicionar-um-lab-sem-quebrar-o-projeto).

## 5. Regras verificadas por teste

`app/src/test/kotlin/…/architecture/` usa o [Konsist](https://docs.konsist.lemonappdev.com). Cada regra também
roda contra um contraexemplo de `app/src/test/antipatterns/` e tem de reprová-lo.

```bash
./gradlew :app:validateArchitecture
```

A task roda só os testes da tabela abaixo. Eles também fazem parte do `testDebugUnitTest`. No GitHub, o workflow
`.github/workflows/architecture.yml` roda a task em todo pull request e em todo push na `main`.
Relatório: `app/build/reports/tests/validateArchitecture/index.html`.

| Regra | Teste |
|---|---|
| Arquivo de feature mora numa camada conhecida | `featureFilesLiveInAKnownLayer` |
| `package` igual à pasta | `packageMatchesFolder` |
| Feature não importa outra feature | `featuresDoNotImportOtherFeatures` |
| `core` não importa feature (exceto `core.navigation`) | `coreDoesNotImportFeatures` |
| `presentation → domain ← data` | `layersPointInward` |
| `domain` é Kotlin puro: não importa `android.*`, `androidx.*` nem `com.google.android.*` | `domainIsPureKotlin` |
| `*ViewModel` em `viewmodel/`, `*Activity` em `screen/` | `viewModelsAndActivitiesLiveInTheirFolders` |
| Tema só em `core/designsystem` | `themeLivesOnlyInDesignSystem` |
| Cada `catalog/` declara um tópico | `catalogFilesDeclareOneTopic` |
| Lab só em `feature/labs/<lab>` | `labsLiveUnderFeatureLabs` |
| Todo tópico, lab e Activity do manifesto está no catálogo | `CatalogTest` |
| Toda categoria e todo lab têm documentação | `DocsTest` |
| Todo exemplo do catálogo compõe sem exceção | `CatalogSmokeTest` |

## 6. Desvios conscientes do kit

- **`presentation/catalog/`** não existe no kit: é o registro do tópico na Home.
- **Sem contrato State/Event/Effect na maioria dos tópicos:** são exemplos de UI. Use-o quando o exemplo tiver ViewModel.
- **Arquivos só com anotações** ficam no tópico e aparecem na Home como "anotações", até virarem exemplo.
- **MapLibre nos testes:** `src/test/resources/robolectric.properties` troca a `Application`, porque o Robolectric não carrega a biblioteca nativa.
- **Mesh gradient** é pulado no `CatalogSmokeTest`: depende de `MeshSpecification`, que não funciona no Robolectric.
