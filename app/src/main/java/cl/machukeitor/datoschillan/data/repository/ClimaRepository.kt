package cl.machukeitor.datoschillan.data.repository

import cl.machukeitor.datoschillan.api.ClimaApi
import cl.machukeitor.datoschillan.model.Clima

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
            diaNoche = climaActual.obtenerIndicadorDiaNoche()
        )
    }
}
