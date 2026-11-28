package cl.machukeitor.datoschillan.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.machukeitor.datoschillan.data.repository.SincaRepository
import cl.machukeitor.datoschillan.model.Station
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class CalidadAireState {
    object Loading : CalidadAireState()
    data class Success(val stations: List<Station>) : CalidadAireState()
    data class Error(val message: String) : CalidadAireState()
}

class CalidadAireViewModel(private val repository: SincaRepository) : ViewModel() {

    private val _estado = MutableStateFlow<CalidadAireState>(CalidadAireState.Loading)
    val estado: StateFlow<CalidadAireState> = _estado.asStateFlow()

    init {
        cargarEstaciones()
    }

    fun cargarEstaciones() {
        if (_estado.value !is CalidadAireState.Success) {
            _estado.value = CalidadAireState.Loading
        }
        viewModelScope.launch {
            try {
                val filtradas = repository.obtenerEstacionesChillan()
                _estado.value = if (filtradas.isEmpty()) {
                    CalidadAireState.Error("No se encontraron estaciones para Chillán")
                } else {
                    CalidadAireState.Success(filtradas)
                }
            } catch (e: Exception) {
                _estado.value = CalidadAireState.Error(e.message ?: "Error al cargar datos")
            }
        }
    }
}
