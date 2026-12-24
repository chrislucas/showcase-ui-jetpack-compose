package com.br.showcasejetpackcompose.feature.securetextfield.presentation.viewmodel

import androidx.compose.foundation.text.input.TextFieldState
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.compose.SavedStateHandleSaveableApi
import androidx.lifecycle.viewmodel.compose.saveable
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.br.showcasejetpackcompose.feature.securetextfield.presentation.component.BasicSecureTextFieldUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class BasicSecureTextFieldViewModel(
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    // Apenas o TextFieldState (texto/seleção) é salvo no SavedStateHandle, via
    // TextFieldState.Saver. isPasswordVisible NÃO é persistido de propósito: após a morte do
    // processo a senha sempre volta oculta.
    @OptIn(SavedStateHandleSaveableApi::class)
    private val textFieldState: TextFieldState = savedStateHandle.saveable(
        key = "secure_text_field_state",
        saver = TextFieldState.Saver,
    ) {
        TextFieldState()
    }

    private val _basicSecureTextFieldUiState = MutableStateFlow(
        BasicSecureTextFieldUiState(textFieldState = textFieldState)
    )
    val basicSecureTextFieldUiState: StateFlow<BasicSecureTextFieldUiState> =
        _basicSecureTextFieldUiState.asStateFlow()

    fun togglePasswordVisibility() {
        _basicSecureTextFieldUiState.update { it.copy(isPasswordVisible = !it.isPasswordVisible) }
    }

    fun clearText() {
        textFieldState.edit { replace(0, length, "") }
    }

    companion object {
        val FACTORY: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                BasicSecureTextFieldViewModel(createSavedStateHandle())
            }
        }
    }
}
