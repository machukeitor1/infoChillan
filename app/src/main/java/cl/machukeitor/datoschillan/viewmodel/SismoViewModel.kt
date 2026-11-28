package cl.machukeitor.datoschillan.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.machukeitor.datoschillan.data.repository.SismoRepository
import cl.machukeitor.datoschillan.model.Sismo
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

sealed class SismoState {
    object Loading : SismoState()
    data class Success(val sismosCercanos: List<Sismo>, val total: Int) : SismoState()
    data class Error(val message: String) : SismoState()
}

class SismoViewModel(private val repository: SismoRepository) : ViewModel() {

    private val _estado = MutableStateFlow<SismoState>(SismoState.Loading)
    val estado: StateFlow<SismoState> = _estado.asStateFlow()

    private val _refrescando = MutableStateFlow(false)

    /** True solo durante un pull-to-refresh del usuario; el polling no lo activa. */
    val refrescando: StateFlow<Boolean> = _refrescando.asStateFlow()

    // Distancia máxima desde Chillán (en km, CALCULADA CON HAVERSINE)
    private val distanciaMaxima = 100

    // Job para polling automático
    private var pollingJob: Job? = null

    // Intervalo de actualización en milisegundos (15 segundos - casi tiempo real)
    private val intervaloActualizacion = 15_000L

    init {
        cargarSismos()
    }

    /**
     * Carga sismos del API y los filtra
     */
    fun cargarSismos(manual: Boolean = false, polling: Boolean = false) {
        val recarga = _estado.value is SismoState.Success
        // El polling nunca muestra Loading ni degrada el contenido existente
        if (!recarga && !polling) {
            _estado.value = SismoState.Loading
        }
        _refrescando.value = manual && recarga
        viewModelScope.launch {
            try {
                val resultado = repository.obtenerSismosCercanos(distanciaMaxima)
                _estado.value = SismoState.Success(resultado.cercanos, resultado.total)
            } catch (e: Exception) {
                if (!polling) _estado.value = SismoState.Error(e.message ?: "Error al cargar sismos")
            } finally {
                _refrescando.value = false
            }
        }
    }

    /**
     * Inicia polling automático.
     * Debe llamarse desde la visibilidad de la pestaña: se pausa cuando no está visible.
     */
    fun iniciarPolling() {
        pollingJob?.cancel()
        pollingJob = viewModelScope.launch {
            while (isActive) {
                delay(intervaloActualizacion)
                if (isActive) {
                    cargarSismos(polling = true)
                }
            }
        }
    }

    /**
     * Detiene el polling (llamar desde la pausa de la pestaña)
     */
    fun detenerPolling() {
        pollingJob?.cancel()
        pollingJob = null
    }

    override fun onCleared() {
        super.onCleared()
        detenerPolling()
    }
}
