package cl.machukeitor.datoschillan.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.machukeitor.datoschillan.data.repository.ClimaRepository
import cl.machukeitor.datoschillan.model.Clima
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

sealed class ClimaState {
    object Loading : ClimaState()
    data class Success(val clima: Clima) : ClimaState()
    data class Error(val message: String) : ClimaState()
}

class ClimaViewModel(private val repository: ClimaRepository) : ViewModel() {

    private val _state = MutableLiveData<ClimaState>()
    val state: LiveData<ClimaState> = _state

    private var pollingJob: Job? = null
    private val intervaloActualizacion = 30_000L  // 30 segundos para datos más frescos

    init {
        cargarClima()
    }

    fun cargarClima() {
        if (_state.value !is ClimaState.Success) {
            _state.value = ClimaState.Loading
        }
        viewModelScope.launch {
            try {
                val clima = repository.obtenerClimaChillan()
                _state.value = ClimaState.Success(clima)
            } catch (e: Exception) {
                _state.value = ClimaState.Error(e.message ?: "Error al cargar clima")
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
                    cargarClima()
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
