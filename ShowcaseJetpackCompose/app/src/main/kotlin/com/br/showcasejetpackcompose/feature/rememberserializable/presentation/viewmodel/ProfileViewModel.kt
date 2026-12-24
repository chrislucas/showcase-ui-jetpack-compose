package com.br.showcasejetpackcompose.feature.rememberserializable.presentation.viewmodel

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.br.showcasejetpackcompose.feature.rememberserializable.presentation.screen.ProfileTextFieldState
import com.br.showcasejetpackcompose.feature.rememberserializable.presentation.screen.ProfileUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn

class ProfileViewModel : ViewModel() {
    /*
        Jeito redundante, mantendo duas data class para gerenciar
        o estado da UI.

        Fiz dessa forma só como laboratório para testar o snapshotFlow
     */

    private val _profileTextFieldState = MutableStateFlow(ProfileTextFieldState())

    val profileTextFieldState: StateFlow<ProfileTextFieldState> =
        _profileTextFieldState.asStateFlow()

    // snapshotFlow: Converte leituras de estado do Compose (como o estado interno do TextFieldState)
    // em um Flow reativo do Kotlin. Sempre que name.text ou age.text mudam, o snapshotFlow
    // re-executa o bloco e emite um novo objeto ProfileUiState.
    //
    // stateIn: Converte o Flow frio do snapshotFlow em um StateFlow quente retido no escopo do ViewModel (viewModelScope).
    //
    // SharingStarted.WhileSubscribed(5000): Inicia a coleta do Flow enquanto houver ao menos um assinante (a UI).
    // O tempo limite de 5000ms (5 segundos) garante que se a UI for temporariamente destruída
    // (ex: durante uma rotação de tela), o Flow upstream não seja cancelado desnecessariamente imediatamente.
    val profileUiState: StateFlow<ProfileUiState> = snapshotFlow {
        ProfileUiState(_profileTextFieldState.value)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ProfileUiState(_profileTextFieldState.value)
    )
}
