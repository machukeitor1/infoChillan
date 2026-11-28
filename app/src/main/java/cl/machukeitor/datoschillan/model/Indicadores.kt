package cl.machukeitor.datoschillan.model

data class IndicadorDto(val valor: Double?, val fecha: String?)

data class IndicadoresResponse(
    val uf: IndicadorDto?,
    val dolar: IndicadorDto?,
    val utm: IndicadorDto?
)

data class Indicadores(val uf: Double?, val dolar: Double?, val utm: Double?)
