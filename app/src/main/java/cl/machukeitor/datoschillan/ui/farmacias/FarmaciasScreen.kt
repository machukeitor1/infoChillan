package cl.machukeitor.datoschillan.ui.farmacias

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.pullrefresh.PullRefreshIndicator
import androidx.compose.material.pullrefresh.pullRefresh
import androidx.compose.material.pullrefresh.rememberPullRefreshState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.machukeitor.datoschillan.R
import cl.machukeitor.datoschillan.di.ViewModelFactory
import cl.machukeitor.datoschillan.model.Farmacia
import cl.machukeitor.datoschillan.ui.componentes.Cargando
import cl.machukeitor.datoschillan.ui.componentes.ErrorReintentar
import cl.machukeitor.datoschillan.ui.componentes.TarjetaDato
import cl.machukeitor.datoschillan.ui.formato.capitalizarPalabras
import cl.machukeitor.datoschillan.ui.theme.DatosChillanTheme
import cl.machukeitor.datoschillan.ui.theme.Gradientes
import cl.machukeitor.datoschillan.viewmodel.FarmaciaState
import cl.machukeitor.datoschillan.viewmodel.FarmaciaViewModel

@OptIn(ExperimentalMaterialApi::class)
@Composable
fun FarmaciasScreen(
    modifier: Modifier = Modifier,
    viewModel: FarmaciaViewModel = viewModel(factory = ViewModelFactory())
) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    val refrescando by viewModel.refrescando.collectAsStateWithLifecycle()
    val pull = rememberPullRefreshState(
        refreshing = refrescando,
        onRefresh = { viewModel.cargarFarmacias() }
    )

    Box(modifier.fillMaxSize().pullRefresh(pull)) {
        when (val e = estado) {
            is FarmaciaState.Loading -> Cargando()
            is FarmaciaState.Error -> ErrorReintentar(e.message) { viewModel.cargarFarmacias() }
            is FarmaciaState.Success -> FarmaciasContenido(e.farmacias)
        }
        PullRefreshIndicator(refrescando, pull, Modifier.align(Alignment.TopCenter))
    }
}

@Composable
internal fun FarmaciasContenido(farmacias: List<Farmacia>, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = pluralStringResource(R.plurals.farmacias_conteo, farmacias.size, farmacias.size),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
        )
        if (farmacias.isEmpty()) {
            Text(
                text = stringResource(R.string.farmacias_vacio),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
        }
        farmacias.forEach { TarjetaFarmacia(it) }
    }
}

@Composable
private fun TarjetaFarmacia(f: Farmacia) {
    val contexto = LocalContext.current
    val tel = f.localTelefono.trim()
    val lat = f.localLat.toDoubleOrNull()
    val lng = f.localLng.toDoubleOrNull()
    val secundario = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)

    TarjetaDato(capitalizarPalabras(f.localNombre), Modifier.fillMaxWidth()) {
        Text(
            text = "${capitalizarPalabras(f.comunaNombre)} · ${capitalizarPalabras(f.localidadNombre)}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.primary
        )
        Text(capitalizarPalabras(f.localDireccion), style = MaterialTheme.typography.bodyMedium)
        Text(
            text = stringResource(
                R.string.farmacias_horario, f.horaApertura.take(5), f.horaCierre.take(5)
            ) + "  |  " + capitalizarPalabras(f.funcionamientoDia),
            style = MaterialTheme.typography.bodySmall,
            color = secundario
        )
        if (tel.isNotEmpty()) {
            Text(
                text = stringResource(R.string.farmacias_telefono, tel),
                style = MaterialTheme.typography.bodySmall,
                color = secundario
            )
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = { abrir(contexto, Intent(Intent.ACTION_DIAL, Uri.parse("tel:$tel"))) },
                enabled = tel.isNotEmpty(),
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    stringResource(
                        if (tel.isNotEmpty()) R.string.farmacias_llamar else R.string.farmacias_sin_telefono
                    )
                )
            }
            OutlinedButton(
                onClick = {
                    val uri = Uri.parse("geo:$lat,$lng?q=$lat,$lng(${Uri.encode(f.localNombre)})")
                    abrir(contexto, Intent(Intent.ACTION_VIEW, uri))
                },
                enabled = lat != null && lng != null,
                modifier = Modifier.weight(1f)
            ) { Text(stringResource(R.string.farmacias_mapa)) }
        }
    }
}

/** Lanza el intent; si no hay app que lo atienda no hace nada en vez de cerrar la app. */
private fun abrir(contexto: Context, intent: Intent) {
    try {
        contexto.startActivity(intent)
    } catch (e: ActivityNotFoundException) {
        // sin app de marcador/mapas instalada
    }
}

private fun farmaciaEjemplo(telefono: String = "+56 42 2123456") = Farmacia(
    fecha = "28-11-2026", localId = "1", fkRegion = "16", fkComuna = "1", fkLocalidad = "1",
    localNombre = "FARMACIA CRUZ VERDE", comunaNombre = "CHILLAN", localidadNombre = "CHILLAN",
    localDireccion = "ARTURO PRAT 500", horaApertura = "09:00:00", horaCierre = "23:59:00",
    localTelefono = telefono, localLat = "-36.6063", localLng = "-72.1034",
    funcionamientoDia = "sábado"
)

@Preview(showBackground = true)
@Composable
private fun FarmaciasClaroPreview() {
    DatosChillanTheme(darkTheme = false) {
        Box(Modifier.background(Gradientes.fondoPantalla())) {
            FarmaciasContenido(listOf(farmaciaEjemplo(), farmaciaEjemplo("")))
        }
    }
}

@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun FarmaciasOscuroPreview() {
    DatosChillanTheme(darkTheme = true) {
        Box(Modifier.background(Gradientes.fondoPantalla())) {
            FarmaciasContenido(listOf(farmaciaEjemplo(), farmaciaEjemplo("")))
        }
    }
}
