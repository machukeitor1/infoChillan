package cl.machukeitor.datoschillan.ui.inicio

import android.content.res.Configuration
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.pullrefresh.PullRefreshIndicator
import androidx.compose.material.pullrefresh.pullRefresh
import androidx.compose.material.pullrefresh.rememberPullRefreshState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.machukeitor.datoschillan.R
import cl.machukeitor.datoschillan.di.ViewModelFactory
import cl.machukeitor.datoschillan.domain.ResumenAire
import cl.machukeitor.datoschillan.domain.Saludo
import cl.machukeitor.datoschillan.model.Clima
import cl.machukeitor.datoschillan.model.Feriado
import cl.machukeitor.datoschillan.model.FeriadoProximo
import cl.machukeitor.datoschillan.model.Indicadores
import cl.machukeitor.datoschillan.model.PronosticoDia
import cl.machukeitor.datoschillan.model.tipoClima
import cl.machukeitor.datoschillan.ui.componentes.BarraUv
import cl.machukeitor.datoschillan.ui.componentes.IconoClima
import cl.machukeitor.datoschillan.ui.componentes.TarjetaClimaHero
import cl.machukeitor.datoschillan.ui.componentes.TarjetaDato
import cl.machukeitor.datoschillan.ui.formato.formatearFechaCorta
import cl.machukeitor.datoschillan.ui.formato.formatearPesos
import cl.machukeitor.datoschillan.ui.theme.DatosChillanTheme
import cl.machukeitor.datoschillan.ui.theme.Gradientes
import cl.machukeitor.datoschillan.viewmodel.EstadoTarjeta
import cl.machukeitor.datoschillan.viewmodel.InicioUiState
import cl.machukeitor.datoschillan.viewmodel.InicioViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToInt

private val LOCALE_CL = Locale("es", "CL")

@OptIn(ExperimentalMaterialApi::class)
@Composable
fun InicioScreen(
    onIrAAire: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: InicioViewModel = viewModel(factory = ViewModelFactory())
) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    var refrescando by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val pull = rememberPullRefreshState(
        refreshing = refrescando,
        onRefresh = {
            scope.launch {
                refrescando = true
                viewModel.cargar()
                delay(800)
                refrescando = false
            }
        }
    )

    Box(modifier.fillMaxSize().pullRefresh(pull)) {
        InicioContenido(
            estado = estado,
            hoy = LocalDate.now(),
            onIrAAire = onIrAAire
        )
        PullRefreshIndicator(refrescando, pull, Modifier.align(Alignment.TopCenter))
    }
}

@Composable
internal fun InicioContenido(
    estado: InicioUiState,
    hoy: LocalDate,
    onIrAAire: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Aparece(0) { Encabezado(hoy, estado.saludo) }

        Aparece(1) {
            when (val c = estado.clima) {
                is EstadoTarjeta.Listo -> TarjetaClimaHero(c.dato)
                else -> TarjetaDato(stringResource(R.string.nav_clima), Modifier.fillMaxWidth()) {
                    Estado(c)
                }
            }
        }

        Row(Modifier.height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Aparece(2, Modifier.weight(1f)) { TarjetaUv(estado.clima) }
            Aparece(3, Modifier.weight(1f)) { TarjetaAire(estado.aire, onIrAAire) }
        }

        Aparece(4) { TarjetaSieteDias(estado.clima) }

        Row(Modifier.height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Aparece(5, Modifier.weight(1f)) { TarjetaFeriado(estado.feriado) }
            Aparece(6, Modifier.weight(1f)) { TarjetaIndicadores(estado.indicadores) }
        }
    }
}

/** Entrada escalonada: cada tarjeta aparece 60 ms después de la anterior. */
@Composable
private fun Aparece(indice: Int, modifier: Modifier = Modifier, contenido: @Composable () -> Unit) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(60L * indice)
        visible = true
    }
    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = fadeIn() + slideInVertically { it / 4 }
    ) {
        Box(Modifier.fillMaxHeight()) { contenido() }
    }
}

@Composable
private fun Encabezado(hoy: LocalDate, saludo: Saludo) {
    val texto = when (saludo) {
        Saludo.MANANA -> R.string.saludo_manana
        Saludo.TARDE -> R.string.saludo_tarde
        Saludo.NOCHE -> R.string.saludo_noche
    }
    Column(Modifier.fillMaxWidth()) {
        Text(
            text = formatearFechaCorta(hoy),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.65f)
        )
        Text(
            text = stringResource(texto),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onBackground
        )
    }
}

@Composable
private fun Estado(estado: EstadoTarjeta<*>) {
    when (estado) {
        is EstadoTarjeta.Cargando -> CircularProgressIndicator(Modifier.size(24.dp), strokeWidth = 2.dp)
        is EstadoTarjeta.Error -> Text(
            text = stringResource(R.string.inicio_error_tarjeta),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.error
        )
        is EstadoTarjeta.Listo -> Unit
    }
}

@Composable
private fun TarjetaUv(clima: EstadoTarjeta<Clima>) {
    TarjetaDato(stringResource(R.string.inicio_uv), Modifier.fillMaxSize()) {
        val uv = (clima as? EstadoTarjeta.Listo)?.dato?.uv
        when {
            clima !is EstadoTarjeta.Listo -> Estado(clima)
            uv == null -> Text(stringResource(R.string.inicio_sin_datos), color = MaterialTheme.colorScheme.onSurface)
            else -> BarraUv(uv)
        }
    }
}

@Composable
private fun TarjetaAire(aire: EstadoTarjeta<ResumenAire?>, onIrAAire: () -> Unit) {
    TarjetaDato(stringResource(R.string.inicio_aire), Modifier.fillMaxSize(), onClick = onIrAAire) {
        when (aire) {
            is EstadoTarjeta.Listo -> {
                val r = aire.dato
                if (r == null) {
                    Text(stringResource(R.string.inicio_sin_datos), color = MaterialTheme.colorScheme.onSurface)
                } else {
                    val colorTexto = MaterialTheme.colorScheme.onSurface
                    val color = runCatching { Color(android.graphics.Color.parseColor(r.colorHex)) }
                        .getOrDefault(colorTexto)
                    Text(
                        text = r.nivel,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = color
                    )
                    if (r.valor != null) {
                        Text(
                            text = "${r.valor.roundToInt()} ${r.unidad}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colorTexto
                        )
                    }
                }
            }
            else -> Estado(aire)
        }
    }
}

@Composable
private fun TarjetaSieteDias(clima: EstadoTarjeta<Clima>) {
    TarjetaDato(stringResource(R.string.inicio_siete_dias), Modifier.fillMaxWidth()) {
        val dias = (clima as? EstadoTarjeta.Listo)?.dato
        if (dias == null) {
            Estado(clima)
        } else {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                dias.pronostico.take(7).forEachIndexed { i, dia ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = if (i == 0) stringResource(R.string.inicio_hoy) else nombreDia(dia.fecha),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        IconoClima(
                            tipo = tipoClima(dia.codigo),
                            esDeDia = true,
                            modifier = Modifier.size(24.dp),
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${dia.maxima.roundToInt()}°",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

private fun nombreDia(fecha: LocalDate): String =
    DateTimeFormatter.ofPattern("EEE", LOCALE_CL).format(fecha).replace(".", "")
        .replaceFirstChar { it.uppercase() }

@Composable
private fun TarjetaFeriado(feriado: EstadoTarjeta<FeriadoProximo?>) {
    TarjetaDato(stringResource(R.string.inicio_feriado), Modifier.fillMaxSize()) {
        when (feriado) {
            is EstadoTarjeta.Listo -> {
                val f = feriado.dato
                if (f == null) {
                    Text(stringResource(R.string.inicio_sin_datos), color = MaterialTheme.colorScheme.onSurface)
                } else {
                    val cuando = if (f.diasRestantes == 0L) {
                        stringResource(R.string.feriado_hoy)
                    } else {
                        stringResource(R.string.feriado_en_dias, f.diasRestantes.toInt())
                    }
                    val fecha = DateTimeFormatter.ofPattern("d MMM", LOCALE_CL)
                        .format(f.feriado.fecha).replace(".", "")
                    Text(
                        text = "$fecha · $cuando",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = f.feriado.nombre,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f)
                    )
                }
            }
            else -> Estado(feriado)
        }
    }
}

@Composable
private fun TarjetaIndicadores(indicadores: EstadoTarjeta<Indicadores>) {
    TarjetaDato(stringResource(R.string.inicio_indicadores), Modifier.fillMaxSize()) {
        when (indicadores) {
            is EstadoTarjeta.Listo -> {
                val i = indicadores.dato
                i.uf?.let {
                    Text(
                        text = "${stringResource(R.string.inicio_uf)} ${formatearPesos(it, 2)}",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                i.dolar?.let {
                    Text(
                        text = "${stringResource(R.string.inicio_dolar)} ${formatearPesos(it, 2)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                i.utm?.let {
                    Text(
                        text = "${stringResource(R.string.inicio_utm)} ${formatearPesos(it)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
            else -> Estado(indicadores)
        }
    }
}

private val EstadoPrueba = InicioUiState(
    saludo = Saludo.TARDE,
    clima = EstadoTarjeta.Listo(
        Clima(
            temperatura = 24.0, humedad = 55, descripcion = "Parcialmente nublado", emoji = "⛅",
            velocidadViento = 12.0, sensacionTermica = 23.0, precipitacion = 0.0, presion = 1012.0,
            direccionVientoTexto = "SO", recomendacion = "", hora = "14:20", diaNoche = "día",
            uv = 7.2, esDeDia = true, codigoActual = 2,
            pronostico = (0L..6L).map {
                PronosticoDia(LocalDate.of(2026, 11, 28).plusDays(it), (it % 4).toInt() * 20, 27.0 - it, 9.0, 10, 7.0)
            }
        )
    ),
    aire = EstadoTarjeta.Listo(ResumenAire("Puren", "Bueno", 1, 12.0, "µg/m³N", "#0D8A3E")),
    feriado = EstadoTarjeta.Listo(
        FeriadoProximo(Feriado(LocalDate.of(2026, 12, 8), "Inmaculada Concepción", false), 10)
    ),
    indicadores = EstadoTarjeta.Listo(Indicadores(39842.51, 945.3, 69000.0))
)

@Composable
private fun MuestraInicio(oscuro: Boolean) {
    DatosChillanTheme(darkTheme = oscuro) {
        Box(Modifier.background(Gradientes.fondoPantalla())) {
            InicioContenido(
                estado = if (oscuro) EstadoPrueba.copy(saludo = Saludo.NOCHE) else EstadoPrueba,
                hoy = LocalDate.of(2026, 11, 28),
                onIrAAire = {}
            )
        }
    }
}

@Preview(showBackground = true, heightDp = 800)
@Composable
private fun InicioClaroPreview() = MuestraInicio(oscuro = false)

@Preview(showBackground = true, heightDp = 800, backgroundColor = 0xFF0E1324, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun InicioOscuroPreview() = MuestraInicio(oscuro = true)
