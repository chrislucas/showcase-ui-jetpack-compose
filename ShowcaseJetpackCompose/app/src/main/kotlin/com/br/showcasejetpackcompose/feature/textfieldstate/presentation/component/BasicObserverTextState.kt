package com.br.showcasejetpackcompose.feature.textfieldstate.presentation.component

import android.widget.Toast
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

/*
    https://gemini.google.com/app/54f02623e8e8ba42?pli=1

    https://share.google/aimode/lBjK7GYiyaHllkx1B
    LaunchedEffect é o lugar correto para lançar um Toast ou abrir uma Snackbar ?
    Como lançar um Snackbar ?

    Como fazer para o SnackbarHostState nao ser refeito em uma recomposição por
    mudança de configuração ? o uso de rememberSaveable gera uma exception

    https://share.google/aimode/gEFwvyax3FM1fiGMq
 */

@Preview(showBackground = true)
@Composable
fun BasicTextInputSearch() {
    val searchState = rememberTextFieldState()
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()

    /*
        Erro ao tentar usar rememberSabled

        java.lang.IllegalArgumentException: androidx.compose.material3.SnackbarHostState@86f6e55
        cannot be saved using the current SaveableStateRegistry.

        The default implementation only supports types which can be stored inside the Bundle.
        Please consider implementing a custom Saver for this class and pass it to rememberSaveable().

     */
    val snackBarHostState = remember { SnackbarHostState() }

    LaunchedEffect(searchState) {
        snapshotFlow { searchState.text }.collect { value ->
            // Handle the collected value
            if (value.length > 3) {
                Toast.makeText(
                    ctx,
                    "Search query: $value",
                    Toast.LENGTH_SHORT
                ).show()
            }

            if (value.length in 10..<16) {
                scope.launch {
                    snackBarHostState.showSnackbar("Search query is too long!")
                }
            }
        }
    }

    Scaffold(
        snackbarHost = {
            SnackbarHost(snackBarHostState) { data ->
                Snackbar(
                    snackbarData = data,
                    modifier = Modifier.padding(8.dp)
                )
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(paddingValues)
        ) {
            OutlinedTextField(
                state = searchState,
                label = { Text("Search") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),

                suffix = {
                    Text("Suffix", modifier = Modifier.padding(8.dp))
                },
                supportingText = {
                    Text(
                        "Typing: ${searchState.text}",
                        modifier = Modifier.padding(8.dp).fillMaxWidth(),
                        style = TextStyle(textAlign = TextAlign.End)
                    )
                }
            )
        }
    }
}
