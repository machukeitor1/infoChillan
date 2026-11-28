package cl.machukeitor.datoschillan.domain

enum class Saludo { MANANA, TARDE, NOCHE }

fun saludoPara(hora: Int): Saludo = when (hora) {
    in 6..11 -> Saludo.MANANA
    in 12..19 -> Saludo.TARDE
    else -> Saludo.NOCHE
}
