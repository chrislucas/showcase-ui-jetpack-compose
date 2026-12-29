package com.br.showcasejetpackcompose.feature.labs.lifecycleaware.presentation.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import com.br.showcasejetpackcompose.BuildConfig
import com.br.showcasejetpackcompose.feature.labs.lifecycleaware.domain.model.GeoPoint

private enum class MapProvider(val label: String) { MAPLIBRE("MapLibre"), GOOGLE("Google Maps") }

/** Troca de SDK de mapa. O que sai recebe ON_PAUSE, ON_STOP e ON_DESTROY; o que entra começa em ON_CREATE. */
@Composable
internal fun LabMap(
    point: GeoPoint?,
    onStage: (Lifecycle.State, String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var provider by rememberSaveable { mutableStateOf(MapProvider.MAPLIBRE) }
    Column {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MapProvider.entries.forEach {
                FilterChip(selected = it == provider, onClick = { provider = it }, label = { Text(it.label) })
            }
        }
        when {
            provider == MapProvider.MAPLIBRE ->
                MapLibreLifecycleMap(point = point, onStage = onStage, modifier = modifier)

            BuildConfig.HAS_GOOGLE_MAPS_KEY ->
                GoogleLifecycleMap(point = point, onStage = onStage, modifier = modifier)

            else -> Text("Falta a chave: defina google.maps.key no local.properties e recompile.", modifier = modifier)
        }
    }
}
