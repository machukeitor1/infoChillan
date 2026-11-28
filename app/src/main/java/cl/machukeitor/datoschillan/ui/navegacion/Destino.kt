package cl.machukeitor.datoschillan.ui.navegacion

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocalPharmacy
import androidx.compose.material.icons.rounded.Sensors
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.ui.graphics.vector.ImageVector
import cl.machukeitor.datoschillan.R

enum class Destino(
    val ruta: String,
    @StringRes val etiqueta: Int,
    val icono: ImageVector
) {
    INICIO("inicio", R.string.nav_inicio, Icons.Rounded.Home),
    AIRE("aire", R.string.nav_aire, Icons.Rounded.Air),
    FARMACIAS("farmacias", R.string.nav_farmacias, Icons.Rounded.LocalPharmacy),
    SISMOS("sismos", R.string.nav_sismos, Icons.Rounded.Sensors),
    CLIMA("clima", R.string.nav_clima, Icons.Rounded.WbSunny)
}
