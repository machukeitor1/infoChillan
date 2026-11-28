package cl.machukeitor.datoschillan.model

import com.google.gson.annotations.SerializedName

/**
 * Sismo tal como lo entrega la API. La lógica de dominio (ubicación, distancia
 * a Chillán, descripciones) vive en [cl.machukeitor.datoschillan.domain.SismoDomain].
 */
data class Sismo(
    @SerializedName("Fecha")             val fecha: String,
    @SerializedName("Profundidad")       val profundidad: String,
    @SerializedName("Magnitud")          val magnitud: String,
    @SerializedName("RefGeografica")     val refGeografica: String,
    @SerializedName("FechaUpdate")       val fechaUpdate: String
) {
    /**
     * Magnitud como Double
     */
    fun magnitudDouble(): Double = magnitud.toDoubleOrNull() ?: 0.0

    /**
     * Profundidad en km
     */
    fun profundidadInt(): Int = profundidad.toIntOrNull() ?: 0
}
