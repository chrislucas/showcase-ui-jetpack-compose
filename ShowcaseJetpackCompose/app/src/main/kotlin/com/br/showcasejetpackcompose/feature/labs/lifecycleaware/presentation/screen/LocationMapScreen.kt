package com.br.showcasejetpackcompose.feature.labs.lifecycleaware.presentation.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.br.showcasejetpackcompose.core.common.CollectEffect
import com.br.showcasejetpackcompose.core.common.ComponentLifecycleAware
import com.br.showcasejetpackcompose.feature.labs.lifecycleaware.domain.model.GeoPoint
import com.br.showcasejetpackcompose.feature.labs.lifecycleaware.presentation.component.LabMap
import com.br.showcasejetpackcompose.feature.labs.lifecycleaware.presentation.component.LifecycleSimulator
import com.br.showcasejetpackcompose.feature.labs.lifecycleaware.presentation.component.StageLog
import com.br.showcasejetpackcompose.feature.labs.lifecycleaware.presentation.effect.LocationMapEffect
import com.br.showcasejetpackcompose.feature.labs.lifecycleaware.presentation.viewmodel.LocationMapViewModel

/** [map] é um slot para o teste trocar o mapa: os SDKs de mapa são nativos e não rodam no Robolectric. */
@Composable
fun LocationMapScreen(
    viewModel: LocationMapViewModel,
    stageLog: StageLog,
    onRequestPermission: () -> Unit,
    modifier: Modifier = Modifier,
    map: @Composable (GeoPoint?) -> Unit = { point ->
        LabMap(
            point = point,
            onStage = stageLog::add,
            modifier = Modifier
                .fillMaxWidth()
                .height(240.dp),
        )
    },
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var showMap by rememberSaveable { mutableStateOf(true) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        LifecycleSimulator(modifier = Modifier.padding(innerPadding)) {
            CollectEffect(viewModel.effects) { effect ->
                when (effect) {
                    LocationMapEffect.LocationUnavailable ->
                        snackbarHostState.showSnackbar("Localização indisponível: ligue-a nas configurações.")
                }
            }

            // O `if` faz o papel da chave que ComponentLifecycleAware não tem. O diálogo de permissão só leva
            // a tela a STARTED; sem o `if`, o bloco não reiniciaria quando a permissão chegasse.
            if (uiState.hasPermission) {
                ComponentLifecycleAware(
                    minActiveState = Lifecycle.State.STARTED,
                    onStateActive = {
                        stageLog.add(Lifecycle.State.STARTED, "LocationManager ligado")
                        try {
                            viewModel.trackLocation()
                        } finally {
                            stageLog.add(Lifecycle.State.CREATED, "LocationManager desligado")
                        }
                    },
                )
            }

            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (!uiState.hasPermission) {
                    Button(onClick = onRequestPermission) { Text("Permitir localização") }
                }
                OutlinedButton(onClick = { showMap = !showMap }) {
                    Text(if (showMap) "Remover mapa (DESTROYED)" else "Mostrar mapa")
                }
            }
            Text(if (uiState.isTracking) "Localização: ligada" else "Localização: desligada")
            Text("Posições: ${uiState.fixes} · última: ${uiState.point?.asText() ?: "—"}")
            if (showMap) map(uiState.point)

            HorizontalDivider()
            // Mais recente em cima, para acompanhar sem rolar.
            stageLog.entries.asReversed().forEach { Text(it) }
        }
    }
}

private fun GeoPoint.asText() = "%.4f, %.4f".format(latitude, longitude)
