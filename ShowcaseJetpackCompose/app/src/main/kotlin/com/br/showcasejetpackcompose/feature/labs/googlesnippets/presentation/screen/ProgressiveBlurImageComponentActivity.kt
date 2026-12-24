package com.br.showcasejetpackcompose.feature.labs.googlesnippets.presentation.screen

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import com.br.showcasejetpackcompose.core.designsystem.ShowcaseJetpackComposeTheme
import com.br.showcasejetpackcompose.feature.labs.googlesnippets.presentation.component.VerticalProgressiveBlurImageComponent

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
