package cl.machukeitor.datoschillan.di

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import cl.machukeitor.datoschillan.viewmodel.ClimaViewModel
import cl.machukeitor.datoschillan.viewmodel.FarmaciaViewModel
import cl.machukeitor.datoschillan.viewmodel.CalidadAireViewModel
import cl.machukeitor.datoschillan.viewmodel.InicioViewModel
import cl.machukeitor.datoschillan.viewmodel.SismoViewModel

class ViewModelFactory : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T = when {
        modelClass.isAssignableFrom(CalidadAireViewModel::class.java) ->
            CalidadAireViewModel(ServiceLocator.sincaRepository)

        modelClass.isAssignableFrom(FarmaciaViewModel::class.java) ->
            FarmaciaViewModel(ServiceLocator.farmaciaRepository)

        modelClass.isAssignableFrom(SismoViewModel::class.java) ->
            SismoViewModel(ServiceLocator.sismoRepository)

        modelClass.isAssignableFrom(ClimaViewModel::class.java) ->
            ClimaViewModel(ServiceLocator.climaRepository)

        modelClass.isAssignableFrom(InicioViewModel::class.java) ->
            InicioViewModel(
                ServiceLocator.climaRepository,
                ServiceLocator.sincaRepository,
                ServiceLocator.feriadoRepository,
                ServiceLocator.indicadoresRepository
            )

        else -> throw IllegalArgumentException("ViewModel desconocido: ${modelClass.name}")
    } as T
}
