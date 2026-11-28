# Rediseño de "Datos Chillán": Jetpack Compose + pestaña Inicio

Fecha: 2026-11-28

## Intención y por qué

La app funciona, pero visualmente se ve de hace años: tema Material 2 solo claro, colores fijos en el código y ~47 textos sueltos. El objetivo es que **impresione a cualquiera que la vea** (en una demo, en capturas, o revisando el código) sin dejar de ser útil. Ahorrar segundos al usuario apurado **no** es la prioridad; la presentación sí.

## Metas

1. **Toda la interfaz reescrita en Jetpack Compose con Material 3**, siguiendo el modo claro/oscuro del teléfono.
2. **Nueva pestaña "Inicio"** (primera de 5) con un resumen de Chillán:
   - Clima actual en una tarjeta con degradado, con saludo según la hora ("Buenos días / Buenas tardes / Buenas noches, Chillán").
   - Índice UV actual con barra de colores (verde → violeta) y su categoría (Bajo, Moderado, Alto, Muy alto, Extremo).
   - Calidad del aire (resumen de la estación SINCA de Chillán).
   - Pronóstico de 7 días (ícono, máxima, mínima, probabilidad de lluvia).
   - Próximo feriado con cuenta regresiva ("en 10 días").
   - UF, dólar y UTM del día.
3. **Las otras 4 pestañas** (Aire, Farmacias, Sismos, Clima) rehechas en Compose con el mismo lenguaje visual, manteniendo toda su funcionalidad actual:
   - Aire: estaciones SINCA de Chillán con sus parámetros y colores por nivel.
   - Farmacias: lista de turno con botón de llamar (`ACTION_DIAL`) y de mapa (`geo:`).
   - Sismos: lista de sismos a <100 km con magnitud coloreada y distancia al epicentro estimado; polling cada 15 s mientras la pestaña está visible.
   - Clima: detalle actual (sensación térmica, viento, presión, precipitación, recomendación en chileno) + el pronóstico de 7 días y UV ampliados.
4. **Textos en `strings.xml`** (lo que lint hoy marca como `HardcodedText` / `SetTextI18n`).

## No-metas

- Volcán Nevados de Chillán: descartado (no hay fuente con monitoreo constante; el feed semanal del Smithsonian no basta).
- Widgets de pantalla de inicio, Wear OS, tablets con layout propio.
- Cambiar los repositorios, la lógica de dominio (`SismoDomain`, `GeoData`) ni el worker de notificaciones, salvo lo necesario para exponer estado a Compose.
- Publicar en Play Store en este trabajo.

## Anti-metas (sería un fracaso aunque "funcione")

- Que alguna pestaña quede con el estilo antiguo (app a medio renovar).
- Perder funcionalidad existente: llamar/mapa en farmacias, swipe-to-refresh, estados de carga/error con "Reintentar", notificaciones de sismos.
- Que el modo oscuro tenga textos ilegibles o colores que no contrasten.
- Romper los 34 tests unitarios existentes (dominio y repositorios).
- Que una API nueva caída deje la pestaña Inicio en blanco: cada tarjeta falla sola.

## Restricciones

- Proyecto actual: AGP 8.2.0, Kotlin 1.9.22, compileSdk/targetSdk 34, minSdk 26, Gradle 8.2, Java 17 en la máquina.
  El compilador de Compose debe ser compatible con Kotlin 1.9.22 (Compose Compiler **1.5.10**); se usa el **Compose BOM** para alinear versiones.
- Red: en esta máquina Avast intercepta HTTPS y el `gradle.properties` del proyecto obliga a Java a usar `local_truststore.jks` (solo trae el certificado de Avast, alias `gradle_avast`, clave `changeit`), así que Maven Central falla con `PKIX`. `gradle.properties` no se toca. Para compilar se usa un truststore combinado (CAs del JDK + Avast) pasado por línea de comandos. Se crea así, fuera del proyecto, en `%USERPROFILE%\.gradle\combined_truststore.jks`:
  ```powershell
  $ts = "$env:USERPROFILE\.gradle\combined_truststore.jks"
  Copy-Item "$env:JAVA_HOME\lib\security\cacerts" $ts -Force
  keytool -exportcert -alias gradle_avast -keystore local_truststore.jks -storepass changeit -file "$env:TEMP\avast.cer"
  keytool -importcert -noprompt -alias gradle_avast -file "$env:TEMP\avast.cer" -keystore $ts -storepass changeit
  .\gradlew.bat testDebugUnitTest assembleDebug "-Djavax.net.ssl.trustStore=$ts" "-Djavax.net.ssl.trustStorePassword=changeit"
  ```
  Verificación de cada paso: `testDebugUnitTest assembleDebug lintDebug` con ese truststore.
- Las APIs nuevas son gratuitas y sin clave (verificadas el 2026-11-28):
  - Open-Meteo forecast: `current=uv_index,is_day` y `daily=weather_code,temperature_2m_max,temperature_2m_min,precipitation_probability_max,uv_index_max`, `forecast_days=7`, `timezone=auto`. Se amplía la llamada que ya hace `ClimaService`.
  - Feriados: `https://api.boostr.cl/holidays.json` (año actual) y `https://api.boostr.cl/holidays/{año}.json` (para el año siguiente; necesario en diciembre). Campos: `date`, `title`, `extra`.
  - Indicadores: `https://mindicador.cl/api` → `uf.valor`, `dolar.valor`, `utm.valor`, cada uno con su `fecha`.
- **Git / GitHub**: remoto `https://github.com/machukeitor1/infoChillan.git` (público y vacío al 2026-11-28), rama `main`. La carpeta aún no es repositorio: se hace `git init`, se agrega el remoto y el primer commit es el **estado actual** (antes del rediseño), para que el rediseño quede como historial propio.
  - Commits **sin línea de coautor/contribuidor**, uno por etapa terminada y verificada (compila y pasan los tests).
  - Como el repo es **público**, un `.gitignore` deja fuera antes del primer commit: `build/`, `.gradle/`, `.gradle-local/`, `local.properties`, `.idea/`, `.vscode/`, `.kilo/`, `.claude/`, `.superpowers/`, `graphify-out/`, `gradle-8.2-bin.zip`, `local_truststore.jks`, `gradle_cert.pem` y `*.apk`. Se revisa `git status` antes de cada push.
  - Las dos líneas `systemProp.javax.net.ssl.trustStore*` de `gradle.properties` solo sirven en esta máquina y romperían el build en cualquier clon (el `.jks` no se sube). **Decisión mía:** se mueven a `%USERPROFILE%\.gradle\gradle.properties`, apuntando al truststore combinado. Así el `gradle.properties` del repo queda limpio y portable, y en esta máquina ya no hace falta pasar `-D…` por línea de comandos. Esto reemplaza la idea de "no tocar `gradle.properties`".

## Enfoques considerados

| Enfoque | Qué implica | Trade-off |
|---|---|---|
| 1. Material 3 sobre las vistas XML | Cambiar tema y layouts, agregar `InicioFragment` | Menor riesgo y trabajo; degradados y animaciones más laboriosos |
| **2. Reescribir la UI en Compose (elegido)** | Toda la UI en Compose + Material 3; se mantienen ViewModels, repositorios, dominio y worker | Lo más moderno y lucidor, también en el código; varias veces más trabajo |
| 3. Mixto | Inicio en Compose, resto en XML con Material 3 | Dos formas de UI en la misma app |

Se eligió **2** porque la meta es impresionar también a quien revise el código, y Compose hace naturales los degradados, animaciones y el cambio día/noche.

## Decisiones de diseño tomadas con el usuario

- **Estilo visual = "opción 2" de las maquetas**: estructura limpia de Material 3 (fondos neutros, tarjetas blancas/sutiles) + del estilo oscuro: la **tarjeta del clima con degradado** y la **barra UV de colores**, presentes en ambos modos.
- El degradado de la tarjeta del clima **depende de la hora/`is_day`**: cálido (naranja → rosa) de día, violeta/azul de noche.
- Modo oscuro: fondo con degradado radial azul profundo, tarjetas translúcidas con borde sutil.
- Barra inferior de 5 pestañas: Inicio, Aire, Farmacias, Sismos, Clima (Inicio por defecto).

Maquetas de referencia: `.superpowers/brainstorm/130-1795875958/content/estilo-mezcla-v2.html`.

## Decisiones mías (el usuario puede corregirlas)

- **Sin color dinámico de Android 12 (Material You)**: la paleta de marca fija sostiene el degradado y la identidad.
- **Navegación con Navigation Compose** + `NavigationBar` de Material 3; `MainActivity` pasa a ser una `ComponentActivity` con `setContent`. Se eliminan los fragments y los layouts XML.
- **ViewModels**: se mantienen, exponiendo `StateFlow<UiState>` en vez de `LiveData` (Compose lo consume con `collectAsStateWithLifecycle`). Se mantiene `ViewModelFactory`/`ServiceLocator`; no se introduce Hilt.
- **Polling** (Sismos 15 s, Clima 30 s) ligado al ciclo de vida de la pantalla visible, igual que hoy, mediante `LifecycleResumeEffect`/`repeatOnLifecycle`.
- **Inicio** tiene su propio `InicioViewModel` que reúne clima+UV+pronóstico, aire, feriado e indicadores en paralelo; cada tarjeta tiene su estado (cargando / dato / error) independiente.
- **Feriado regional**: se agrega localmente el **20 de agosto** (natalicio de Bernardo O'Higgins, feriado en Chillán y Chillán Viejo, Ley 20.768), que boostr no incluye.
- **Íconos del clima**: `androidx.compose.material:material-icons-extended` (vía BOM) mapeados desde el código WMO (no emojis), para que se vean nítidos y respeten el tema. Nada de descargar Material Symbols aparte. Los emojis actuales de `Clima` quedan solo como respaldo.
- **Tarjeta de aire en Inicio**: muestra el **peor nivel de MP2.5** entre las estaciones SINCA de Chillán (INIA y Purén), con el nombre de la estación que lo marca; MP2.5 es el contaminante crítico de Chillán (leña en invierno). Si una estación no trae dato se usa la otra; si ninguna, la tarjeta muestra "Sin datos" y un enlace a la pestaña Aire.
- **Alcance de `strings.xml`**: solo los textos de la interfaz (títulos, etiquetas, botones, estados vacíos/error genéricos de las pantallas). Los textos que hoy arman los modelos y el worker (descripciones del clima, recomendaciones en chileno, mensajes de error de los ViewModels, texto de la notificación) **se quedan como están**, coherente con no tocar dominio ni worker.
- **Animaciones** sobrias: entrada escalonada de tarjetas, transición del número de temperatura, cambio suave del degradado. Nada que distraiga.
- **Tipografía**: la de Material 3 por defecto (Roboto); números grandes en peso liviano como en la maqueta.
- **Formato chileno**: `$41.426` (punto de miles), fechas "sáb 28 nov", locale `es-CL`.
- **Tests nuevos**: unitarios para los nuevos repositorios (parseo de feriados y próximo feriado incluyendo cambio de año y el 20 de agosto, indicadores, categorías UV, mapeo WMO → ícono, saludo según hora) y de los ViewModels con un dispatcher de prueba. Sin tests instrumentados de UI (no hay emulador en la máquina), pero se agregan `@Preview` de cada pantalla en claro y oscuro.
- **Ícono de la app**: queda igual (no es parte de este trabajo), aunque se anotó que no muestra la catedral.

## Lo que queda al criterio de quien construya

- Estructura exacta de paquetes para la UI (`ui/inicio`, `ui/aire`, `ui/theme`, componentes compartidos).
- Valores exactos de la paleta y de los degradados, siempre que cumplan contraste AA en ambos modos.
- Cómo cachear feriados e indicadores (basta en memoria por sesión).
- Orden de migración de pantallas.
