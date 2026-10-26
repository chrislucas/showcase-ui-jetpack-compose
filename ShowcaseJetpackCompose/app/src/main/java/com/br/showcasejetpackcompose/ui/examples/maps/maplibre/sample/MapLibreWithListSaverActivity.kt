package com.br.showcasejetpackcompose.ui.examples.maps.maplibre.sample

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import com.br.showcasejetpackcompose.ui.examples.maps.maplibre.MapLibreWithListSaverScreen
import com.br.showcasejetpackcompose.ui.examples.maps.maplibre.sample.ui.theme.ShowcaseJetpackComposeTheme
import org.maplibre.android.maps.MapView

class MapLibreWithListSaverActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ShowcaseJetpackComposeTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    val ctx = LocalContext.current
                    val mapView = remember { MapView(ctx) }
                    MapLibreWithListSaverScreen(
                        modifier = Modifier.padding(innerPadding),
                        mapView = mapView
                    )
                }
            }
        }
    }
}
