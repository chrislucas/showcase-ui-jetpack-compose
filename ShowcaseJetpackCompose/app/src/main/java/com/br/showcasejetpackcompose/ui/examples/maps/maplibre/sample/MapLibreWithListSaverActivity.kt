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
                    // Por que `remember` aqui? O MapView é um View imperativo e PESADO (GL).
                    // `remember` garante UMA única instância reutilizada entre recomposições.
                    //
                    // Consequências de USAR `remember`:
                    //  - Instância única por composição: evita recriar um View caro a cada
                    //    recomposição (tema, padding, menu FAB, idle da câmera recompõem com
                    //    frequência).
                    //  - Identidade estável: o `AndroidView(factory = { mapView })` e o
                    //    `DisposableEffect(mapView)` dependem da MESMA referência. Assim,
                    //    getMapAsync, listeners e registro no lifecycle NÃO são refeitos a cada
                    //    recomposição, e o MapLibreMap obtido continua válido.
                    //  - Estado interno do View preservado: câmera aplicada, estilo carregado e
                    //    listeners permanecem intactos entre recomposições.
                    //
                    // Consequências de NÃO usar `remember` (ex.: val mapView = MapView(ctx)):
                    //  - Recriação a cada recomposição -> jank, picos de memória e pressão de GC.
                    //  - A chave do `DisposableEffect(mapView)` muda sempre: onDispose +
                    //    reinicialização constantes (getMapAsync de novo, novos listeners,
                    //    recarga do estilo via rede, `mapLibreMap` intermitentemente nulo).
                    //  - Risco de vazamento/ciclo de vida inconsistente: closures capturam a
                    //    instância antiga; onDestroy() pode recair na instância errada.
                    //  - Efeito visual: o mapa "pisca"/reinicia (reset ao default antes de o
                    //    getMapAsync restaurar a câmera).
                    //
                    // Nuance: `remember` resolve ESTABILIDADE DE INSTÂNCIA entre recomposições,
                    // mas NÃO sobrevive à recriação da Activity (rotação/mudança de config) nem
                    // à morte de processo. A PERSISTÊNCIA do estado da câmera (posição/zoom) fica
                    // a cargo do `rememberSaveable + MapCameraStateSaver` dentro do Screen — por
                    // isso as responsabilidades são separadas. Trocar `remember` por
                    // `rememberSaveable` no MapView não funcionaria: MapView não é serializável
                    // para o Bundle.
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
