package cl.machukeitor.datoschillan.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.machukeitor.datoschillan.data.repository.FarmaciaRepository
import cl.machukeitor.datoschillan.model.Farmacia
import kotlinx.coroutines.launch

sealed class FarmaciaState {
    object Loading : FarmaciaState()
    data class Success(val farmacias: List<Farmacia>) : FarmaciaState()
    data class Error(val message: String) : FarmaciaState()
}

class FarmaciaViewModel(private val repository: FarmaciaRepository) : ViewModel() {

    private val _state = MutableLiveData<FarmaciaState>()
    val state: LiveData<FarmaciaState> = _state

    init {
        cargarFarmacias()
    }

    fun cargarFarmacias() {
        if (_state.value !is FarmaciaState.Success) {
            _state.value = FarmaciaState.Loading
        }
        viewModelScope.launch {
            try {
                val filtradas = repository.obtenerFarmaciasTurno()
                _state.value = FarmaciaState.Success(filtradas)
            } catch (e: Exception) {
                _state.value = FarmaciaState.Error(e.message ?: "Error al cargar farmacias")
            }
        }
    }
}
