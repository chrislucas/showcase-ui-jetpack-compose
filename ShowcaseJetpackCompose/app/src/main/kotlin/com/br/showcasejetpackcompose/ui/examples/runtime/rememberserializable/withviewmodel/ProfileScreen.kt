package com.br.showcasejetpackcompose.ui.examples.runtime.rememberserializable.withviewmodel

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.maxLength
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.br.showcasejetpackcompose.ui.examples.runtime.rememberserializable.savecomplexobjects.AgeComponent
import com.br.showcasejetpackcompose.ui.examples.runtime.rememberserializable.savecomplexobjects.NameComponent
import com.br.showcasejetpackcompose.ui.theme.ShowcaseJetpackComposeTheme
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn

data class ProfileUiState(
    val name: String = "",
    val age: Int = 0,
) {
    constructor(state: ProfileTextFieldState) : this(
        name = state.name.text.toString(),
        age = state.age.text.toString().toIntOrNull() ?: 0,
    )
}

data class ProfileTextFieldState(
    val name: TextFieldState = TextFieldState(),
    val age: TextFieldState = TextFieldState(),
) {
    // Getters computados reativos: como name.text e age.text leem o estado do Snapshot do Compose,
    // qualquer Composable que ler nameText ou ageValue se re-desenhará automaticamente quando o texto mudar.
    val nameText: String get() = name.text.toString()
    val ageValue: Int get() = age.text.toString().toIntOrNull() ?: 0
}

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

@Composable
fun ProfileScreen(viewModel: ProfileViewModel = viewModel()) {
    val profileTextFieldState by viewModel.profileTextFieldState.collectAsStateWithLifecycle()
    val profileUiState by viewModel.profileUiState.collectAsStateWithLifecycle()

    ProfileScreen(
        profileTextFieldState = profileTextFieldState,
        profileUiState = profileUiState,
    )
}

@Composable
fun ProfileScreen(
    profileTextFieldState: ProfileTextFieldState,
    profileUiState: ProfileUiState,
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(start = 4.dp, end = 4.dp),
        ) {
            OutlinedTextField(
                state = profileTextFieldState.name,
                label = {
                    Text("Name")
                },
                modifier = Modifier.weight(.8f),
            )

            OutlinedTextField(
                state = profileTextFieldState.age,
                modifier = Modifier.weight(.2f),
                inputTransformation = InputTransformation.maxLength(3),
                label = {
                    Text("Age")
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                lineLimits = TextFieldLineLimits.SingleLine,
            )
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            NameComponent(name = profileUiState.name)
            AgeComponent(age = profileUiState.age.toString())
        }
    }
}

@Preview(showBackground = true, name = "ProfileScreen (Stateless)")
@Composable
private fun ProfileScreenPreview() {
    ShowcaseJetpackComposeTheme {
        ProfileScreen(
            profileTextFieldState = ProfileTextFieldState(
                name = TextFieldState("John Doe"),
                age = TextFieldState("25"),
            ),
            profileUiState = ProfileUiState(
                name = "John Doe",
                age = 25,
            ),
        )
    }
}

@Preview(showBackground = true, name = "ProfileScreen (With ViewModel)")
@Composable
private fun ProfileScreenWithViewModelPreview() {
    ShowcaseJetpackComposeTheme {
        ProfileScreen(viewModel = viewModel())
    }
}
