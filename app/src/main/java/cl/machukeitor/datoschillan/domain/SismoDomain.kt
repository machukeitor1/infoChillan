package cl.machukeitor.datoschillan.domain

import cl.machukeitor.datoschillan.model.GeoData
import cl.machukeitor.datoschillan.model.Sismo
import cl.machukeitor.datoschillan.model.Ubicacion

/**
 * Capa de dominio para lógica de negocio de sismos.
 * Separa la lógica de parsing, cálculos de distancia y descripciones del modelo de datos.
 */
object SismoDomain {

    /**
     * Extrae el lugar mencionado: "Mina La Escondida" de "61 km al O de Mina La Escondida"
     */
    fun extraerLugar(refGeografica: String): String {
        val partes = refGeografica.split(" de ")
        return if (partes.size > 1) partes.drop(1).joinToString(" de ") else refGeografica
    }

    /**
     * Obtiene la ubicación usando GeoData a partir de la referencia geográfica
     */
    fun obtenerUbicacion(refGeografica: String): Ubicacion? {
        val lugar = extraerLugar(refGeografica)
        return GeoData.obtenerUbicacion(lugar)
    }

    /**
     * Rumbos (grados desde el norte, sentido horario) de la rosa de 16 vientos
     * en la notación del CSN, donde "O" es oeste.
     */
    private val rumbos = mapOf(
        "N" to 0.0, "NNE" to 22.5, "NE" to 45.0, "ENE" to 67.5,
        "E" to 90.0, "ESE" to 112.5, "SE" to 135.0, "SSE" to 157.5,
        "S" to 180.0, "SSO" to 202.5, "SO" to 225.0, "OSO" to 247.5,
        "O" to 270.0, "ONO" to 292.5, "NO" to 315.0, "NNO" to 337.5
    )

    /**
     * Estima el epicentro a partir de "61 km al O de Mina La Escondida":
     * parte desde el lugar de referencia y avanza la distancia indicada en ese rumbo.
     * Si el texto no trae distancia o rumbo reconocible, devuelve el lugar de referencia.
     */
    fun calcularEpicentro(refGeografica: String): Ubicacion? {
        val referencia = obtenerUbicacion(refGeografica) ?: return null
        val distancia = extraerDistanciaReportada(refGeografica) ?: return referencia
        val rumbo = rumbos[extraerDireccionCardinal(refGeografica)] ?: return referencia
        return referencia.desplazar(distancia.toDouble(), rumbo)
    }

    /**
     * Calcula la distancia REAL en km desde Chillán hasta el epicentro estimado (Haversine)
     */
    fun calcularDistanciaReal(refGeografica: String): Double? {
        val epicentro = calcularEpicentro(refGeografica) ?: return null
        return GeoData.CHILLAN.distanciaA(epicentro)
    }

    /**
     * Extrae la distancia reportada del texto "61 km al O de..."
     * (Esta puede no ser la distancia a Chillán)
     */
    fun extraerDistanciaReportada(refGeografica: String): Int? = try {
        val regex = Regex("(\\d+)\\s*km")
        val match = regex.find(refGeografica)
        match?.groupValues?.get(1)?.toInt()
    } catch (e: Exception) {
        null
    }

    /**
     * Devuelve true si el sismo está a menos de maxDist km de Chillán
     * Usa cálculo real con Haversine
     */
    fun estaCercano(refGeografica: String, maxDist: Int = 100): Boolean {
        val distReal = calcularDistanciaReal(refGeografica) ?: return false
        return distReal <= maxDist
    }

    /**
     * Extrae dirección cardinal: "O" de "al O de"
     */
    fun extraerDireccionCardinal(refGeografica: String): String {
        val regex = Regex("al\\s+([NSEO]+)")
        return regex.find(refGeografica)?.groupValues?.get(1) ?: ""
    }

    /**
     * Genera descripción con distancia real calculada
     */
    fun descripcion(sismo: Sismo): String {
        val mag = sismo.magnitud.toDoubleOrNull() ?: 0.0
        val prof = sismo.profundidad.toIntOrNull() ?: 0
        val distReal = calcularDistanciaReal(sismo.refGeografica)

        return if (distReal != null) {
            "Magnitud $mag • ${prof}km profundidad • %.0f km de Chillán".format(distReal)
        } else {
            "Magnitud $mag • ${prof}km profundidad • Ubicación desconocida"
        }
    }

    /**
     * Descripción corta para mostrar en lista
     */
    fun descripcionCorta(sismo: Sismo): String {
        val distReal = calcularDistanciaReal(sismo.refGeografica)
        return if (distReal != null) {
            "%.0f km de Chillán".format(distReal)
        } else {
            "Distancia desconocida"
        }
    }
}