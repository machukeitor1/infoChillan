package cl.machukeitor.datoschillan.data.repository

import cl.machukeitor.datoschillan.api.ClimaApi
import cl.machukeitor.datoschillan.model.Clima
import cl.machukeitor.datoschillan.model.Diario
import cl.machukeitor.datoschillan.model.PronosticoDia
import java.time.LocalDate

class ClimaRepository(private val api: ClimaApi) {

    suspend fun obtenerClimaChillan(): Clima {
        val response = api.getClimaChillan()
        val climaActual = response.current ?: throw IllegalStateException("Sin datos de clima")

        return Clima(
            temperatura = climaActual.temperatura,
            humedad = climaActual.humedad,
            descripcion = climaActual.obtenerDescripcion(),
            emoji = climaActual.obtenerEmoji(),
            velocidadViento = climaActual.velocidadViento,
            sensacionTermica = climaActual.sensacionTermica,
            precipitacion = climaActual.precipitacion,
            presion = climaActual.presion,
            direccionVientoTexto = climaActual.obtenerDireccionVientoTexto(),
            recomendacion = climaActual.obtenerRecomendacion(),
            hora = climaActual.tiempo,
            diaNoche = climaActual.obtenerIndicadorDiaNoche(),
            uv = climaActual.uv,
            esDeDia = climaActual.esDia != 0,
            pronostico = armarPronostico(response.diario),
            codigoActual = climaActual.codigoClima
        )
    }

    private fun armarPronostico(diario: Diario?): List<PronosticoDia> {
        val fechas = diario?.fechas ?: return emptyList()
        return fechas.indices.mapNotNull { i ->
            val fecha = runCatching { LocalDate.parse(fechas[i]) }.getOrNull() ?: return@mapNotNull null
            val codigo = diario.codigos?.getOrNull(i) ?: return@mapNotNull null
            val maxima = diario.maximas?.getOrNull(i) ?: return@mapNotNull null
            val minima = diario.minimas?.getOrNull(i) ?: return@mapNotNull null
            PronosticoDia(
                fecha = fecha,
                codigo = codigo,
                maxima = maxima,
                minima = minima,
                probLluvia = diario.probLluvia?.getOrNull(i),
                uvMax = diario.uvMax?.getOrNull(i)
            )
        }
    }
}

