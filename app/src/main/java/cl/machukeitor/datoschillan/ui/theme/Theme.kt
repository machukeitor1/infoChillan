package cl.machukeitor.datoschillan.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val EsquemaClaro = lightColorScheme(
    primary = Primario,
    primaryContainer = ContenedorPrimarioClaro,
    background = FondoClaro,
    surface = SuperficieClara,
    error = ErrorRojo
)

private val EsquemaOscuro = darkColorScheme(
    primary = Color(0xFF9CC9FF),
    primaryContainer = Color(0xFF1B4F7A),
    background = FondoOscuro,
    surface = SuperficieOscura,
    onBackground = TextoOscuro,
    onSurface = TextoOscuro,
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005)
)

/** Indica si el tema activo es oscuro (lo provee [DatosChillanTheme]). */
val LocalEsTemaOscuro = staticCompositionLocalOf { false }

@Composable
fun DatosChillanTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colores = if (darkTheme) EsquemaOscuro else EsquemaClaro

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colores.background.toArgb()
            window.navigationBarColor = colores.background.toArgb()
            val controlador = WindowCompat.getInsetsController(window, view)
            controlador.isAppearanceLightStatusBars = !darkTheme
            controlador.isAppearanceLightNavigationBars = !darkTheme
        }
    }

    CompositionLocalProvider(LocalEsTemaOscuro provides darkTheme) {
        MaterialTheme(colorScheme = colores, content = content)
    }
}
