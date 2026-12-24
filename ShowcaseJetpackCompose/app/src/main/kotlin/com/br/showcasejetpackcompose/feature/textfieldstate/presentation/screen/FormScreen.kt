package com.br.showcasejetpackcompose.feature.textfieldstate.presentation.screen

import android.widget.Toast
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.br.showcasejetpackcompose.feature.textfieldstate.presentation.viewmodel.FormViewModel

@Preview(showBackground = true)
@Composable
fun FormScreen(viewModel: FormViewModel = viewModel()) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .navigationBarsPadding()
    ) {
        OutlinedTextField(
            modifier = Modifier.fillMaxWidth(),
            state = viewModel.nameState,
            isError = !viewModel.isValidName,
            label = {
                Text(text = "Nome")
            },
            supportingText = {
                if (!viewModel.isValidName) {
                    Text(text = "Nome inválido")
                }
            }
        )

        Spacer(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp)
        )

        Button(
            onClick = { viewModel.cleanFieldName() },
            shape = RectangleShape,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = "Limpar")
        }

        val ctx = LocalContext.current
        Button(
            onClick = {
                Toast.makeText(
                    ctx,
                    "Enviar: ${viewModel.nameState.text}",
                    Toast.LENGTH_SHORT
                ).show()
            },
            shape = RectangleShape,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = "Enviar")
        }
    }
}
