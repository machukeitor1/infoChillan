package cl.machukeitor.datoschillan.ui.componentes

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val COLOR_NEUTRO = Color(0xFF9E9E9E)

/** Parsea el color hex de SINCA; si es inválido devuelve un gris neutro. */
internal fun colorSinca(hex: String?): Color =
    try {
        Color(android.graphics.Color.parseColor(hex))
    } catch (e: IllegalArgumentException) {
        COLOR_NEUTRO
    } catch (e: NullPointerException) {
        COLOR_NEUTRO
    }

/** Chip con el color de SINCA de fondo y texto negro/blanco según luminancia. */
@Composable
fun ChipNivel(texto: String, colorHex: String?, modifier: Modifier = Modifier) {
    val fondo = colorSinca(colorHex)
    val colorTexto = if (fondo.luminance() > 0.5f) Color.Black else Color.White
    Text(
        text = texto,
        color = colorTexto,
        fontSize = 12.sp,
        fontWeight = FontWeight.Bold,
        modifier = modifier
            .background(fondo, RoundedCornerShape(50))
            .padding(horizontal = 12.dp, vertical = 4.dp)
    )
}
