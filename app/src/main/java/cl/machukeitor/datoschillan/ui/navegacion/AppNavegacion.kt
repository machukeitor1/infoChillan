package cl.machukeitor.datoschillan.ui.navegacion

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import cl.machukeitor.datoschillan.ui.aire.AireScreen
import cl.machukeitor.datoschillan.ui.farmacias.FarmaciasScreen
import cl.machukeitor.datoschillan.ui.inicio.InicioScreen
import cl.machukeitor.datoschillan.ui.sismos.SismosScreen
import cl.machukeitor.datoschillan.ui.theme.Gradientes
import cl.machukeitor.datoschillan.ui.theme.LocalEsTemaOscuro

@Composable
fun AppNavegacion() {
    val navController = rememberNavController()
    val entradaActual by navController.currentBackStackEntryAsState()
    val jerarquia = entradaActual?.destination?.hierarchy

    val irA: (Destino) -> Unit = { destino ->
        navController.navigate(destino.ruta) {
            popUpTo(Destino.INICIO.ruta) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        bottomBar = {
            NavigationBar(
                // surface oscuro es translúcido (blanco 7 %): usar base opaca
                containerColor = if (LocalEsTemaOscuro.current) Color(0xFF151B31) else MaterialTheme.colorScheme.surface
            ) {
                Destino.values().forEach { destino ->
                    NavigationBarItem(
                        selected = jerarquia?.any { it.route == destino.ruta } == true,
                        onClick = { irA(destino) },
                        icon = { Icon(destino.icono, contentDescription = null) },
                        label = { Text(stringResource(destino.etiqueta)) }
                    )
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = Destino.INICIO.ruta,
            modifier = Modifier
                .fillMaxSize()
                .background(Gradientes.fondoPantalla())
                .padding(padding)
        ) {
            Destino.values().forEach { destino ->
                composable(destino.ruta) {
                    if (destino == Destino.INICIO) {
                        InicioScreen(onIrAAire = { irA(Destino.AIRE) })
                    } else if (destino == Destino.AIRE) {
                        AireScreen()
                    } else if (destino == Destino.FARMACIAS) {
                        FarmaciasScreen()
                    } else if (destino == Destino.SISMOS) {
                        SismosScreen()
                    } else {
                        // Marcador hasta que cada pantalla se migre a Compose
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(stringResource(destino.etiqueta))
                        }
                    }
                }
            }
        }
    }
}

