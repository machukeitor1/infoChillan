package cl.machukeitor.datoschillan.data.repository

import cl.machukeitor.datoschillan.api.FarmaciaApi
import cl.machukeitor.datoschillan.model.Farmacia

class FarmaciaRepository(private val api: FarmaciaApi) {

    suspend fun obtenerFarmaciasTurno(): List<Farmacia> =
        filtrarChillan(api.getLocalesTurnos())

    fun filtrarChillan(todas: List<Farmacia>): List<Farmacia> {
        val comunasValidas = listOf("CHILLAN", "CHILLAN VIEJO")
        return todas.filter { f ->
            val comunaNormalizada = f.comunaNombre.uppercase()
                .replace("Á", "A")
                .trim()
            comunasValidas.contains(comunaNormalizada)
        }
    }
}
