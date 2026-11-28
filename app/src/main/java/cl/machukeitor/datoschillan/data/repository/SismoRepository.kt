package cl.machukeitor.datoschillan.data.repository

import cl.machukeitor.datoschillan.api.SismoApi
import cl.machukeitor.datoschillan.domain.SismoDomain
import cl.machukeitor.datoschillan.model.Sismo

data class SismosResult(
    val cercanos: List<Sismo>,
    val total: Int
)

class SismoRepository(private val api: SismoApi) {

    suspend fun obtenerSismos(): List<Sismo> = api.getSismos()

    suspend fun obtenerSismosCercanos(distanciaMaxima: Int = 100): SismosResult {
        val todos = api.getSismos()
        return SismosResult(
            cercanos = filtrarCercanos(todos, distanciaMaxima),
            total = todos.size
        )
    }

    fun filtrarCercanos(todos: List<Sismo>, distanciaMaxima: Int = 100): List<Sismo> =
        todos
            .filter { sismo -> SismoDomain.estaCercano(sismo.refGeografica, distanciaMaxima) }
            .sortedByDescending { it.magnitud.toDoubleOrNull() ?: 0.0 }
}
