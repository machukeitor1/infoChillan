package cl.machukeitor.datoschillan.ui.componentes

import android.content.res.Configuration
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cl.machukeitor.datoschillan.R
import cl.machukeitor.datoschillan.model.Clima
import cl.machukeitor.datoschillan.model.PronosticoDia
import cl.machukeitor.datoschillan.model.tipoClima
import cl.machukeitor.datoschillan.ui.theme.DatosChillanTheme
import cl.machukeitor.datoschillan.ui.theme.Gradientes
import cl.machukeitor.datoschillan.ui.theme.LocalEsTemaOscuro
import java.time.LocalDate
import kotlin.math.roundToInt

private val FormaTarjeta = RoundedCornerShape(18.dp)

@Composable
fun TarjetaDato(
    titulo: String,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    contenido: @Composable ColumnScope.() -> Unit
) {
    val oscuro = LocalEsTemaOscuro.current
    // Estilo explícito: no depende de colorScheme.surface (translúcido en oscuro)
    val base = if (oscuro) {
        modifier
            .clip(FormaTarjeta)
            .background(Color.White.copy(alpha = 0.07f))
            .border(BorderStroke(1.dp, Color.White.copy(alpha = 0.12f)), FormaTarjeta)
    } else {
        modifier
            .shadow(2.dp, FormaTarjeta)
            .clip(FormaTarjeta)
            .background(Color.White)
    }
    val conClick = if (onClick != null) base.clickable(onClick = onClick) else base
    Column(
        modifier = conClick.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = titulo,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
        )
        contenido()
    }
}

@Composable
fun TarjetaClimaHero(clima: Clima, modifier: Modifier = Modifier) {
    val fondo = if (clima.esDeDia) Gradientes.dia else Gradientes.noche
    val hoy = clima.pronostico.firstOrNull()
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(fondo)
            .padding(24.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            AnimatedContent(targetState = clima.temperatura.roundToInt(), label = "temperatura") { grados ->
                Text(
                    text = "$grados°",
                    fontSize = 72.sp,
                    fontWeight = FontWeight.Light,
                    color = Color.White
                )
            }
            Text(
                text = clima.descripcion,
                style = MaterialTheme.typography.titleMedium,
                color = Color.White
            )
            if (hoy != null) {
                Text(
                    text = stringResource(
                        R.string.maxima_minima,
                        hoy.maxima.roundToInt(),
                        hoy.minima.roundToInt()
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.85f)
                )
            }
        }
        IconoClima(
            tipo = tipoClima(clima.codigoActual),
            esDeDia = clima.esDeDia,
            modifier = Modifier.size(72.dp),
            tint = Color.White
        )
    }
}

private val ClimaPrueba = Clima(
    temperatura = 22.4, humedad = 55, descripcion = "Parcialmente nublado", emoji = "⛅",
    velocidadViento = 12.0, sensacionTermica = 21.0, precipitacion = 0.0, presion = 1012.0,
    direccionVientoTexto = "SO", recomendacion = "", hora = "15:00", diaNoche = "día",
    uv = 7.2, esDeDia = true,
    pronostico = listOf(PronosticoDia(LocalDate.of(2026, 11, 28), 2, 27.0, 11.0, 10, 8.0))
)

@Composable
private fun MuestraComponentes(oscuro: Boolean) {
    DatosChillanTheme(darkTheme = oscuro) {
        Column(
            modifier = Modifier.background(Gradientes.fondoPantalla()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            TarjetaClimaHero(ClimaPrueba.copy(esDeDia = !oscuro))
            TarjetaDato(titulo = "Humedad") {
                Text("55 %", color = MaterialTheme.colorScheme.onSurface)
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun TarjetasClaroPreview() = MuestraComponentes(oscuro = false)

@Preview(showBackground = true, backgroundColor = 0xFF0E1324, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun TarjetasOscuroPreview() = MuestraComponentes(oscuro = true)

