package com.br.showcasejetpackcompose.feature.keyboardoptions.presentation.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.maxLength
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import com.br.showcasejetpackcompose.feature.inputtransformation.presentation.component.onlyDigits

@Preview(showBackground = true)
@Composable
fun AllKeyBoardOptions() {
    Column(modifier = Modifier.fillMaxWidth()) {
        OutlinedTextField(
            state = rememberTextFieldState(),
            label = { Text("Numbers") },
            modifier = Modifier.fillMaxWidth(),
            inputTransformation = InputTransformation.maxLength(3),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        )

        OutlinedTextField(
            state = rememberTextFieldState(),
            label = { Text("Password") },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
        )

        OutlinedTextField(
            state = rememberTextFieldState(),
            label = { Text("Phone") },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
        )

        OutlinedTextField(
            state = rememberTextFieldState(),
            label = { Text("Uri") },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
        )

        OutlinedTextField(
            state = rememberTextFieldState(),
            label = { Text("Email") },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
        )

        OutlinedTextField(
            state = rememberTextFieldState(),
            label = { Text("Text") },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
        )

        OutlinedTextField(
            state = rememberTextFieldState(),
            label = { Text("Decimal") },
            modifier = Modifier.fillMaxWidth(),
            inputTransformation = InputTransformation.maxLength(3),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        )

        OutlinedTextField(
            state = rememberTextFieldState(),
            label = { Text("Number") },
            modifier = Modifier.fillMaxWidth(),
            inputTransformation = InputTransformation.onlyDigits,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        )
    }
}
