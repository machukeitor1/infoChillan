package cl.machukeitor.datoschillan.ui.clima

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.pullrefresh.PullRefreshIndicator
import androidx.compose.material.pullrefresh.pullRefresh
import androidx.compose.material.pullrefresh.rememberPullRefreshState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.machukeitor.datoschillan.R
import cl.machukeitor.datoschillan.di.ViewModelFactory
import cl.machukeitor.datoschillan.model.Clima
import cl.machukeitor.datoschillan.model.PronosticoDia
import cl.machukeitor.datoschillan.model.tipoClima
import cl.machukeitor.datoschillan.ui.componentes.BarraUv
import cl.machukeitor.datoschillan.ui.componentes.Cargando
import cl.machukeitor.datoschillan.ui.componentes.ErrorReintentar
import cl.machukeitor.datoschillan.ui.componentes.IconoClima
import cl.machukeitor.datoschillan.ui.componentes.MientrasVisible
import cl.machukeitor.datoschillan.ui.componentes.TarjetaClimaHero
import cl.machukeitor.datoschillan.ui.componentes.TarjetaDato
import cl.machukeitor.datoschillan.ui.formato.etiquetaDia
import cl.machukeitor.datoschillan.ui.theme.DatosChillanTheme
import cl.machukeitor.datoschillan.ui.theme.Gradientes
import cl.machukeitor.datoschillan.viewmodel.ClimaState
import cl.machukeitor.datoschillan.viewmodel.ClimaViewModel
import java.time.LocalDate
import java.util.Locale
import kotlin.math.roundToInt

private val LOCALE_CL = Locale("es", "CL")

private fun decimal(valor: Double, decimales: Int = 1): String =
    String.format(LOCALE_CL, "%.${decimales}f", valor)

@OptIn(ExperimentalMaterialApi::class)
@Composable
fun ClimaScreen(
    modifier: Modifier = Modifier,
    viewModel: ClimaViewModel = viewModel(factory = ViewModelFactory())
) {
    MientrasVisible(alReanudar = viewModel::iniciarPolling, alPausar = viewModel::detenerPolling)

    val estado by viewModel.estado.collectAsStateWithLifecycle()
    val refrescando by viewModel.refrescando.collectAsStateWithLifecycle()
    val pull = rememberPullRefreshState(
        refreshing = refrescando,
        onRefresh = { viewModel.cargarClima(manual = true) }
    )

    Box(modifier.fillMaxSize().pullRefresh(pull)) {
        when (val e = estado) {
            is ClimaState.Loading -> Cargando()
            is ClimaState.Error -> ErrorReintentar(e.message) { viewModel.cargarClima() }
            is ClimaState.Success -> ClimaContenido(e.clima)
        }
        PullRefreshIndicator(refrescando, pull, Modifier.align(Alignment.TopCenter))
    }
}

@Composable
internal fun ClimaContenido(
    clima: Clima,
    modifier: Modifier = Modifier,
    hoy: LocalDate = LocalDate.now()
) {
    val secundario = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
    val sinDato = stringResource(R.string.clima_sin_dato)
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        TarjetaClimaHero(clima)
        Text(
            text = stringResource(R.string.clima_actualizado, clima.diaNoche, clima.hora.replace("T", " ")),
            style = MaterialTheme.typography.bodySmall,
            color = secundario,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        TarjetaDato(stringResource(R.string.clima_detalles), Modifier.fillMaxWidth()) {
            val grados = R.string.clima_valor_grados
            FilaDetalle(
                Detalle(
                    stringResource(R.string.clima_sensacion),
                    clima.sensacionTermica?.let { stringResource(grados, decimal(it)) } ?: sinDato
                ),
                Detalle(
                    stringResource(R.string.clima_humedad),
                    stringResource(R.string.clima_valor_porcentaje, clima.humedad.toString())
                )
            )
            FilaDetalle(
                Detalle(
                    stringResource(R.string.clima_viento),
                    stringResource(
                        R.string.clima_valor_viento,
                        decimal(clima.velocidadViento),
                        clima.direccionVientoTexto
                    )
                ),
                Detalle(
                    stringResource(R.string.clima_presion),
                    clima.presion?.let { stringResource(R.string.clima_valor_presion, decimal(it, 0)) } ?: sinDato
                )
            )
            FilaDetalle(
                Detalle(
                    stringResource(R.string.clima_precipitacion),
                    stringResource(R.string.clima_valor_mm, decimal(clima.precipitacion ?: 0.0))
                ),
                null
            )
        }

        TarjetaDato(stringResource(R.string.clima_uv_titulo), Modifier.fillMaxWidth()) {
            if (clima.uv != null) {
                BarraUv(clima.uv, Modifier.fillMaxWidth())
            } else {
                Text(sinDato, color = MaterialTheme.colorScheme.onSurface)
            }
        }

        if (clima.pronostico.isNotEmpty()) {
            TarjetaDato(stringResource(R.string.clima_pronostico), Modifier.fillMaxWidth()) {
                val minSemana = clima.pronostico.minOf { it.minima }
                val maxSemana = clima.pronostico.maxOf { it.maxima }
                clima.pronostico.forEach { dia ->
                    FilaPronostico(dia, minSemana, maxSemana, hoy)
                }
            }
        }

        TarjetaDato(stringResource(R.string.clima_recomendacion), Modifier.fillMaxWidth()) {
            Text(
                text = clima.recomendacion,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

private class Detalle(val etiqueta: String, val valor: String)

@Composable
private fun FilaDetalle(izquierda: Detalle, derecha: Detalle?) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        CeldaDetalle(izquierda, Modifier.weight(1f))
        if (derecha != null) {
            CeldaDetalle(derecha, Modifier.weight(1f))
        } else {
            Spacer(Modifier.weight(1f))
        }
    }
}

@Composable
private fun CeldaDetalle(detalle: Detalle, modifier: Modifier) {
    Column(modifier) {
        Text(
            text = detalle.etiqueta,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
        )
        Text(
            text = detalle.valor,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun FilaPronostico(dia: PronosticoDia, minSemana: Double, maxSemana: Double, hoy: LocalDate) {
    val color = MaterialTheme.colorScheme.onSurface
    val tenue = color.copy(alpha = 0.7f)
    Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = etiquetaDia(dia.fecha, hoy, stringResource(R.string.clima_dia_hoy)),
            style = MaterialTheme.typography.bodyMedium,
            color = color,
            modifier = Modifier.width(40.dp)
        )
        IconoClima(
            tipo = tipoClima(dia.codigo),
            esDeDia = true,
            modifier = Modifier.size(22.dp),
            tint = MaterialTheme.colorScheme.primary
        )
        Text(
            text = dia.probLluvia?.let { stringResource(R.string.clima_lluvia_prob, it) } ?: "",
            style = MaterialTheme.typography.labelSmall,
            color = tenue,
            textAlign = TextAlign.End,
            modifier = Modifier.width(34.dp)
        )
        Text(
            text = "${dia.minima.roundToInt()}°",
            style = MaterialTheme.typography.bodySmall,
            color = tenue,
            textAlign = TextAlign.End,
            modifier = Modifier.width(26.dp)
        )
        BarraRango(
            minima = dia.minima,
            maxima = dia.maxima,
            minSemana = minSemana,
            maxSemana = maxSemana,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = "${dia.maxima.roundToInt()}°",
            style = MaterialTheme.typography.bodySmall,
            color = color,
            modifier = Modifier.width(26.dp)
        )
        Text(
            text = dia.uvMax?.let { stringResource(R.string.clima_uv_max, it.roundToInt()) } ?: "",
            style = MaterialTheme.typography.labelSmall,
            color = tenue,
            textAlign = TextAlign.End,
            modifier = Modifier.width(34.dp)
        )
    }
}

/** Barra mín–máx del día, escalada al rango de toda la semana para poder comparar días. */
@Composable
private fun BarraRango(
    minima: Double,
    maxima: Double,
    minSemana: Double,
    maxSemana: Double,
    modifier: Modifier = Modifier
) {
    val rango = (maxSemana - minSemana).coerceAtLeast(1.0)
    val inicio = ((minima - minSemana) / rango).coerceIn(0.0, 1.0).toFloat()
    val fin = ((maxima - minSemana) / rango).coerceIn(0.0, 1.0).toFloat()
    val largo = (fin - inicio).coerceAtLeast(0.05f)
    val resto = (1f - inicio - largo).coerceAtLeast(0f)
    val forma = RoundedCornerShape(3.dp)
    Row(
        modifier
            .height(6.dp)
            .clip(forma)
            .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.15f))
    ) {
        if (inicio > 0f) Spacer(Modifier.weight(inicio))
        Box(
            Modifier
                .weight(largo)
                .height(6.dp)
                .clip(forma)
                .background(Gradientes.dia)
        )
        if (resto > 0f) Spacer(Modifier.weight(resto))
    }
}

private val hoyEjemplo = LocalDate.of(2026, 11, 28)

private fun diaEjemplo(i: Int, codigo: Int, max: Double, min: Double, lluvia: Int?, uv: Double?) =
    PronosticoDia(hoyEjemplo.plusDays(i.toLong()), codigo, max, min, lluvia, uv)

private val climaEjemplo = Clima(
    temperatura = 22.4, humedad = 55, descripcion = "Parcialmente nublado", emoji = "⛅",
    velocidadViento = 12.0, sensacionTermica = 21.0, precipitacion = 0.0, presion = 1012.0,
    direccionVientoTexto = "SO", recomendacion = "Día cálido, protector solar sí o sí ☀️",
    hora = "2026-11-28T15:00", diaNoche = "☀️ Día", uv = 7.2, esDeDia = true,
    pronostico = listOf(
        diaEjemplo(0, 2, 27.0, 11.0, 10, 8.0),
        diaEjemplo(1, 3, 24.0, 12.0, 20, 7.0),
        diaEjemplo(2, 61, 18.0, 9.0, 80, 3.0),
        diaEjemplo(3, 0, 29.0, 10.0, 0, 9.0),
        diaEjemplo(4, 1, 31.0, 14.0, null, null),
        diaEjemplo(5, 95, 20.0, 13.0, 60, 4.0),
        diaEjemplo(6, 3, 25.0, 12.0, 5, 6.0)
    ),
    codigoActual = 2
)

@Preview(showBackground = true)
@Composable
private fun ClimaClaroPreview() {
    DatosChillanTheme(darkTheme = false) {
        Box(Modifier.background(Gradientes.fondoPantalla())) { ClimaContenido(climaEjemplo, hoy = hoyEjemplo) }
    }
}

@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ClimaOscuroPreview() {
    DatosChillanTheme(darkTheme = true) {
        Box(Modifier.background(Gradientes.fondoPantalla())) {
            ClimaContenido(climaEjemplo.copy(esDeDia = false, diaNoche = "🌙 Noche"), hoy = hoyEjemplo)
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ClimaSinDatosPreview() {
    DatosChillanTheme(darkTheme = false) {
        Box(Modifier.background(Gradientes.fondoPantalla())) {
            ClimaContenido(
                climaEjemplo.copy(sensacionTermica = null, presion = null, precipitacion = null, uv = null, pronostico = emptyList()),
                hoy = hoyEjemplo
            )
        }
    }
}