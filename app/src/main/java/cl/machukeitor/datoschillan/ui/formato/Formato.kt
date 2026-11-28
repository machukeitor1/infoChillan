package cl.machukeitor.datoschillan.ui.formato

import java.text.NumberFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private val LOCALE_CL = Locale("es", "CL")

fun formatearPesos(valor: Double, decimales: Int = 0): String {
    val nf = NumberFormat.getNumberInstance(LOCALE_CL).apply {
        minimumFractionDigits = decimales
        maximumFractionDigits = decimales
    }
    return "$" + nf.format(valor)
}

fun formatearFechaCorta(fecha: LocalDate): String =
    DateTimeFormatter.ofPattern("EEE d MMM", LOCALE_CL).format(fecha).replace(".", "")

/** "FARMACIA CRUZ VERDE" -> "Farmacia Cruz Verde". */
fun capitalizarPalabras(texto: String): String =
    texto.lowercase().split(" ").joinToString(" ") { palabra ->
        palabra.replaceFirstChar { it.uppercase() }
    }

/** "Hoy" para la fecha de hoy; si no, el día abreviado en es-CL ("Sáb"). */
fun etiquetaDia(fecha: LocalDate, hoy: LocalDate = LocalDate.now(), textoHoy: String = "Hoy"): String {
    if (fecha == hoy) return textoHoy
    val abreviado = DateTimeFormatter.ofPattern("EEE", LOCALE_CL).format(fecha).replace(".", "")
    return abreviado.replaceFirstChar { it.uppercase() }
}
