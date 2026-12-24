package com.br.showcasejetpackcompose.feature.securetextfield.presentation.component

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicSecureTextField
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.TextObfuscationMode
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.compose.SavedStateHandleSaveableApi
import androidx.lifecycle.viewmodel.compose.saveable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import com.br.showcasejetpackcompose.feature.securetextfield.presentation.viewmodel.BasicSecureTextFieldViewModel

/**
 * Estado de UI imutável do campo seguro. [textObfuscationMode] é derivado de
 * [isPasswordVisible], então os dois nunca ficam inconsistentes.
 */
data class BasicSecureTextFieldUiState(
    val textFieldState: TextFieldState,
    val isPasswordVisible: Boolean = false
) {
    val textObfuscationMode: TextObfuscationMode
        get() = if (isPasswordVisible) {
            TextObfuscationMode.Visible
        } else {
            TextObfuscationMode.RevealLastTyped
        }
}

/*
    Versão Stateless (state hoisting) de StateBasedStatefulBasicSecurityTextField.

    - O estado vive no ViewModel (sobrevive a mudanças de configuração).
    - [StateBasedStatelessBasicSecureTextField] não guarda nem cria estado: recebe tudo por
      parâmetro e devolve eventos por callbacks. Isso facilita preview e testes.
    - [StateBasedStatelessBasicSecureTextFieldRoute] liga o ViewModel ao composable stateless.
 */

/**
 * Ponto de entrada: obtém o estado do ViewModel e delega a UI ao composable stateless.
 */
@Composable
fun StateBasedStatelessBasicSecureTextFieldRoute(
    modifier: Modifier = Modifier,
    viewModel: BasicSecureTextFieldViewModel = viewModel(
        factory = BasicSecureTextFieldViewModel.FACTORY
    )
) {
    val state by viewModel.basicSecureTextFieldUiState.collectAsStateWithLifecycle()
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        StateBasedStatelessBasicSecureTextField(
            uiState = state,
            onTogglePasswordVisibility = viewModel::togglePasswordVisibility,
            onClearText = viewModel::clearText,
            modifier = modifier
        )
    }
}

@Composable
fun StateBasedStatelessBasicSecureTextField(
    uiState: BasicSecureTextFieldUiState,
    onTogglePasswordVisibility: () -> Unit,
    onClearText: () -> Unit,
    modifier: Modifier = Modifier
) {
    BasicSecureTextField(
        state = uiState.textFieldState,
        textObfuscationMode = uiState.textObfuscationMode,
        modifier = modifier
            .fillMaxWidth()
            .padding(6.dp)
            .border(
                1.dp,
                Color.LightGray,
                RoundedCornerShape(4.dp)
            )
            .padding(6.dp),
        decorator = { innerTextField ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // O campo de texto real ocupa o espaço restante
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .padding(6.dp)
                        .testTag("BasicSecureRealTextField")
                ) {
                    innerTextField()
                }

                if (uiState.textFieldState.text.isNotEmpty()) {
                    ClearTextButton(
                        modifier = Modifier
                            .requiredSize(20.dp)
                            .padding(2.dp),
                        enabled = true,
                        onClick = onClearText
                    )
                }

                ToggleIconLockPassword(
                    modifier = Modifier
                        .requiredSize(20.dp)
                        .padding(2.dp),
                    isPasswordVisible = uiState.isPasswordVisible,
                    onClick = onTogglePasswordVisibility
                )
            }
        }
    )
}

@Preview(showBackground = true)
@Composable
private fun StateBasedStatelessBasicSecureTextFieldPreview() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        StateBasedStatelessBasicSecureTextField(
            uiState = BasicSecureTextFieldUiState(textFieldState = TextFieldState()),
            onTogglePasswordVisibility = {},
            onClearText = {}
        )
    }
}
