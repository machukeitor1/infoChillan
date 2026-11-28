package cl.machukeitor.datoschillan.model

import com.google.gson.annotations.SerializedName
import java.time.LocalDate

/**
 * Respuesta de Open-Meteo API para clima actual
 */
data class ClimaResponse(
    @SerializedName("current")
    val current: ClimaActual?,
    @SerializedName("timezone")
    val timezone: String?,
    @SerializedName("daily")
    val diario: Diario? = null
)

/**
 * Pronóstico diario de Open-Meteo (listas paralelas por día)
 */
data class Diario(
    @SerializedName("time")
    val fechas: List<String>?,
    @SerializedName("weather_code")
    val codigos: List<Int?>?,
    @SerializedName("temperature_2m_max")
    val maximas: List<Double?>?,
    @SerializedName("temperature_2m_min")
    val minimas: List<Double?>?,
    @SerializedName("precipitation_probability_max")
    val probLluvia: List<Int?>?,
    @SerializedName("uv_index_max")
    val uvMax: List<Double?>?
)

data class PronosticoDia(
    val fecha: LocalDate,
    val codigo: Int,
    val maxima: Double,
    val minima: Double,
    val probLluvia: Int?,
    val uvMax: Double?
)

/**
 * Datos del clima actual
 */
data class ClimaActual(
    @SerializedName("temperature_2m")
    val temperatura: Double,

    @SerializedName("relative_humidity_2m")
    val humedad: Int,

    @SerializedName("weather_code")
    val codigoClima: Int,

    @SerializedName("wind_speed_10m")
    val velocidadViento: Double,

    @SerializedName("apparent_temperature")
    val sensacionTermica: Double?,

    @SerializedName("precipitation")
    val precipitacion: Double?,

    @SerializedName("pressure_msl")
    val presion: Double?,

    @SerializedName("wind_direction_10m")
    val direccionViento: Int?,

    @SerializedName("time")
    val tiempo: String,

    @SerializedName("uv_index")
    val uv: Double? = null,

    @SerializedName("is_day")
    val esDia: Int? = null
) {
    fun obtenerDescripcion(): String = when (codigoClima) {
        0 -> "Cielo despejado"
        1, 2 -> "Parcialmente nublado"
        3 -> "Nublado"
        45, 48 -> "Niebla"
        51, 53, 55 -> "Llovizna"
        56, 57 -> "Llovizna helada"
        61, 63, 65 -> "Lluvia"
        66, 67 -> "Lluvia helada"
        71, 73, 75 -> "Nieve"
        77 -> "Nieve granulada"
        80, 81, 82 -> "Lluvia fuerte"
        85, 86 -> "Chubascos de nieve"
        95 -> "Tormenta eléctrica"
        96, 99 -> "Tormenta con granizo"
        else -> "Desconocido"
    }

    fun esDeNoche(): Boolean {
        return try {
            val hora = tiempo.split("T").getOrNull(1)?.split(":")?.firstOrNull()?.toInt() ?: 12
            hora >= 18 || hora < 6
        } catch (e: Exception) {
            false
        }
    }

    fun obtenerEmoji(): String {
        val noche = esDeNoche()
        return when (codigoClima) {
            0 -> if (noche) "🌙" else "☀️"
            1, 2 -> if (noche) "🌙" else "⛅"
            3 -> "☁️"
            45, 48 -> "🌫️"
            51, 53, 55 -> "🌦️"
            56, 57 -> "🌧️❄️"
            61, 63, 65 -> "🌧️"
            66, 67 -> "🌧️❄️"
            71, 73, 75 -> "🌨️"
            77 -> "❄️"
            80, 81, 82 -> "⛈️"
            85, 86 -> "🌨️❄️"
            95, 96, 99 -> "⚡"
            else -> "❓"
        }
    }

    fun obtenerIndicadorDiaNoche(): String = if (esDeNoche()) "🌙 Noche" else "☀️ Día"

    fun obtenerDireccionVientoTexto(): String {
        val dir = direccionViento ?: return "--"
        return when (dir) {
            in 338..360, in 0..22 -> "N"
            in 23..67 -> "NE"
            in 68..112 -> "E"
            in 113..157 -> "SE"
            in 158..202 -> "S"
            in 203..247 -> "SO"
            in 248..292 -> "O"
            in 293..337 -> "NO"
            else -> "--"
        }
    }

    fun obtenerRecomendacion(): String = when {
        temperatura < 5 -> "Bacán cachetero, lleva bien abierto 🥶"
        temperatura in 5.0..10.0 -> "Hace frío de óseo, abrigo + bufanda 🧥"
        temperatura in 10.0..15.0 -> "Día frío, lleva suéter grueso 🧶"
        temperatura in 15.0..20.0 -> "Clima bacán, polera + suéter ligero 👕"
        temperatura in 20.0..25.0 -> "Día cálido, protector solar sí o sí ☀️"
        temperatura > 25 -> "Calor de la perra, hidratate nomás 💧"
        else -> "Clima normal po"
    }
}

/**
 * Modelo simplificado para la UI
 */
data class Clima(
    val temperatura: Double,
    val humedad: Int,
    val descripcion: String,
    val emoji: String,
    val velocidadViento: Double,
    val sensacionTermica: Double?,
    val precipitacion: Double?,
    val presion: Double?,
    val direccionVientoTexto: String,
    val recomendacion: String,
    val hora: String,
    val diaNoche: String,
    val uv: Double? = null,
    val esDeDia: Boolean = true,
    val pronostico: List<PronosticoDia> = emptyList(),
    val codigoActual: Int = 0
)

