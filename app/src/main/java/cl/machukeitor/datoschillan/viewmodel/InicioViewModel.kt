package cl.machukeitor.datoschillan.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.machukeitor.datoschillan.data.repository.ClimaRepository
import cl.machukeitor.datoschillan.data.repository.FeriadoRepository
import cl.machukeitor.datoschillan.data.repository.IndicadoresRepository
import cl.machukeitor.datoschillan.data.repository.SincaRepository
import cl.machukeitor.datoschillan.domain.ResumenAire
import cl.machukeitor.datoschillan.domain.Saludo
import cl.machukeitor.datoschillan.domain.resumirAire
import cl.machukeitor.datoschillan.domain.saludoPara
import cl.machukeitor.datoschillan.model.Clima
import cl.machukeitor.datoschillan.model.FeriadoProximo
import cl.machukeitor.datoschillan.model.Indicadores
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDateTime

sealed interface EstadoTarjeta<out T> {
    object Cargando : EstadoTarjeta<Nothing>
    data class Listo<T>(val dato: T) : EstadoTarjeta<T>
    data class Error(val mensaje: String) : EstadoTarjeta<Nothing>
}

data class InicioUiState(
    val saludo: Saludo,
    val clima: EstadoTarjeta<Clima>,
    val aire: EstadoTarjeta<ResumenAire?>,
    val feriado: EstadoTarjeta<FeriadoProximo?>,
    val indicadores: EstadoTarjeta<Indicadores>
)

class InicioViewModel(
    private val clima: ClimaRepository,
    private val sinca: SincaRepository,
    private val feriados: FeriadoRepository,
    private val indicadores: IndicadoresRepository,
    private val ahora: () -> LocalDateTime = LocalDateTime::now
) : ViewModel() {

    private val _estado = MutableStateFlow(
        InicioUiState(
            saludo = saludoPara(ahora().hour),
            clima = EstadoTarjeta.Cargando,
            aire = EstadoTarjeta.Cargando,
            feriado = EstadoTarjeta.Cargando,
            indicadores = EstadoTarjeta.Cargando
        )
    )
    val estado: StateFlow<InicioUiState> = _estado.asStateFlow()

    init {
        cargar()
    }

    fun cargar() {
        val momento = ahora()
        _estado.update { it.copy(saludo = saludoPara(momento.hour)) }
        viewModelScope.launch {
            lanzar({ clima.obtenerClimaChillan() }) { e -> _estado.update { it.copy(clima = e) } }
        }
        viewModelScope.launch {
            lanzar({ resumirAire(sinca.obtenerEstacionesChillan()) }) { e -> _estado.update { it.copy(aire = e) } }
        }
        viewModelScope.launch {
            lanzar({ feriados.proximoFeriado(momento.toLocalDate()) }) { e -> _estado.update { it.copy(feriado = e) } }
        }
        viewModelScope.launch {
            lanzar({ indicadores.obtener() }) { e -> _estado.update { it.copy(indicadores = e) } }
        }
    }

    private suspend fun <T> lanzar(carga: suspend () -> T, publicar: (EstadoTarjeta<T>) -> Unit) {
        try {
            publicar(EstadoTarjeta.Listo(carga()))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            publicar(EstadoTarjeta.Error(e.message ?: "Error al cargar"))
        }
    }
}
