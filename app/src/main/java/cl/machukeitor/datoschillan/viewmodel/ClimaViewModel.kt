package cl.machukeitor.datoschillan.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.machukeitor.datoschillan.data.repository.ClimaRepository
import cl.machukeitor.datoschillan.model.Clima
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

sealed class ClimaState {
    object Loading : ClimaState()
    data class Success(val clima: Clima) : ClimaState()
    data class Error(val message: String) : ClimaState()
}

class ClimaViewModel(private val repository: ClimaRepository) : ViewModel() {

    private val _estado = MutableStateFlow<ClimaState>(ClimaState.Loading)
    val estado: StateFlow<ClimaState> = _estado.asStateFlow()

    private val _refrescando = MutableStateFlow(false)

    /** True solo durante un pull-to-refresh del usuario; el polling no lo activa. */
    val refrescando: StateFlow<Boolean> = _refrescando.asStateFlow()

    private var pollingJob: Job? = null
    private val intervaloActualizacion = 30_000L  // 30 segundos para datos más frescos

    init {
        cargarClima()
    }

    fun cargarClima(manual: Boolean = false, polling: Boolean = false) {
        val recarga = _estado.value is ClimaState.Success
        // El polling nunca muestra Loading ni degrada el contenido existente
        if (!recarga && !polling) {
            _estado.value = ClimaState.Loading
        }
        _refrescando.value = manual && recarga
        viewModelScope.launch {
            try {
                val clima = repository.obtenerClimaChillan()
                _estado.value = ClimaState.Success(clima)
            } catch (e: Exception) {
                if (!polling) _estado.value = ClimaState.Error(e.message ?: "Error al cargar clima")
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
                    cargarClima(polling = true)
                }
            }
        }
    }

    fun detenerPolling() {
        pollingJob?.cancel()
        pollingJob = null
    }

    override fun onCleared() {
        super.onCleared()
        detenerPolling()
    }
}