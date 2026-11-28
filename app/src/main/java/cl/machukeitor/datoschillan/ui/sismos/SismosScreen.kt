package cl.machukeitor.datoschillan.ui.sismos

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.machukeitor.datoschillan.R
import cl.machukeitor.datoschillan.di.ViewModelFactory
import cl.machukeitor.datoschillan.domain.SismoDomain
import cl.machukeitor.datoschillan.model.Sismo
import cl.machukeitor.datoschillan.ui.componentes.Cargando
import cl.machukeitor.datoschillan.ui.componentes.ErrorReintentar
import cl.machukeitor.datoschillan.ui.componentes.MientrasVisible
import cl.machukeitor.datoschillan.ui.componentes.TarjetaDato
import cl.machukeitor.datoschillan.ui.theme.DatosChillanTheme
import cl.machukeitor.datoschillan.ui.theme.Gradientes
import cl.machukeitor.datoschillan.ui.theme.LocalEsTemaOscuro
import cl.machukeitor.datoschillan.viewmodel.SismoState
import cl.machukeitor.datoschillan.viewmodel.SismoViewModel
import java.util.Locale

/** Color de la magnitud según intensidad. */
fun colorMagnitud(magnitud: Double, oscuro: Boolean): Color = when {
    magnitud >= 4.0 -> Color(0xFFD32F2F)
    magnitud >= 3.5 -> Color(0xFFF57C00)
    magnitud >= 3.0 -> if (oscuro) Color(0xFFFBC02D) else Color(0xFFB28704)
    else -> Color(0xFF388E3C)
}

@OptIn(ExperimentalMaterialApi::class)
@Composable
fun SismosScreen(
    modifier: Modifier = Modifier,
    viewModel: SismoViewModel = viewModel(factory = ViewModelFactory())
) {
    MientrasVisible(alReanudar = viewModel::iniciarPolling, alPausar = viewModel::detenerPolling)

    val estado by viewModel.estado.collectAsStateWithLifecycle()
    val refrescando by viewModel.refrescando.collectAsStateWithLifecycle()
    val pull = rememberPullRefreshState(
        refreshing = refrescando,
        onRefresh = { viewModel.cargarSismos(manual = true) }
    )

    Box(modifier.fillMaxSize().pullRefresh(pull)) {
        when (val e = estado) {
            is SismoState.Loading -> Cargando()
            is SismoState.Error -> ErrorReintentar(e.message) { viewModel.cargarSismos() }
            is SismoState.Success -> SismosContenido(e.sismosCercanos, e.total)
        }
        PullRefreshIndicator(refrescando, pull, Modifier.align(Alignment.TopCenter))
    }
}

@Composable
internal fun SismosContenido(cercanos: List<Sismo>, total: Int, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (cercanos.isEmpty()) {
            Column(
                Modifier.fillMaxWidth().padding(vertical = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = stringResource(R.string.sismos_ninguno),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = stringResource(R.string.sismos_ninguno_detalle, total),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                    textAlign = TextAlign.Center
                )
            }
        } else {
            Text(
                text = stringResource(R.string.sismos_encabezado, cercanos.size, total),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
            )
        }
        cercanos.forEach { TarjetaSismo(it) }
    }
}

@Composable
private fun TarjetaSismo(sismo: Sismo) {
    val magnitud = sismo.magnitudDouble()
    val color = colorMagnitud(magnitud, LocalEsTemaOscuro.current)
    val lugar = SismoDomain.extraerLugar(sismo.refGeografica)
    val distancia = SismoDomain.calcularDistanciaReal(sismo.refGeografica)
    val secundario = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)

    TarjetaDato(lugar, Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(
                Modifier.width(64.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = String.format(Locale.US, "%.1f", magnitud),
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = color
                )
                Text(
                    text = stringResource(R.string.sismos_magnitud),
                    style = MaterialTheme.typography.labelSmall,
                    color = secundario
                )
            }
            Column(Modifier.padding(start = 12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = if (distancia != null) {
                        stringResource(R.string.sismos_distancia, String.format(Locale.US, "%.1f", distancia))
                    } else {
                        stringResource(R.string.sismos_ubicacion, lugar)
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = stringResource(R.string.sismos_profundidad, sismo.profundidadInt()),
                    style = MaterialTheme.typography.bodySmall,
                    color = secundario
                )
                Text(
                    text = sismo.fecha,
                    style = MaterialTheme.typography.bodySmall,
                    color = secundario
                )
            }
        }
    }
}

private fun sismoEjemplo(mag: String, ref: String) = Sismo(
    fecha = "2026-11-28 10:15:00", profundidad = "32", magnitud = mag,
    refGeografica = ref, fechaUpdate = ""
)

private val ejemplos = listOf(
    sismoEjemplo("4.2", "5 km al S de Chillán"),
    sismoEjemplo("3.1", "12 km al N de Chillán Viejo")
)

@Preview(showBackground = true)
@Composable
private fun SismosClaroPreview() {
    DatosChillanTheme(darkTheme = false) {
        Box(Modifier.background(Gradientes.fondoPantalla())) { SismosContenido(ejemplos, 14) }
    }
}

@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun SismosOscuroPreview() {
    DatosChillanTheme(darkTheme = true) {
        Box(Modifier.background(Gradientes.fondoPantalla())) { SismosContenido(ejemplos, 14) }
    }
}

@Preview(showBackground = true)
@Composable
private fun SismosVacioPreview() {
    DatosChillanTheme(darkTheme = false) {
        Box(Modifier.background(Gradientes.fondoPantalla())) { SismosContenido(emptyList(), 14) }
    }
}
