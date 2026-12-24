package com.br.showcasejetpackcompose.feature.rememberserializable.presentation.viewmodel

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.SavedStateHandleSaveableApi
import androidx.lifecycle.viewmodel.compose.saveable
import com.br.showcasejetpackcompose.feature.rememberserializable.presentation.screen.ProfileTextFieldState
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

// Abordagem Simplificada 1 (Manual via snapshotFlow):
// O TextFieldState gerencia o estado no Snapshot do Compose.
// A ViewModel observa as alterações com snapshotFlow e atualiza o SavedStateHandle.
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

    fun onSave(call: (String, Int) -> Unit) {
        call(profileTextFieldState.nameText, profileTextFieldState.ageValue)
    }

    companion object {
        private const val KEY_NAME = "profile_name"
        private const val KEY_AGE = "profile_age"
    }
}

// Abordagem Simplificada 2 (Nativa via Saver / saveable):
// Utiliza o delegate `savedStateHandle.saveable` com `TextFieldState.Saver`.
// Preserva automaticamente o texto E a posição do cursor/seleção sem corrotinas manuais.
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
