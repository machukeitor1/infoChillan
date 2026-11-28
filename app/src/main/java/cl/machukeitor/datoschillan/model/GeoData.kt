package cl.machukeitor.datoschillan.model

import java.text.Normalizer
import kotlin.math.*

/**
 * Representa una ubicación geográfica con coordenadas
 */
data class Ubicacion(
    val nombre: String,
    val latitud: Double,
    val longitud: Double
) {
    /**
     * Calcula distancia en km a otra ubicación usando fórmula de Haversine
     */
    fun distanciaA(otra: Ubicacion): Double {
        val radioTierra = 6371.0 // km

        val dLat = Math.toRadians(otra.latitud - this.latitud)
        val dLng = Math.toRadians(otra.longitud - this.longitud)

        val a = sin(dLat / 2) * sin(dLat / 2) +
                cos(Math.toRadians(this.latitud)) * cos(Math.toRadians(otra.latitud)) *
                sin(dLng / 2) * sin(dLng / 2)

        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return radioTierra * c
    }

    /**
     * Punto que queda a [distanciaKm] de esta ubicación en el rumbo [rumboGrados]
     * (0 = norte, 90 = este), sobre una esfera de radio terrestre.
     */
    fun desplazar(distanciaKm: Double, rumboGrados: Double): Ubicacion {
        val radioTierra = 6371.0
        val d = distanciaKm / radioTierra
        val rumbo = Math.toRadians(rumboGrados)
        val lat1 = Math.toRadians(latitud)
        val lng1 = Math.toRadians(longitud)

        val lat2 = asin(sin(lat1) * cos(d) + cos(lat1) * sin(d) * cos(rumbo))
        val lng2 = lng1 + atan2(sin(rumbo) * sin(d) * cos(lat1), cos(d) - sin(lat1) * sin(lat2))

        return Ubicacion("Epicentro estimado", Math.toDegrees(lat2), Math.toDegrees(lng2))
    }
}

/**
 * Base de datos de lugares de Chile con sus coordenadas.
 * Chillán está en: -36.6063, -72.1030
 */
object GeoData {

    // Ubicación de referencia: Chillán, Ñuble
    val CHILLAN = Ubicacion("Chillán", -36.6063, -72.1030)

    /**
     * Lugares usados como referencia geográfica por el CSN, con coordenadas del pueblo
     * (verificadas contra OpenStreetMap). Incluye las comunas de Ñuble y las cercanas de
     * Biobío y Maule, aunque algunas queden a más de 100 km: así la distancia es correcta.
     */
    private val lugares = mapOf(
        // ── ÑUBLE ──
        "Chillán" to Ubicacion("Chillán", -36.6067, -72.1033),
        "Chillán Viejo" to Ubicacion("Chillán Viejo", -36.6230, -72.1317),
        "San Nicolás" to Ubicacion("San Nicolás", -36.4853, -72.2121),
        "Pinto" to Ubicacion("Pinto", -36.7036, -71.8923),
        "San Ignacio" to Ubicacion("San Ignacio", -36.7998, -72.0304),
        "Bulnes" to Ubicacion("Bulnes", -36.7423, -72.2987),
        "Coihueco" to Ubicacion("Coihueco", -36.6288, -71.8319),
        "San Carlos" to Ubicacion("San Carlos", -36.3792, -72.0180),
        "Portezuelo" to Ubicacion("Portezuelo", -36.5274, -72.4285),
        "El Carmen" to Ubicacion("El Carmen", -36.8979, -72.0246),
        "Ninhue" to Ubicacion("Ninhue", -36.3936, -72.3976),
        "Pemuco" to Ubicacion("Pemuco", -36.9767, -72.0989),
        "Quillón" to Ubicacion("Quillón", -36.8084, -72.5054),
        "Ñiquén" to Ubicacion("Ñiquén", -36.2824, -71.9527),
        "Ranquil" to Ubicacion("Ránquil", -36.6399, -72.6037),
        "Recinto" to Ubicacion("Recinto", -36.8464, -71.6569),
        "Trehuaco" to Ubicacion("Trehuaco", -36.4323, -72.6153),
        "Quirihue" to Ubicacion("Quirihue", -36.2827, -72.5408),
        "Coelemu" to Ubicacion("Coelemu", -36.4876, -72.7023),
        "Yungay" to Ubicacion("Yungay", -37.1194, -72.0189),
        "Cobquecura" to Ubicacion("Cobquecura", -36.1318, -72.7915),
        "San Fabián" to Ubicacion("San Fabián", -36.5533, -71.5486),

        // ── BIOBÍO ──
        "Cabrero" to Ubicacion("Cabrero", -37.0358, -72.4027),
        "Florida" to Ubicacion("Florida", -36.8253, -72.6614),
        "Yumbel" to Ubicacion("Yumbel", -37.0979, -72.5623),
        "Huépil" to Ubicacion("Huépil", -37.2402, -71.9419),
        "Tomé" to Ubicacion("Tomé", -36.6171, -72.9575),
        "Tucapel" to Ubicacion("Tucapel", -37.2926, -71.9495),
        "Penco" to Ubicacion("Penco", -36.7386, -72.9938),
        "Hualqui" to Ubicacion("Hualqui", -36.9759, -72.9384),
        "Concepción" to Ubicacion("Concepción", -36.8271, -73.0502),
        "Antuco" to Ubicacion("Antuco", -37.3300, -71.6792),
        "Chiguayante" to Ubicacion("Chiguayante", -36.9292, -73.0237),
        "Hualpén" to Ubicacion("Hualpén", -36.7928, -73.0943),
        "Talcahuano" to Ubicacion("Talcahuano", -36.7145, -73.1141),
        "San Pedro de la Paz" to Ubicacion("San Pedro de la Paz", -36.8414, -73.1040),
        "Laja" to Ubicacion("Laja", -37.2795, -72.7149),
        "San Rosendo" to Ubicacion("San Rosendo", -37.2631, -72.7240),
        "Quilleco" to Ubicacion("Quilleco", -37.4710, -71.9803),
        "Santa Juana" to Ubicacion("Santa Juana", -37.1738, -72.9426),
        "Los Ángeles" to Ubicacion("Los Ángeles", -37.4707, -72.3517),
        "Coronel" to Ubicacion("Coronel", -37.0165, -73.1562),
        "Lota" to Ubicacion("Lota", -37.0945, -73.1564),
        "Nacimiento" to Ubicacion("Nacimiento", -37.5018, -72.6731),
        "Negrete" to Ubicacion("Negrete", -37.5857, -72.5293),
        "Santa Bárbara" to Ubicacion("Santa Bárbara", -37.6681, -72.0214),
        "Mulchén" to Ubicacion("Mulchén", -37.7201, -72.2441),
        "Arauco" to Ubicacion("Arauco", -37.2462, -73.3176),

        // ── MAULE ──
        "Parral" to Ubicacion("Parral", -36.1414, -71.8222),
        "Retiro" to Ubicacion("Retiro", -36.0554, -71.7651),
        "Cauquenes" to Ubicacion("Cauquenes", -35.9671, -72.3154),

        // ── OTRAS UBICACIONES DE CHILE MENCIONADAS EN SISMOS ──
        "Mina La Escondida" to Ubicacion("Mina La Escondida", -24.2683, -69.0711),
        "Mina Collahuasi" to Ubicacion("Mina Collahuasi", -20.9800, -68.6400),
        "Sierra Gorda" to Ubicacion("Sierra Gorda", -22.8917, -69.3200),
        "Ollagüe" to Ubicacion("Ollagüe", -21.2242, -68.2535),
        "Socaire" to Ubicacion("Socaire", -23.5902, -67.8903),
        "Caleta El Cobre" to Ubicacion("Caleta El Cobre", -24.2462, -70.5269),
        "Punta de Choros" to Ubicacion("Punta de Choros", -29.2471, -71.4616),
        "Tongoy" to Ubicacion("Tongoy", -30.2572, -71.4929),
        "Canela Baja" to Ubicacion("Canela Baja", -31.3984, -71.4576),
        "Isla Guamblin" to Ubicacion("Isla Guamblín", -44.8460, -75.1012),
    )

    /**
     * Obtiene todas las ubicaciones registradas
     */
    fun obtenerTodas(): List<Ubicacion> = lugares.values.toList()

    /**
     * Obtiene ubicaciones cercanas a Chillán (< 100 km)
     */
    fun obtenerCercanas(): List<Ubicacion> {
        return lugares.values
            .filter { CHILLAN.distanciaA(it) < 100 }
            .sortedBy { CHILLAN.distanciaA(it) }
    }

    /** Mayúsculas sin tildes: "Chillán" y "CHILLAN" son el mismo lugar. */
    private fun normalizar(texto: String): String =
        Normalizer.normalize(texto, Normalizer.Form.NFD)
            .replace(Regex("\\p{Mn}+"), "")
            .uppercase()
            .trim()

    private val lugaresNormalizados: List<Pair<String, Ubicacion>> by lazy {
        // Los nombres más largos primero, para que "Chillán Viejo" gane a "Chillán".
        lugares.map { (nombre, ubicacion) -> normalizar(nombre) to ubicacion }
            .sortedByDescending { it.first.length }
    }

    /**
     * Busca un lugar por nombre, sin importar tildes ni mayúsculas.
     * Si no hay coincidencia exacta, busca un lugar conocido que aparezca como
     * palabra completa dentro del texto (p. ej. "Cobquecura, Ñuble").
     */
    fun obtenerUbicacion(nombre: String): Ubicacion? {
        val buscado = normalizar(nombre)
        if (buscado.isEmpty()) return null
        lugaresNormalizados.firstOrNull { it.first == buscado }?.let { return it.second }
        return lugaresNormalizados.firstOrNull { (clave, _) ->
            Regex("\\b" + Regex.escape(clave) + "\\b").containsMatchIn(buscado)
        }?.second
    }

    /**
     * Retorna verdadero si una ubicación está registrada
     */
    fun contieneUbicacion(nombre: String): Boolean = obtenerUbicacion(nombre) != null

    /**
     * Retorna información de todas las ciudades cercanas a Chillán
     */
    fun resumenCercanas(): String {
        val cercanas = obtenerCercanas()
        return buildString {
            append("Ciudades a <100 km de Chillán:\n\n")
            cercanas.forEach { ubicacion ->
                val dist = CHILLAN.distanciaA(ubicacion)
                append("• ${ubicacion.nombre}: %.1f km\n".format(dist))
            }
            append("\nTotal: ${cercanas.size} ubicaciones")
        }
    }
}
