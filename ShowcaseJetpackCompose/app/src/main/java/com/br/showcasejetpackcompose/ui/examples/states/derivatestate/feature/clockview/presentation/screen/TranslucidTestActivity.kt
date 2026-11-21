package com.br.showcasejetpackcompose.ui.examples.states.derivatestate.feature.clockview.presentation.screen

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.br.showcasejetpackcompose.ui.examples.states.derivatestate.feature.clockview.presentation.screen.ui.theme.ShowcaseJetpackComposeTheme
import androidx.lifecycle.compose.currentStateAsState

class TranslucidTestActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ShowcaseJetpackComposeTheme {
                Greeting(
                    finish = { finish() }
                )
            }
        }
    }
}


@Composable
fun Greeting(
    finish: () -> Unit
) {
    // O Scaffold pinta MaterialTheme.colorScheme.background por padrão,
    // cobrindo a Activity de trás mesmo com a janela translúcida.
    val lifecycleState = LocalLifecycleOwner.current.lifecycle.currentStateAsState().value
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = Color.Black.copy(alpha = 0.5f)
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize(),
            contentAlignment = Alignment.BottomCenter
        ) {
            Card(
                modifier = Modifier.padding(24.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(text = "Esta Activity está em: {$lifecycleState}.")
                    Text(text = "A tela do relógio atrás caiu para STARTED!")
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(onClick = { finish() }) {
                        Text(text = "Fechar e voltar para RESUMED")
                    }
                }
            }
        }
    }


}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    ShowcaseJetpackComposeTheme {
        Greeting {}
    }
}