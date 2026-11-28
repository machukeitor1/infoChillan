package cl.machukeitor.datoschillan.model

enum class TipoClima { DESPEJADO, PARCIAL, NUBLADO, NIEBLA, LLOVIZNA, LLUVIA, NIEVE, TORMENTA }

/** Agrupa los códigos WMO de Open-Meteo en un tipo de clima para elegir ícono. */
fun tipoClima(codigoWmo: Int): TipoClima = when (codigoWmo) {
    0 -> TipoClima.DESPEJADO
    1, 2 -> TipoClima.PARCIAL
    3 -> TipoClima.NUBLADO
    45, 48 -> TipoClima.NIEBLA
    in 51..57 -> TipoClima.LLOVIZNA
    in 61..67, in 80..82 -> TipoClima.LLUVIA
    in 71..77, 85, 86 -> TipoClima.NIEVE
    in 95..99 -> TipoClima.TORMENTA
    else -> TipoClima.NUBLADO
}

enum class NivelUv { BAJO, MODERADO, ALTO, MUY_ALTO, EXTREMO }

/** Escala del índice UV de la OMS. */
fun nivelUv(uv: Double): NivelUv = when {
    uv < 3.0 -> NivelUv.BAJO
    uv < 6.0 -> NivelUv.MODERADO
    uv < 8.0 -> NivelUv.ALTO
    uv < 11.0 -> NivelUv.MUY_ALTO
    else -> NivelUv.EXTREMO
}
