package cl.machukeitor.datoschillan.data.repository

import cl.machukeitor.datoschillan.api.FeriadoApi
import cl.machukeitor.datoschillan.model.Feriado
import cl.machukeitor.datoschillan.model.FeriadoProximo
import java.time.LocalDate
import java.time.temporal.ChronoUnit

class FeriadoRepository(private val api: FeriadoApi) {

    suspend fun proximoFeriado(hoy: LocalDate): FeriadoProximo? {
        for (anio in hoy.year..hoy.year + 1) {
            val proximo = feriadosDelAnio(anio)
                .filter { !it.fecha.isBefore(hoy) }
                .minByOrNull { it.fecha }
            if (proximo != null) {
                return FeriadoProximo(proximo, ChronoUnit.DAYS.between(hoy, proximo.fecha))
            }
        }
        return null
    }

    private suspend fun feriadosDelAnio(anio: Int): List<Feriado> {
        val delApi = api.delAnio(anio).data.orEmpty().mapNotNull { dto ->
            val titulo = dto.title ?: return@mapNotNull null
            val fecha = try {
                LocalDate.parse(dto.date ?: return@mapNotNull null)
            } catch (e: Exception) {
                return@mapNotNull null
            }
            Feriado(fecha, titulo, dto.extra.orEmpty().contains("irrenunciable", ignoreCase = true))
        }
        val natalicio = LocalDate.of(anio, 8, 20)
        return if (delApi.any { it.fecha == natalicio }) delApi
        else delApi + Feriado(natalicio, NATALICIO_CHILLAN, irrenunciable = false)
    }

    private companion object {
        const val NATALICIO_CHILLAN = "Natalicio de Bernardo O'Higgins (Chillán y Chillán Viejo)"
    }
}
