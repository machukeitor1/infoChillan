package cl.machukeitor.datoschillan.data.repository

import cl.machukeitor.datoschillan.api.SincaApi
import cl.machukeitor.datoschillan.model.Station

class SincaRepository(private val api: SincaApi) {

    suspend fun obtenerEstacionesChillan(): List<Station> =
        filtrarEstacionesChillan(api.getEstaciones())

    fun filtrarEstacionesChillan(todas: List<Station>): List<Station> =
        todas.filter { estacion ->
            val nombreNormalizado = estacion.nombre.uppercase()
            val comunaNormalizada = estacion.comuna.uppercase()
                .replace("Á", "A")
                .replace("É", "E")
                .replace("Í", "I")
                .replace("Ó", "O")
                .replace("Ú", "U")

            val esEstacionValida = nombreNormalizado.contains("INIA") ||
                    nombreNormalizado.contains("PUREN")
            val esChillan = comunaNormalizada.contains("CHILLAN")

            esEstacionValida && esChillan
        }
}
