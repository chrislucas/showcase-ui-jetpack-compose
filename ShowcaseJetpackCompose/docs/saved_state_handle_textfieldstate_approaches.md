# Persistência de `TextFieldState` com `SavedStateHandle`

Este documento compara duas abordagens para restaurar e persistir o estado do novo `TextFieldState` (Jetpack Compose Foundation 1.7+) em `ViewModel`s utilizando o `SavedStateHandle` do Android Jetpack.

---

## 1. Abordagem 1: `snapshotFlow` + Atualização Manual (`SimpleProfileViewModel`)

Nesta abordagem, o texto do `TextFieldState` é lido do `SavedStateHandle` durante a inicialização do `ViewModel`. Em seguida, um `snapshotFlow` observa as alterações do texto e salva no `SavedStateHandle` reativamente a cada digitação.

### Código de Exemplo

```kotlin
class SimpleProfileViewModel(
    private val savedStateHandle: SavedStateHandle,
) : ViewModel() {
    val profileTextFieldState = ProfileTextFieldState(
        name = TextFieldState(initialText = savedStateHandle[KEY_NAME] ?: ""),
        age = TextFieldState(initialText = savedStateHandle[KEY_AGE] ?: ""),
    )

    init {
        update(profileTextFieldState.name, KEY_NAME)
        update(profileTextFieldState.age, KEY_AGE)
    }

    private fun update(state: TextFieldState, key: String) {
        snapshotFlow { state.text.toString() }
            .onEach { newText -> savedStateHandle[key] = newText }
            .launchIn(viewModelScope)
    }

    companion object {
        private const val KEY_NAME = "profile_name"
        private const val KEY_AGE = "profile_age"
    }
}
```

### Vantagens
* **Didático:** Deixa explícito como converter um *Snapshot State* do Compose em um *Kotlin Flow* usando `snapshotFlow`.
* **Sem anotações experimentais:** Não depende de APIs com `@OptIn`.
* **Controle fino:** Permite aplicar transformações, debounce ou validações no `Flow` antes de gravar no `SavedStateHandle`.

### Desvantagens
* **Salva apenas a String:** Não preserva a posição do cursor ou a seleção de texto.
* **Execução contínua:** A cada caractere digitado, uma corrotina dispara a gravação no `SavedStateHandle`.
* **Mais código (Boilerplate):** Requer funções auxiliares e corrotinas para cada campo.

---

## 2. Abordagem 2: Native `saveable` + `TextFieldState.Saver` (`SimpleProfileSaverViewModel`)

Esta abordagem utiliza a API delegada `savedStateHandle.saveable` combinada com o `Saver` oficial do `TextFieldState` disponibilizado pela biblioteca do Compose (`androidx.lifecycle.viewmodel.compose.saveable`).

### Código de Exemplo

```kotlin
@OptIn(SavedStateHandleSaveableApi::class)
class SimpleProfileSaverViewModel(
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    val nameState: TextFieldState by savedStateHandle.saveable(
        saver = TextFieldState.Saver,
    ) {
        TextFieldState()
    }

    val ageState: TextFieldState by savedStateHandle.saveable(
        saver = TextFieldState.Saver,
    ) {
        TextFieldState()
    }

    val profileTextFieldState = ProfileTextFieldState(
        name = nameState,
        age = ageState,
    )
}
```

### Vantagens
* **Preserva Estado Completo:** Salva não apenas o texto, mas também a posição do cursor e a seleção de texto do usuário.
* **Sem corrotinas desnecessárias:** O salvamento ocorre apenas quando o SO solicita o estado do Bundle (ex: em `onSaveInstanceState`).
* **Conciso:** Elimina funções de `init`, `snapshotFlow` e escopos de corrotinas manuais.

### Desvantagens
* **Exige `@OptIn`:** Requer a anotação `@OptIn(SavedStateHandleSaveableApi::class)`.

---

## 3. Tabela Comparativa

| Recurso / Característica | Abordagem 1 (`snapshotFlow`) | Abordagem 2 (`TextFieldState.Saver`) |
| :--- | :--- | :--- |
| **Preserva Posição do Cursor** | ❌ Não (apenas o texto é salvo) | ✅ Sim |
| **Frequência de Gravação** | A cada caractere digitado (Tempo real) | Apenas na serialização do Bundle |
| **Boilerplate de Código** | Médio / Alto | Mínimo |
| **Anotação Experimental** | Nenhuma | `@OptIn(SavedStateHandleSaveableApi::class)` |
| **Uso de Corrotinas** | Sim (`viewModelScope` + `launchIn`) | Não necessário |

---

## 4. Recomendação

* **Em Produção:** Prefira a **Abordagem 2 (`Saver`)** para manter o estado completo da edição do usuário (incluindo o cursor) e reduzir código redundante.
* **Para Estudos e Laboratório:** A **Abordagem 1 (`snapshotFlow`)** é excelente para entender a mecânica interna do Compose Snapshot e a conversão de estados em Flows.
