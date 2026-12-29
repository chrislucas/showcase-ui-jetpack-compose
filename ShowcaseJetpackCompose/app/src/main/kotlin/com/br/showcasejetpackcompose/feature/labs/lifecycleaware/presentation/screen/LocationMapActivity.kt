package com.br.showcasejetpackcompose.feature.labs.lifecycleaware.presentation.screen

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.br.showcasejetpackcompose.core.designsystem.ShowcaseJetpackComposeTheme
import com.br.showcasejetpackcompose.feature.labs.lifecycleaware.data.sensor.LocationManagerRepository
import com.br.showcasejetpackcompose.feature.labs.lifecycleaware.presentation.component.StageLog
import com.br.showcasejetpackcompose.feature.labs.lifecycleaware.presentation.viewmodel.LocationMapViewModel

private val locationPermissions = arrayOf(
    Manifest.permission.ACCESS_FINE_LOCATION,
    Manifest.permission.ACCESS_COARSE_LOCATION,
)

/** Um caso de uso para cada `Lifecycle.State`, com `LocationManager` e mapa. */
class LocationMapActivity : ComponentActivity() {

    private val stageLog = StageLog()

    private val viewModel: LocationMapViewModel by viewModels {
        viewModelFactory { initializer { LocationMapViewModel(LocationManagerRepository(applicationContext)) } }
    }

    // INITIALIZED: propriedade, e não onCreate tardio. Registrar a partir de STARTED lança IllegalStateException.
    private val permissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { refreshPermission() }

    init {
        stageLog.add(lifecycle.currentState, "pedido de permissão registrado")
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ShowcaseJetpackComposeTheme {
                LocationMapScreen(
                    viewModel = viewModel,
                    stageLog = stageLog,
                    onRequestPermission = { permissionLauncher.launch(locationPermissions) },
                )
            }
        }
    }

    // STARTED: a permissão pode ter mudado nas configurações enquanto a tela estava escondida.
    override fun onStart() {
        super.onStart()
        refreshPermission()
    }

    override fun onDestroy() {
        super.onDestroy()
        stageLog.add(Lifecycle.State.DESTROYED, "Activity encerrada")
    }

    private fun refreshPermission() {
        viewModel.onPermissionChanged(
            granted = locationPermissions.any {
                ContextCompat.checkSelfPermission(this, it) == PackageManager.PERMISSION_GRANTED
            },
        )
    }
}
