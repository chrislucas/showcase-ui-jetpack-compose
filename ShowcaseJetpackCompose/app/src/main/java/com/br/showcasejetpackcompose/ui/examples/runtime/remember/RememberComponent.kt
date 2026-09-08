package com.br.showcasejetpackcompose.ui.examples.runtime.remember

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
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.br.showcasejetpackcompose.ui.examples.runtime.rememberserializable.savecomplexobjects.AgeComponent
import com.br.showcasejetpackcompose.ui.examples.runtime.rememberserializable.savecomplexobjects.NameComponent
import com.br.showcasejetpackcompose.ui.examples.runtime.rememberserializable.savecomplexobjects.UserProfile
import com.br.showcasejetpackcompose.ui.theme.ShowcaseJetpackComposeTheme

@Composable
fun RememberProfileScreen() {
    val stateProfileName = rememberTextFieldState(initialText = "")
    val stateProfileAge = rememberTextFieldState(initialText = "")

    val profile by remember {
        derivedStateOf {
            UserProfile(
                name = stateProfileName.text.toString(),
                age = stateProfileAge.text.toString().toIntOrNull(),
            )
        }
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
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
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            NameComponent(name = profile.name)
            AgeComponent(age = profile.age?.toString() ?: "")
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun RememberProfileScreenPreview() {
    ShowcaseJetpackComposeTheme {
        RememberProfileScreen()
    }
}
