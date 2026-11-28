package cl.machukeitor.datoschillan.ui.aire

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.machukeitor.datoschillan.R
import cl.machukeitor.datoschillan.di.ViewModelFactory
import cl.machukeitor.datoschillan.domain.limpiarUnidad
import cl.machukeitor.datoschillan.model.Parameter
import cl.machukeitor.datoschillan.model.Station
import cl.machukeitor.datoschillan.model.TableRow
import cl.machukeitor.datoschillan.ui.componentes.Cargando
import cl.machukeitor.datoschillan.ui.componentes.ErrorReintentar
import cl.machukeitor.datoschillan.ui.componentes.TarjetaDato
import cl.machukeitor.datoschillan.ui.theme.DatosChillanTheme
import cl.machukeitor.datoschillan.ui.theme.Gradientes
import cl.machukeitor.datoschillan.viewmodel.CalidadAireState
import cl.machukeitor.datoschillan.viewmodel.CalidadAireViewModel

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

@OptIn(ExperimentalMaterialApi::class)
@Composable
fun AireScreen(
    modifier: Modifier = Modifier,
    viewModel: CalidadAireViewModel = viewModel(factory = ViewModelFactory())
) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    val refrescando by viewModel.refrescando.collectAsStateWithLifecycle()
    val pull = rememberPullRefreshState(
        refreshing = refrescando,
        onRefresh = { viewModel.cargarEstaciones() }
    )

    Box(modifier.fillMaxSize().pullRefresh(pull)) {
        when (val e = estado) {
            is CalidadAireState.Loading -> Cargando()
            is CalidadAireState.Error -> ErrorReintentar(e.message) { viewModel.cargarEstaciones() }
            is CalidadAireState.Success -> AireContenido(e.stations)
        }
        PullRefreshIndicator(refrescando, pull, Modifier.align(Alignment.TopCenter))
    }
}

@Composable
internal fun AireContenido(estaciones: List<Station>, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = stringResource(R.string.aire_conteo, estaciones.size),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
        )
        estaciones.forEach { TarjetaEstacion(it) }
    }
}

@Composable
private fun TarjetaEstacion(estacion: Station) {
    TarjetaDato(estacion.nombre, Modifier.fillMaxWidth()) {
        Text(
            text = "${estacion.comuna} · ${estacion.region}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
        )
        Text(
            text = stringResource(R.string.aire_empresa, estacion.empresa),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
        )
        Text(
            text = stringResource(R.string.aire_red, estacion.red ?: estacion.calificacion),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
        )
        if (estacion.realtime.isEmpty()) {
            Text(stringResource(R.string.sin_datos), style = MaterialTheme.typography.bodyMedium)
        }
        estacion.realtime.forEach { FilaParametro(it) }
    }
}

@Composable
private fun FilaParametro(parametro: Parameter) {
    val fila = parametro.tableRow
    Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                text = parametro.name,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
            )
            Text(
                text = if (fila != null) {
                    val valor = fila.value?.let { "%.1f".format(it) } ?: "--"
                    "$valor ${limpiarUnidad(fila.unit)}"
                } else "--",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = parametro.datetime,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )
            fila?.icap?.let {
                Text(
                    text = stringResource(R.string.aire_icap, it),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
            }
        }
        ChipEstado(fila)
    }
}

@Composable
private fun ChipEstado(fila: TableRow?) {
    val texto = fila?.status?.replaceFirstChar { it.uppercase() }
        ?: stringResource(R.string.inicio_sin_datos)
    val fondo = if (fila != null) colorSinca(fila.color) else COLOR_NEUTRO
    val colorTexto = if (fondo.luminance() > 0.5f) Color.Black else Color.White
    Text(
        text = texto,
        color = colorTexto,
        fontSize = 12.sp,
        fontWeight = FontWeight.Bold,
        modifier = Modifier
            .background(fondo, RoundedCornerShape(50))
            .padding(horizontal = 12.dp, vertical = 4.dp)
    )
}

private fun estacionEjemplo() = Station(
    nombre = "Chillán INIA", key = "k", latitud = -36.6, longitud = -72.1,
    comuna = "Chillán", red = null, region = "Región de Ñuble", regionIndex = 16,
    calificacion = "", empresa = "INIA",
    realtime = listOf(
        Parameter(
            "PM25", "MP-2,5", "2026-11-28 10:00",
            TableRow(
                "#2eae00", "bueno", 1, "2026-11-28 10:00", "PM25", null, 11.0,
                "&micro;g&#8725;m<sup>3</sup>", 35, null
            )
        ),
        Parameter(
            "PM10", "MP-10", "2026-11-28 10:00",
            TableRow(
                "#ffd400", "regular", 2, "2026-11-28 10:00", "PM10", null, 62.0,
                "&micro;g&#8725;m<sup>3</sup>", null, null
            )
        )
    )
)

@Preview(showBackground = true)
@Composable
private fun AireClaroPreview() {
    DatosChillanTheme(darkTheme = false) {
        Box(Modifier.background(Gradientes.fondoPantalla())) { AireContenido(listOf(estacionEjemplo())) }
    }
}

@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun AireOscuroPreview() {
    DatosChillanTheme(darkTheme = true) {
        Box(Modifier.background(Gradientes.fondoPantalla())) { AireContenido(listOf(estacionEjemplo())) }
    }
}
