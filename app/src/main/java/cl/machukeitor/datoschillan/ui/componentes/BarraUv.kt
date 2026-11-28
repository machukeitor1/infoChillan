package cl.machukeitor.datoschillan.ui.componentes

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import cl.machukeitor.datoschillan.R
import cl.machukeitor.datoschillan.model.NivelUv
import cl.machukeitor.datoschillan.model.nivelUv
import cl.machukeitor.datoschillan.ui.theme.DatosChillanTheme
import cl.machukeitor.datoschillan.ui.theme.Gradientes
import java.util.Locale

private val ANCHO_MARCADOR = 14.dp

@Composable
fun BarraUv(uv: Double, modifier: Modifier = Modifier) {
    val fraccion = (uv / 11.0).coerceIn(0.0, 1.0).toFloat()
    val nivel = when (nivelUv(uv)) {
        NivelUv.BAJO -> R.string.uv_bajo
        NivelUv.MODERADO -> R.string.uv_moderado
        NivelUv.ALTO -> R.string.uv_alto
        NivelUv.MUY_ALTO -> R.string.uv_muy_alto
        NivelUv.EXTREMO -> R.string.uv_extremo
    }
    Column(modifier = modifier) {
        Text(
            text = String.format(Locale("es", "CL"), "%.1f · %s", uv, stringResource(nivel)),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        BoxWithConstraints(
            modifier = Modifier.fillMaxWidth().height(ANCHO_MARCADOR + 4.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .background(Gradientes.uv, RoundedCornerShape(4.dp))
            )
            Box(
                Modifier
                    .offset(x = (maxWidth - ANCHO_MARCADOR) * fraccion)
                    .size(ANCHO_MARCADOR)
                    .background(Color.White, CircleShape)
                    .border(2.dp, Color(0xFF1F2937), CircleShape)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun BarraUvClaroPreview() {
    DatosChillanTheme(darkTheme = false) { BarraUv(uv = 7.2, modifier = Modifier.fillMaxWidth()) }
}

@Preview(showBackground = true, backgroundColor = 0xFF0E1324, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun BarraUvOscuroPreview() {
    DatosChillanTheme(darkTheme = true) { BarraUv(uv = 7.2, modifier = Modifier.fillMaxWidth()) }
}


