package cl.machukeitor.datoschillan.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.machukeitor.datoschillan.data.repository.FarmaciaRepository
import cl.machukeitor.datoschillan.model.Farmacia
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class FarmaciaState {
    object Loading : FarmaciaState()
    data class Success(val farmacias: List<Farmacia>) : FarmaciaState()
    data class Error(val message: String) : FarmaciaState()
}

class FarmaciaViewModel(private val repository: FarmaciaRepository) : ViewModel() {

    private val _estado = MutableStateFlow<FarmaciaState>(FarmaciaState.Loading)
    val estado: StateFlow<FarmaciaState> = _estado.asStateFlow()

    private val _refrescando = MutableStateFlow(false)

    /** True solo mientras una recarga (con contenido ya visible) consulta el repositorio. */
    val refrescando: StateFlow<Boolean> = _refrescando.asStateFlow()

    init {
        cargarFarmacias()
    }

    fun cargarFarmacias() {
        val recarga = _estado.value is FarmaciaState.Success
        if (!recarga) {
            _estado.value = FarmaciaState.Loading
        }
        _refrescando.value = recarga
        viewModelScope.launch {
            try {
                val filtradas = repository.obtenerFarmaciasTurno()
                _estado.value = FarmaciaState.Success(filtradas)
            } catch (e: Exception) {
                _estado.value = FarmaciaState.Error(e.message ?: "Error al cargar farmacias")
            } finally {
                _refrescando.value = false
            }
        }
    }
}
