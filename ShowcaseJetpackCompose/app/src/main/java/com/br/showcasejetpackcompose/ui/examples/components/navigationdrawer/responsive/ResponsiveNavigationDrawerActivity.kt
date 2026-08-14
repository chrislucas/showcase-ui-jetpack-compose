package com.br.showcasejetpackcompose.ui.examples.components.navigationdrawer.responsive

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import com.br.showcasejetpackcompose.ui.examples.components.navigationdrawer.responsive.ui.theme.ShowcaseJetpackComposeTheme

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
