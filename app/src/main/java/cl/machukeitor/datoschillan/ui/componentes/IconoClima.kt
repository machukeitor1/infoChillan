package cl.machukeitor.datoschillan.ui.componentes

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.BlurOn
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.BlurOn
import androidx.compose.material.icons.filled.Grain
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Thunderstorm
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.WbCloudy
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import cl.machukeitor.datoschillan.model.TipoClima

@Composable
fun IconoClima(
    tipo: TipoClima,
    esDeDia: Boolean,
    modifier: Modifier = Modifier,
    tint: Color = LocalContentColor.current
) {
    val icono: ImageVector = when (tipo) {
        TipoClima.DESPEJADO -> if (esDeDia) Icons.Filled.WbSunny else Icons.Filled.NightsStay
        TipoClima.PARCIAL -> Icons.Filled.WbCloudy
        TipoClima.NUBLADO -> Icons.Filled.Cloud
        TipoClima.NIEBLA -> Icons.Filled.BlurOn
        TipoClima.LLOVIZNA -> Icons.Filled.Grain
        TipoClima.LLUVIA -> Icons.Filled.WaterDrop
        TipoClima.NIEVE -> Icons.Filled.AcUnit
        TipoClima.TORMENTA -> Icons.Filled.Thunderstorm
    }
    Icon(
        imageVector = icono,
        contentDescription = null,
        modifier = modifier,
        tint = tint
    )
}


