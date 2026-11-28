package cl.machukeitor.datoschillan.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

object Gradientes {
    val dia: Brush = Brush.linearGradient(listOf(Color(0xFFFF8A3D), Color(0xFFFF3D77)))
    val noche: Brush = Brush.linearGradient(listOf(Color(0xFF3A4BB8), Color(0xFF7B3FE4)))
    val uv: Brush = Brush.horizontalGradient(
        listOf(
            Color(0xFF3DDC84),
            Color(0xFFFFD23F),
            Color(0xFFFF8A3D),
            Color(0xFFFF3D3D),
            Color(0xFFB04DFF)
        )
    )

    /** Fondo de pantalla: liso en claro, radial azul profundo en oscuro. */
    @Composable
    fun fondoPantalla(): Brush =
        if (isSystemInDarkTheme()) {
            Brush.radialGradient(listOf(FondoOscuroCentro, FondoOscuro))
        } else {
            val fondo = MaterialTheme.colorScheme.background
            Brush.linearGradient(listOf(fondo, fondo))
        }
}
