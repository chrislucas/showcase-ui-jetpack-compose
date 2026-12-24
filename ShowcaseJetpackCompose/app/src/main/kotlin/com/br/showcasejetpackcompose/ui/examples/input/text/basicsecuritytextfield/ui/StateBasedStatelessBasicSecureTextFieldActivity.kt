package com.br.showcasejetpackcompose.ui.examples.input.text.basicsecuritytextfield.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import com.br.showcasejetpackcompose.ui.examples.input.text.basicsecuritytextfield.StateBasedStatelessBasicSecureTextFieldRoute
import com.br.showcasejetpackcompose.ui.examples.input.text.basicsecuritytextfield.ui.ui.theme.ShowcaseJetpackComposeTheme

class StateBasedStatelessBasicSecureTextFieldActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ShowcaseJetpackComposeTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    StateBasedStatelessBasicSecureTextFieldRoute(
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}
