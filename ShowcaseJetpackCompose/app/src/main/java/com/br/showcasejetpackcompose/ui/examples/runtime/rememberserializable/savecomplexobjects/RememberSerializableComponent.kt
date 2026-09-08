package com.br.showcasejetpackcompose.ui.examples.runtime.rememberserializable.savecomplexobjects

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.maxLength
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSerializable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.br.showcasejetpackcompose.ui.theme.ShowcaseJetpackComposeTheme
import kotlinx.serialization.Serializable

/*
    https://composables.com/jetpack-compose/androidx.compose.runtime/runtime-saveable/composable-functions/rememberSerializable/api
    exemplo pratico de uso remember Serializable em jetpack compose4

    O rememberSerializable é uma api que permite salvar o estado de objetos complexos usando anotacoes
    kotlinx.serialization, evitando codigo repetitivo do Parcelable

    --------------------------------------------------------------------------------
    a diferença de usar rememberSerializable de remember e rememberSaveable.
    Ambos os ultimos 2 também armazenam mutableStateOf.
    Eles não poderiam ser usados para armazenar um modelo complexo serializavel ?

 */

@Serializable
data class UserProfile(
    val name: String,
    val age: Int?,
)

@Composable
fun RememberSerializableProfileScreen() {
    val stateProfileName = rememberTextFieldState(initialText = "")
    val stateProfileAge = rememberTextFieldState(initialText = "")

    var profile by rememberSerializable {
        mutableStateOf(
            UserProfile(
                name = stateProfileName.text.toString(),
                age = stateProfileAge.text.toString().toIntOrNull(),
            ),
        )
    }

    LaunchedEffect(
        stateProfileName.text.toString(),
        stateProfileAge.text.toString(),
    ) {
        profile = UserProfile(
            name = stateProfileName.text.toString(),
            age = stateProfileAge.text.toString().toIntOrNull(),
        )
    }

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
                state = stateProfileName,
                label = {
                    Text("Name")
                },
                modifier = Modifier.weight(.8f),
            )

            OutlinedTextField(
                state = stateProfileAge,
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
            NameComponent(name = profile.name)
            AgeComponent(age = profile.age?.toString() ?: "")
        }
    }
}


@Composable
fun NameComponent(name: String) {
    Text(
        text = "Name: ${name.takeIf { it.isNotBlank() } ?: "..."}",
        modifier = Modifier.padding(top = 16.dp),
        style = TextStyle(
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            lineBreak = LineBreak.Simple
        ),
    )
}

@Composable
fun AgeComponent(age: String) {
    Text(
        text = "Age: ${age.takeIf { it.isNotBlank() } ?: "..."}",
        modifier = Modifier.padding(top = 16.dp),
        style = TextStyle(
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )
    )
}

@Preview(showBackground = true)
@Composable
private fun RememberSerializableProfileScreenPreview() {
    ShowcaseJetpackComposeTheme {
        RememberSerializableProfileScreen()
    }
}




