package com.br.showcasejetpackcompose.ui.examples.google.snippets.graphics.blur.uniformblur.presentation.screen

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import com.br.showcasejetpackcompose.ui.examples.google.snippets.graphics.blur.uniformblur.presentation.component.VerticalProgressiveBlurImageComponent
import com.br.showcasejetpackcompose.ui.examples.google.snippets.graphics.blur.uniformblur.presentation.screen.ui.theme.ShowcaseJetpackComposeTheme

class ProgressiveBlurImageComponentActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ShowcaseJetpackComposeTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    VerticalProgressiveBlurImageComponent(
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}
