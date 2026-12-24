package com.br.showcasejetpackcompose.feature.rememberserializable.presentation.screen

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
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.SavedStateHandleSaveableApi
import androidx.lifecycle.viewmodel.compose.saveable
import androidx.lifecycle.viewmodel.compose.viewModel
import com.br.showcasejetpackcompose.core.ui.sample.AgeComponent
import com.br.showcasejetpackcompose.core.ui.sample.NameComponent
import com.br.showcasejetpackcompose.core.designsystem.ShowcaseJetpackComposeTheme
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import com.br.showcasejetpackcompose.feature.rememberserializable.presentation.viewmodel.SimpleProfileViewModel
import com.br.showcasejetpackcompose.feature.rememberserializable.presentation.viewmodel.SimpleProfileSaverViewModel

@Preview(showBackground = true, name = "SimpleProfileScreen (With SimpleProfileViewModel)")
@Composable
fun SimpleProfileViewModelScreen(viewModel: SimpleProfileViewModel = viewModel()) {
    SimpleProfileScreen(
        profileTextFieldState = viewModel.profileTextFieldState,
    )
}

@Preview(showBackground = true, name = "SimpleProfileScreen (With Saver ViewModel)")
@Composable
fun SimpleProfileViewModelSaverScreen(viewModel: SimpleProfileSaverViewModel = viewModel()) {
    SimpleProfileScreen(
        profileTextFieldState = viewModel.profileTextFieldState,
    )
}

@Composable
fun SimpleProfileScreen(
    profileTextFieldState: ProfileTextFieldState,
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
            // Leitura direta dos getters computados reativos
            NameComponent(name = profileTextFieldState.nameText)
            AgeComponent(age = profileTextFieldState.ageValue.toString())
        }
    }
}

@Preview(showBackground = true, name = "SimpleProfileScreen (With SimpleProfileViewModel)")
@Composable
private fun SimpleProfileScreenWithViewModelPreview() {
    ShowcaseJetpackComposeTheme {
        SimpleProfileScreen(
            profileTextFieldState = ProfileTextFieldState(
                name = TextFieldState("John Doe"),
                age = TextFieldState("25"),
            )
        )
    }
}

@Preview(showBackground = true, name = "SimpleProfileScreen (With Saver ViewModel)")
@Composable
private fun SimpleProfileScreenWithSaverViewModelPreview() {
    ShowcaseJetpackComposeTheme {
        SimpleProfileScreen(
            profileTextFieldState = ProfileTextFieldState(
                name = TextFieldState("Jane Doe"),
                age = TextFieldState("30"),
            )
        )
    }
}
