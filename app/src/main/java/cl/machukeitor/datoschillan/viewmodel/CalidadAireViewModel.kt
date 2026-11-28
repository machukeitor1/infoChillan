package cl.machukeitor.datoschillan.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.machukeitor.datoschillan.data.repository.SincaRepository
import cl.machukeitor.datoschillan.model.Station
import kotlinx.coroutines.launch

sealed class CalidadAireState {
    object Loading : CalidadAireState()
    data class Success(val stations: List<Station>) : CalidadAireState()
    data class Error(val message: String) : CalidadAireState()
}

class CalidadAireViewModel(private val repository: SincaRepository) : ViewModel() {

    private val _uiState = MutableLiveData<CalidadAireState>()
    val uiState: LiveData<CalidadAireState> = _uiState

    init {
        cargarEstaciones()
    }

    fun cargarEstaciones() {
        if (_uiState.value !is CalidadAireState.Success) {
            _uiState.value = CalidadAireState.Loading
        }
        viewModelScope.launch {
            try {
                val filtradas = repository.obtenerEstacionesChillan()
                _uiState.value = if (filtradas.isEmpty()) {
                    CalidadAireState.Error("No se encontraron estaciones para Chillán")
                } else {
                    CalidadAireState.Success(filtradas)
                }
            } catch (e: Exception) {
                _uiState.value = CalidadAireState.Error(e.message ?: "Error al cargar datos")
            }
        }
    }
}
