package cl.machukeitor.datoschillan.ui.componentes

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver

/**
 * Llama [alReanudar] / [alPausar] según el ciclo de vida de la entrada actual.
 * Las entradas del NavHost se pausan al salir de la ruta, así el polling
 * solo corre en la pantalla visible.
 */
@Composable
fun MientrasVisible(alReanudar: () -> Unit, alPausar: () -> Unit) {
    val reanudar by rememberUpdatedState(alReanudar)
    val pausar by rememberUpdatedState(alPausar)
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observador = LifecycleEventObserver { _, evento ->
            when (evento) {
                Lifecycle.Event.ON_RESUME -> reanudar()
                Lifecycle.Event.ON_PAUSE -> pausar()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observador)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observador) }
    }
}
