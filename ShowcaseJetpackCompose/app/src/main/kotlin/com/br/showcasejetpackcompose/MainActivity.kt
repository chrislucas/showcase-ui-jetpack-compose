package com.br.showcasejetpackcompose

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.br.showcasejetpackcompose.core.navigation.AppNavigation

/*
 * TODO - Passar todos os exemplos sobre compose do projeto JustComposableLabs para  esse projeto
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AppNavigation()
        }
    }
}
