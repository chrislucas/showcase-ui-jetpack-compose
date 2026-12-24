package com.br.showcasejetpackcompose.feature.navigationdrawer.presentation.screen

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import com.br.showcasejetpackcompose.core.designsystem.ShowcaseJetpackComposeTheme
import com.br.showcasejetpackcompose.feature.navigationdrawer.presentation.component.ResponsiveApp

class ResponsiveNavigationDrawerActivity : ComponentActivity() {

    @OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ShowcaseJetpackComposeTheme {
                val windowSizeClass = calculateWindowSizeClass(this)
                ResponsiveApp(windowWidthSizeClass = windowSizeClass.widthSizeClass)
            }
        }
    }
}
