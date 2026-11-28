package cl.machukeitor.datoschillan.domain

import cl.machukeitor.datoschillan.model.Station

data class ResumenAire(
    val estacion: String,
    val nivel: String,
    val codigoNivel: Int,
    val valor: Double?,
    val unidad: String,
    val colorHex: String
)

/** Peor nivel de MP2.5 entre las estaciones; en empate gana la primera. */
fun resumirAire(estaciones: List<Station>): ResumenAire? {
    val candidatos = estaciones.mapNotNull { e ->
        e.realtime.firstOrNull { it.code == "PM25" && it.tableRow != null }?.tableRow?.let { e to it }
    }
    var mejor: Pair<Station, cl.machukeitor.datoschillan.model.TableRow>? = null
    for (c in candidatos) {
        if (mejor == null || c.second.statusCode > mejor.second.statusCode) mejor = c
    }
    val (estacion, fila) = mejor ?: return null
    return ResumenAire(
        estacion = estacion.nombre,
        nivel = fila.status.replaceFirstChar { it.uppercase() },
        codigoNivel = fila.statusCode,
        valor = fila.value,
        unidad = limpiarUnidad(fila.unit),
        colorHex = fila.color
    )
}

/** Convierte la unidad HTML de SINCA ("&micro;g&#8725;m<sup>3</sup>N") a texto plano. */
fun limpiarUnidad(html: String): String =
    html.replace("&micro;", "µ")
        .replace("&#8725;", "/")
        .replace("<sup>3</sup>", "³")
        .replace("<sup>2</sup>", "²")
        .replace(Regex("<[^>]*>"), "")
