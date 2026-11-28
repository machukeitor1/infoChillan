package cl.machukeitor.datoschillan.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.machukeitor.datoschillan.data.repository.SismoRepository
import cl.machukeitor.datoschillan.model.Sismo
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

sealed class SismoState {
    object Loading : SismoState()
    data class Success(val sismosCercanos: List<Sismo>, val total: Int) : SismoState()
    data class Error(val message: String) : SismoState()
}

class SismoViewModel(private val repository: SismoRepository) : ViewModel() {

    private val _state = MutableLiveData<SismoState>()
    val state: LiveData<SismoState> = _state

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
    fun cargarSismos() {
        if (_state.value !is SismoState.Success) {
            _state.value = SismoState.Loading
        }
        viewModelScope.launch {
            try {
                val resultado = repository.obtenerSismosCercanos(distanciaMaxima)
                _state.value = SismoState.Success(resultado.cercanos, resultado.total)
            } catch (e: Exception) {
                _state.value = SismoState.Error(e.message ?: "Error al cargar sismos")
            }
        }
    }

    /**
     * Inicia polling automático.
     * Debe llamarse desde onResume del Fragment: se pausa cuando no está visible.
     */
    fun iniciarPolling() {
        pollingJob?.cancel()
        pollingJob = viewModelScope.launch {
            while (isActive) {
                delay(intervaloActualizacion)
                if (isActive) {
                    cargarSismos()
                }
            }
        }
    }

    /**
     * Detiene el polling (llamar desde onPause del Fragment)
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
