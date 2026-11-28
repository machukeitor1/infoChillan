package cl.machukeitor.datoschillan.model

import java.time.LocalDate

data class FeriadosResponse(val status: String?, val data: List<FeriadoDto>?)

data class FeriadoDto(val date: String?, val title: String?, val extra: String?)

data class Feriado(val fecha: LocalDate, val nombre: String, val irrenunciable: Boolean)

data class FeriadoProximo(val feriado: Feriado, val diasRestantes: Long)
