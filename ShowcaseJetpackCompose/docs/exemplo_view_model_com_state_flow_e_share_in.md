# Melhorias na Implementação do `ClockViewModel`

Abaixo está a versão refatorada do `ClockViewModel` utilizando fluxos reativos (`Flow` + `stateIn`) e a explicação das melhorias aplicadas.

## Código Refatorado

```kotlin
import android.os.Build
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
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
import kotlin.time.Duration.Companion.seconds

data class UiClock(val currentHour: String)

class ClockViewModel : ViewModel() {

    // 1. Fluxo reativo que só roda quando há alguém coletando na UI
    val clockFlow: StateFlow<UiClock> = flow {
        while (currentCoroutineContext().isActive) {
            emit(UiClock(currentHour = getCurrentFormattedTime()))
            delay(1.seconds)
        }
    }.stateIn(
        scope = viewModelScope,
        // Pausa o loop 5 segundos após a tela ir para segundo plano (sobrevive à rotação de tela)
        started = SharingStarted.WhileSubscribed(stopTimeoutMillis = 5000),
        // Já inicia com a hora atual real em vez de "00:00:00"
        initialValue = UiClock(currentHour = getCurrentFormattedTime())
    )

    // 2. Separação de responsabilidade: método exclusivo para formatar a hora
    private fun getCurrentFormattedTime(): String {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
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
    }
}
```

## O que foi melhorado e por quê

* **Economia de bateria com `WhileSubscribed(5000)`:** Quando o componente Composable cancela a coleta no `onStop`, o `stateIn` aguarda 5 segundos (tempo suficiente para não reiniciar durante uma rotação de tela) e cancela o bloco `flow { ... }`. O loop `while` para completamente até a tela voltar a ficar ativa.
* **Cancelamento cooperativo (`currentCoroutineContext().isActive`):** Em vez de `while (true)`, verificar `isActive` garante que a corrotina encerre imediatamente caso o escopo seja cancelado.
* **Sem estado inicial falso:** O `initialValue` já chama `getCurrentFormattedTime()`. O usuário nunca verá um piscar de `"00:00:00"` antes do primeiro segundo passar.
* **Performance e memória (`TIME_FORMATTER`):** Criar um `DateTimeFormatter` dentro de um loop de 1 segundo gera alocação desnecessária de objetos. Movê-lo para o `companion object` com `lazy` reutiliza a mesma instância.
* **Menos código boilerplate:** Não é mais necessário manter um `_clockFlow` privado (`MutableStateFlow`) nem chamar funções manualmente dentro do bloco `init`.



* Comparativo entre as abordagens de observação do Lifecycle no Jetpack Compose:
* `collectAsStateWithLifecycle()` vs. Componente Customizado (`repeatOnLifecycle`).
*
* | Critério | `collectAsStateWithLifecycle()` | Componente com `repeatOnLifecycle` |
* | :--- | :--- | :--- |
* | **Ideal para** | Estados contínuos de UI (`StateFlow`). | Eventos únicos (`SharedFlow`/`Channel`) e efeitos colaterais. |
* | **Boilerplate** | Mínimo (apenas 1 linha declarativa). | Alto (exige `remember`, `mutableStateOf` e `collect` manual). |
* | **Lifecycle padrão** | `Lifecycle.State.STARTED` (customizável). | Definido manualmente via parâmetro `minActiveState`. |
* | **Separação de UI** | Alta: favorece *State Hoisting* e `@Preview` puros. | Média: acopla a lógica de coleta dentro do Composable. |
* | **Interop. com ViewModel** | Ativa `SharingStarted.WhileSubscribed` nativamente. | Ativa `SharingStarted.WhileSubscribed` nativamente. |
*
* ### Quando usar cada abordagem?
*
* 1. **Use `collectAsStateWithLifecycle()` (Recomendado para UI State):**
*    - Sempre que o objetivo for transformar um `StateFlow` em um `State` do Compose para desenhar a tela (ex: relógios, listas, formulários, estados de loading).
*    - Mantém o componente visual (`Stateless`) desacoplado do `ViewModel` e facilita testes e Previews.
*
* 2. **Use `MeuComponenteLifecycleAware` / `repeatOnLifecycle` (Recomendado para Ações):**
*    - Quando não houver um estado de tela para renderizar, mas sim uma **ação pontual** vinculada ao ciclo de vida.
*    - Exemplos: disparar navegação, exibir `Toast`/`Snackbar` a partir de um `SharedFlow` de eventos, ou gerenciar listeners de hardware (GPS, câmera, sensores) e tracking de analytics.
       */

