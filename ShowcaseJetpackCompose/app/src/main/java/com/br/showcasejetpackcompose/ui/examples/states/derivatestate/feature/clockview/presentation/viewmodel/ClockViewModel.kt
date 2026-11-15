package com.br.showcasejetpackcompose.ui.examples.states.derivatestate.feature.clockview.presentation.viewmodel

import android.os.Build
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.br.showcasejetpackcompose.ui.examples.states.derivatestate.feature.clockview.presentation.screen.UiClock
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Calendar
import java.util.Locale
import kotlin.time.Duration.Companion.milliseconds

class ClockViewModel : ViewModel() {
    val clockFlow: StateFlow<UiClock> = flow {
        while (currentCoroutineContext().isActive) {
            emit(UiClock(currentHour = getCurrentFormattedTime()))
            delay(1000.milliseconds)
        }
    }.stateIn(
        scope = viewModelScope,
        /*
            Pausa o loop 5 segundos após a tela ir para segundo plano (sobrevive à rotação de tela)/
         */
        started = SharingStarted.WhileSubscribed(5000),
        /*
             Já inicia com a hora atual real em vez de "00:00:00"
         */
        initialValue = UiClock(currentHour = getCurrentFormattedTime())
    )

    private fun getCurrentFormattedTime() = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        LocalTime.now().format(TIME_FORMATTER)
    } else {
        val now = Calendar.getInstance()
        String.format(
            Locale.getDefault(),
            "%02d:%02d:%02d",
            now.get(Calendar.HOUR_OF_DAY),
            now.get(Calendar.MINUTE),
            now.get(Calendar.SECOND)
        )
    }

    companion object {
        // 3. Evita recriar o DateTimeFormatter a cada segundo
        private val TIME_FORMATTER: DateTimeFormatter by lazy {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                DateTimeFormatter.ofPattern("HH:mm:ss")
            } else {
                throw IllegalStateException("Disponível apenas no Android O+")
            }
        }

        val FACTORY: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                ClockViewModel()
            }
        }
    }
}
