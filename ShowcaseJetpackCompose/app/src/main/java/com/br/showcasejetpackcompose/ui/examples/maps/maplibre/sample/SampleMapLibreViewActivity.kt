package com.br.showcasejetpackcompose.ui.examples.maps.maplibre.sample

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.br.showcasejetpackcompose.ui.examples.maps.maplibre.SimpleMapLibreScreen
import com.br.showcasejetpackcompose.ui.examples.maps.maplibre.sample.ui.theme.ShowcaseJetpackComposeTheme
import org.maplibre.android.maps.MapView

class SampleMapLibreViewActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ShowcaseJetpackComposeTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    val context = LocalContext.current
                    SimpleMapLibreScreen(
                        modifier = Modifier.padding(innerPadding),
                        mapView = MapView(context)
                    )
                }
            }
        }
    }
}
