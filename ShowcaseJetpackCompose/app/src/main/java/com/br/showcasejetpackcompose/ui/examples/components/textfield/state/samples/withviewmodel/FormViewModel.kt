package com.br.showcasejetpackcompose.ui.examples.components.textfield.state.samples.withviewmodel

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.delete
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

/*
    https://gemini.google.com/app/54f02623e8e8ba42?pli=1
    Como levar isso para uma viewModel e controlar o estado de uma TextField?

    Por que isso é melhor que a abordagem antiga (StateFlow<String>)?

    1 - Evita o "Cursor Jumping": Antes, o teclado mandava a letra nova para a UI,
    que mandava para a ViewModel, que atualizava o StateFlow, que atualizava a UI.
    Esse atraso muitas vezes fazia o cursor do teclado pular para o começo da palavra por engano.
    O TextFieldState mantém o teclado e a tela sempre sincronizados.

    2 - Código mais enxuto: você não precisa mais escrever uma função onNomeChanged(String)
    na ViewModel só para atualizar uma variável.

    3 Controle total: você tem acesso à posição do cursor e seleções de texto diretamente
    na ViewModel através da função edit {}.
 */

class FormViewModel : ViewModel() {
    val nameState = TextFieldState()

    var isValidName by mutableStateOf(false)
        private set

    init {
        viewModelScope.launch {
            snapshotFlow { nameState.text }.collectLatest { value ->
                isValidName = value.isNotBlank() && value.length >= 3
            }
        }
    }

    fun cleanFieldName() {
        nameState.edit {
            delete(0, length)
        }
    }
}
