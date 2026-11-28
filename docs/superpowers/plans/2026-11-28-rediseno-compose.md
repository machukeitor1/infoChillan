# Rediseño Compose de "Datos Chillán": plan de implementación

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Reescribir toda la interfaz en Jetpack Compose + Material 3 (claro/oscuro) y agregar la pestaña Inicio con clima, UV, aire, pronóstico 7 días, próximo feriado e indicadores.

**Architecture:** Se conservan repositorios, dominio (`SismoDomain`, `GeoData`), worker y `ServiceLocator`/`ViewModelFactory`. Se agregan dos repositorios (feriados, indicadores) y se amplía el de clima. Los ViewModels pasan de `LiveData` a `StateFlow`; la UI es una `ComponentActivity` con `Scaffold` + `NavigationBar` + Navigation Compose. Cada pestaña se migra en su propia tarea y borra su fragment/adapter/layout al terminar.

**Tech Stack:** Kotlin 1.9.22, AGP 8.2.0, Compose BOM `2024.02.00` (Compose Compiler `1.5.10`), Material 3, Navigation Compose `2.7.7`, lifecycle `2.7.0`, Retrofit/Gson (existentes), JUnit 4 + `kotlinx-coroutines-test:1.7.3`.

**Spec:** `docs/superpowers/specs/2026-11-28-rediseno-compose-design.md`

## Global Constraints

- Paquete base `cl.machukeitor.datoschillan`; minSdk 26 (se puede usar `java.time`), compile/targetSdk 34.
- Compose Compiler `1.5.10` (único compatible con Kotlin 1.9.22); versiones de Compose solo vía BOM.
- Sin color dinámico (Material You). Paleta fija de la marca.
- Formato chileno, `Locale("es", "CL")`: `$41.426`, fechas tipo "sáb 28 nov".
- Textos de la UI en `res/values/strings.xml`. Textos que arman los modelos/worker se quedan como están.
- No modificar `SismoDomain`, `GeoData`, `SismoWorker`, `SismoNotificationManager`, `SismoStore` ni la lógica de filtrado de los repositorios.
- Los 34 tests existentes deben seguir pasando en cada tarea.
- Verificación de cada tarea: `.\gradlew.bat testDebugUnitTest assembleDebug` → `BUILD SUCCESSFUL`. La última tarea agrega `lintDebug` sin errores.
- Git: remoto `https://github.com/machukeitor1/infoChillan.git`, rama `main`. Mensajes en español estilo Conventional Commits. **Nunca** agregar líneas `Co-Authored-By` ni atribución a Claude/Anthropic. Revisar `git status` antes de cada push: el repo es público.

## Review Focus

1. **Diciembre sin más feriados en el año**: después del 25-dic el próximo feriado es el 1-ene del año siguiente → se consulta `holidays/{año+1}.json` (test en Tarea 3).
2. **Hoy es feriado**: debe mostrarse como "hoy" (0 días), no saltar al siguiente (test en Tarea 3).
3. **SINCA sin dato de MP2.5 en una o ambas estaciones**: se usa la otra; si ninguna, "Sin datos" (tests en Tarea 6).
4. **Una API de Inicio caída**: solo su tarjeta queda en error; las demás muestran datos (test en Tarea 6).
5. **Open-Meteo sin `daily` o con valores nulos**: el clima actual se muestra igual y el pronóstico queda vacío, sin crash (test en Tarea 2).

---

### Task 0: Repositorio git y build portable

**Files:**
- Create: `.gitignore`
- Modify: `gradle.properties` (quitar las 2 líneas `systemProp.javax.net.ssl.trustStore*`)
- Modify (fuera del repo): `%USERPROFILE%\.gradle\gradle.properties`
- Create (fuera del repo): `%USERPROFILE%\.gradle\combined_truststore.jks`

- [ ] **Step 1: Crear el truststore combinado** con los 3 comandos `Copy-Item`/`keytool` de la sección Restricciones del spec.
- [ ] **Step 2: Mover la configuración SSL al nivel de usuario.** Agregar a `%USERPROFILE%\.gradle\gradle.properties` (crearlo si no existe; no borrar lo que tenga):
  ```
  systemProp.javax.net.ssl.trustStore=C:/Users/<usuario>/.gradle/combined_truststore.jks
  systemProp.javax.net.ssl.trustStorePassword=changeit
  ```
  y quitar esas dos líneas del `gradle.properties` del proyecto (quedan `systemProp.org.gradle.daemon=false` y `android.useAndroidX=true`).
- [ ] **Step 3: Verificar** sin flags `-D`: `.\gradlew.bat testDebugUnitTest assembleDebug` → `BUILD SUCCESSFUL`, 34 tests.
- [ ] **Step 4: `.gitignore`** con exactamente: `build/`, `.gradle/`, `.gradle-local/`, `local.properties`, `.idea/`, `.vscode/`, `.kilo/`, `.claude/`, `.superpowers/`, `graphify-out/`, `gradle-8.2-bin.zip`, `local_truststore.jks`, `gradle_cert.pem`, `*.apk`, `captures/`.
- [ ] **Step 5: Init y revisión.** `git init -b main`, `git remote add origin https://github.com/machukeitor1/infoChillan.git`, `git add -A`, `git status --short`. Esperado: ninguna ruta de la lista anterior; sí `app/`, `gradle/wrapper/`, `gradlew*`, `*.gradle`, `gradle.properties`, docs `.md`.
- [ ] **Step 6: Commit y push.** `git commit -m "chore: estado inicial de Datos Chillán"` y `git push -u origin main`.

---

### Task 1: Base de Compose, tema y navegación

**Files:**
- Modify: `app/build.gradle`, `app/src/main/res/values/themes.xml`, `app/src/main/res/values/strings.xml`
- Create: `app/src/main/java/cl/machukeitor/datoschillan/ui/theme/Color.kt`, `ui/theme/Theme.kt`, `ui/theme/Gradientes.kt`
- Create: `ui/navegacion/Destino.kt`, `ui/navegacion/AppNavegacion.kt`
- Rewrite: `ui/MainActivity.kt`

**Interfaces:**
- Produces: `@Composable fun DatosChillanTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit)`
- Produces: `object Gradientes { val dia: Brush; val noche: Brush; val uv: Brush; @Composable fun fondoPantalla(): Brush }` (fondo: liso `colorScheme.background` en claro, radial `#2B3A67 → #0E1324` en oscuro)
- Produces: `enum class Destino(val ruta: String, @StringRes val etiqueta: Int, val icono: ImageVector) { INICIO, AIRE, FARMACIAS, SISMOS, CLIMA }` con rutas `"inicio"`, `"aire"`, `"farmacias"`, `"sismos"`, `"clima"`
- Produces: `@Composable fun AppNavegacion()`: `Scaffold` con `NavigationBar` de los 5 destinos y `NavHost(startDestination = "inicio")`; al cambiar de pestaña usa `popUpTo(startDestination) { saveState = true }`, `launchSingleTop = true`, `restoreState = true`. Mientras una pantalla no esté migrada, su ruta muestra un `Text` con su nombre.

- [ ] **Step 1: Dependencias.** En `app/build.gradle`: `buildFeatures { compose true }` (mantener `viewBinding true` y `buildConfig true` hasta la Tarea 10), `composeOptions { kotlinCompilerExtensionVersion '1.5.10' }`, y:
  ```
  implementation platform('androidx.compose:compose-bom:2024.02.00')
  implementation 'androidx.compose.ui:ui'
  implementation 'androidx.compose.ui:ui-tooling-preview'
  implementation 'androidx.compose.material3:material3'
  implementation 'androidx.compose.material:material-icons-extended'
  implementation 'androidx.activity:activity-compose:1.8.2'
  implementation 'androidx.navigation:navigation-compose:2.7.7'
  implementation 'androidx.lifecycle:lifecycle-runtime-compose:2.7.0'
  implementation 'androidx.lifecycle:lifecycle-viewmodel-compose:2.7.0'
  debugImplementation 'androidx.compose.ui:ui-tooling'
  testImplementation 'org.jetbrains.kotlinx:kotlinx-coroutines-test:1.7.3'
  ```
- [ ] **Step 2: Tema de ventana.** `themes.xml`: parent `Theme.Material3.DayNight.NoActionBar`, sin los ítems de color (los pone Compose).
- [ ] **Step 3: Paleta y tema.** `Color.kt`: primario `#1B6CA8`, fondo claro `#F6F8FC`, superficie clara `#FFFFFF`, contenedor primario claro `#D3E4FF`, fondo oscuro `#0E1324`, superficie oscura `#FFFFFF` al 7 % sobre fondo, texto oscuro `#E8ECF8`, error `#DC2626`. `Gradientes.dia = linear(#FF8A3D → #FF3D77)`, `noche = linear(#3A4BB8 → #7B3FE4)`, `uv = horizontal(#3DDC84, #FFD23F, #FF8A3D, #FF3D3D, #B04DFF)`. `DatosChillanTheme` usa `lightColorScheme`/`darkColorScheme` y pinta las barras de sistema del color del fondo.
- [ ] **Step 4: Strings de navegación** en `strings.xml`: `nav_inicio` "Inicio", `nav_aire` "Aire", `nav_farmacias` "Farmacias", `nav_sismos` "Sismos", `nav_clima` "Clima". Íconos: `Icons.Rounded.Home`, `Air`, `LocalPharmacy`, `Sensors`, `WbSunny`.
- [ ] **Step 5: `MainActivity`** pasa a `ComponentActivity`: en `onCreate` mantiene `SismoNotificationManager.inicializar(this)` y la petición de `POST_NOTIFICATIONS` (Android 13+), llama `enableEdgeToEdge()` y `setContent { DatosChillanTheme { AppNavegacion() } }`. Los fragments quedan en el código sin usarse.
- [ ] **Step 6: Verificar**: `.\gradlew.bat testDebugUnitTest assembleDebug` → `BUILD SUCCESSFUL`, 34 tests.
- [ ] **Step 7: Commit** `feat: base de Jetpack Compose con Material 3 y navegación de 5 pestañas`.

---

### Task 2: Pronóstico de 7 días, UV e ícono del clima (datos)

**Files:**
- Modify: `api/ClimaService.kt`, `model/Clima.kt`, `data/repository/ClimaRepository.kt`
- Create: `model/ClimaUi.kt`
- Test: `app/src/test/java/cl/machukeitor/datoschillan/ClimaRepositoryTest.kt`

**Interfaces:**
- Produces en `ClimaApi.getClimaChillan(...)`: `current` default pasa a `"temperature_2m,relative_humidity_2m,weather_code,wind_speed_10m,apparent_temperature,precipitation,pressure_msl,wind_direction_10m,uv_index,is_day"`; nuevo parámetro `@Query("daily") daily: String = "weather_code,temperature_2m_max,temperature_2m_min,precipitation_probability_max,uv_index_max"` y `@Query("forecast_days") dias: Int = 7`.
- Produces: `ClimaActual` agrega `@SerializedName("uv_index") val uv: Double?` y `@SerializedName("is_day") val esDia: Int?` (ambos al final, con default `null`). `ClimaResponse` agrega `@SerializedName("daily") val diario: Diario?`.
- Produces: `data class Diario(time: List<String>?, weather_code: List<Int?>?, temperature_2m_max: List<Double?>?, temperature_2m_min: List<Double?>?, precipitation_probability_max: List<Int?>?, uv_index_max: List<Double?>?)` con nombres Kotlin `fechas, codigos, maximas, minimas, probLluvia, uvMax`.
- Produces: `data class PronosticoDia(val fecha: LocalDate, val codigo: Int, val maxima: Double, val minima: Double, val probLluvia: Int?, val uvMax: Double?)`
- Produces: `Clima` agrega al final `val uv: Double? = null, val esDeDia: Boolean = true, val pronostico: List<PronosticoDia> = emptyList()`.
- Produces en `ClimaUi.kt`: `enum class TipoClima { DESPEJADO, PARCIAL, NUBLADO, NIEBLA, LLOVIZNA, LLUVIA, NIEVE, TORMENTA }`, `fun tipoClima(codigoWmo: Int): TipoClima`, `enum class NivelUv { BAJO, MODERADO, ALTO, MUY_ALTO, EXTREMO }`, `fun nivelUv(uv: Double): NivelUv`.

- [ ] **Step 1: Tests que fallan** en `ClimaRepositoryTest` (API falsa que devuelve un `ClimaResponse` armado a mano):
  - `pronostico arma 7 dias con fecha, maxima y minima` → con 7 fechas `"2026-11-28"`…, `pronostico.size == 7`, `pronostico[0].fecha == LocalDate.of(2026,11,28)`, `pronostico[0].maxima == 31.9`, `minima == 13.6`.
  - `dia con valores nulos se omite` → si `maximas[2] == null`, `pronostico.size == 6` y no aparece esa fecha.
  - `sin daily el clima actual sigue funcionando` → `diario = null` ⇒ `pronostico.isEmpty()` y `temperatura` correcta.
  - `uv y esDeDia vienen del current` → `uv = 7.35`, `esDia = 0` ⇒ `clima.uv == 7.35`, `clima.esDeDia == false`; `esDia = null` ⇒ `esDeDia == true`.
  - `tipoClima mapea codigos WMO`: `0→DESPEJADO`, `1,2→PARCIAL`, `3→NUBLADO`, `45,48→NIEBLA`, `51..57→LLOVIZNA`, `61..67, 80..82→LLUVIA`, `71..77, 85, 86→NIEVE`, `95..99→TORMENTA`, desconocido (`42`) `→NUBLADO`.
  - `nivelUv usa la escala de la OMS`: `0.0, 2.9→BAJO`; `3.0, 5.9→MODERADO`; `6.0, 7.9→ALTO`; `8.0, 10.9→MUY_ALTO`; `11.0→EXTREMO`.
- [ ] **Step 2: Ejecutar** `.\gradlew.bat testDebugUnitTest --tests "*ClimaRepositoryTest"` → FAIL (no compila).
- [ ] **Step 3: Implementar** los campos, `Diario`, `PronosticoDia`, `tipoClima`, `nivelUv` y el mapeo en `ClimaRepository.obtenerClimaChillan()` (un día entra solo si tiene fecha, código, máxima y mínima no nulos).
- [ ] **Step 4: Ejecutar** todos los tests → PASS (34 + 6).
- [ ] **Step 5: Commit** `feat: pronóstico de 7 días e índice UV desde Open-Meteo`.

---

### Task 3: Feriados (datos)

**Files:**
- Create: `api/FeriadoService.kt`, `model/Feriado.kt`, `data/repository/FeriadoRepository.kt`
- Modify: `di/ServiceLocator.kt`
- Test: `app/src/test/java/cl/machukeitor/datoschillan/FeriadoRepositoryTest.kt`

**Interfaces:**
- Produces: `interface FeriadoApi { @GET("holidays/{anio}.json") suspend fun delAnio(@Path("anio") anio: Int): FeriadosResponse }`; `FeriadoService.api` con base `https://api.boostr.cl/` (mismo patrón OkHttp/logging de `SismoService`).
- Produces: `data class FeriadosResponse(val status: String?, val data: List<FeriadoDto>?)`, `data class FeriadoDto(val date: String, val title: String, val extra: String?)`
- Produces: `data class Feriado(val fecha: LocalDate, val nombre: String, val irrenunciable: Boolean)`; `data class FeriadoProximo(val feriado: Feriado, val diasRestantes: Long)`
- Produces: `class FeriadoRepository(private val api: FeriadoApi) { suspend fun proximoFeriado(hoy: LocalDate): FeriadoProximo? }`
- Produces: `ServiceLocator.feriadoRepository`

- [ ] **Step 1: Tests que fallan** (API falsa con un mapa año → lista):
  - `devuelve el feriado mas cercano desde hoy` → hoy `2026-11-28`, datos 2026 con 1-nov, 8-dic, 25-dic ⇒ `"Inmaculada Concepción"`, `diasRestantes == 10`.
  - `si hoy es feriado devuelve hoy con 0 dias` → hoy `2026-12-08` ⇒ 8-dic, `0`.
  - `despues del ultimo feriado del año consulta el año siguiente` → hoy `2026-12-26` ⇒ pide 2027, devuelve `"Año Nuevo"` `2027-01-01`, `diasRestantes == 6`.
  - `incluye el 20 de agosto de Chillan aunque la API no lo traiga` → hoy `2026-08-16`, datos con 15-ago y 18-sep ⇒ `fecha == 2026-08-20`, nombre `"Natalicio de Bernardo O'Higgins (Chillán y Chillán Viejo)"`.
  - `irrenunciable segun el campo extra` → `extra = "Civil e Irrenunciable"` ⇒ `true`; `"Civil"` ⇒ `false`.
  - `fechas invalidas se ignoran` → `date = "xx"` no rompe y se salta.
- [ ] **Step 2: Ejecutar** `--tests "*FeriadoRepositoryTest"` → FAIL.
- [ ] **Step 3: Implementar.** Pedir `delAnio(hoy.year)`; agregar el 20-ago local si no está; filtrar `fecha >= hoy`; si no queda ninguno, repetir con `hoy.year + 1`. `diasRestantes = ChronoUnit.DAYS.between(hoy, fecha)`. Se usa solo `holidays/{año}.json` (también sirve para el año actual).
- [ ] **Step 4: Ejecutar** todos los tests → PASS.
- [ ] **Step 5: Commit** `feat: próximo feriado con boostr.cl y feriado regional de Chillán`.

---

### Task 4: Indicadores económicos (datos)

**Files:**
- Create: `api/IndicadoresService.kt`, `model/Indicadores.kt`, `data/repository/IndicadoresRepository.kt`, `ui/formato/Formato.kt`
- Modify: `di/ServiceLocator.kt`
- Test: `app/src/test/java/cl/machukeitor/datoschillan/IndicadoresRepositoryTest.kt`

**Interfaces:**
- Produces: `interface IndicadoresApi { @GET("api") suspend fun obtener(): IndicadoresResponse }`, base `https://mindicador.cl/`
- Produces: `data class IndicadoresResponse(val uf: IndicadorDto?, val dolar: IndicadorDto?, val utm: IndicadorDto?)`, `data class IndicadorDto(val valor: Double?, val fecha: String?)`
- Produces: `data class Indicadores(val uf: Double?, val dolar: Double?, val utm: Double?)`; `class IndicadoresRepository(api) { suspend fun obtener(): Indicadores }` (lanza `IllegalStateException` si los tres son `null`)
- Produces en `Formato.kt`: `fun formatearPesos(valor: Double, decimales: Int = 0): String`, `fun formatearFechaCorta(fecha: LocalDate): String`
- Produces: `ServiceLocator.indicadoresRepository`

- [ ] **Step 1: Tests que fallan:**
  - `mapea uf dolar y utm` → `41426.11, 1037.91, 72440.0`.
  - `indicador faltante queda null` → `dolar = null` ⇒ `indicadores.dolar == null`, el resto bien.
  - `sin ningun indicador lanza error` → los tres `null` ⇒ `IllegalStateException`.
  - `formatearPesos usa formato chileno` → `formatearPesos(41426.11) == "$41.426"`, `formatearPesos(1037.91, 2) == "$1.037,91"`, `formatearPesos(72440.0) == "$72.440"`.
  - `formatearFechaCorta en español` → `LocalDate.of(2026,11,28)` ⇒ `"sáb 28 nov"`.
- [ ] **Step 2: Ejecutar** `--tests "*IndicadoresRepositoryTest"` → FAIL.
- [ ] **Step 3: Implementar.** `formatearPesos` con `NumberFormat.getNumberInstance(Locale("es","CL"))` y prefijo `$`; `formatearFechaCorta` con `DateTimeFormatter.ofPattern("EEE d MMM", Locale("es","CL"))` quitando los puntos de las abreviaturas.
- [ ] **Step 4: Ejecutar** todos los tests → PASS.
- [ ] **Step 5: Commit** `feat: UF, dólar y UTM desde mindicador.cl`.

---

### Task 5: Componentes compartidos de la UI

**Files:**
- Create: `ui/componentes/Tarjetas.kt`, `ui/componentes/Estados.kt`, `ui/componentes/IconoClima.kt`, `ui/componentes/BarraUv.kt`, `ui/componentes/CicloVida.kt`
- Modify: `res/values/strings.xml`

**Interfaces:**
- Produces: `@Composable fun TarjetaDato(titulo: String, modifier: Modifier = Modifier, onClick: (() -> Unit)? = null, contenido: @Composable ColumnScope.() -> Unit)`: superficie blanca con sombra leve en claro; translúcida (blanco 7 %) con borde blanco 12 % en oscuro; radio 18 dp.
- Produces: `@Composable fun TarjetaClimaHero(clima: Clima, modifier: Modifier = Modifier)`: fondo `Gradientes.dia` o `.noche` según `clima.esDeDia`, temperatura grande en peso liviano con `AnimatedContent`, descripción, máx/mín del primer día del pronóstico si existe.
- Produces: `@Composable fun BarraUv(uv: Double, modifier: Modifier = Modifier)`: barra `Gradientes.uv` con marcador en `uv / 11` (tope 1).
- Produces: `@Composable fun IconoClima(tipo: TipoClima, esDeDia: Boolean, modifier: Modifier = Modifier)`: `DESPEJADO` → `WbSunny` de día / `NightsStay` de noche; `PARCIAL` → `WbCloudy`; `NUBLADO` → `Cloud`; `NIEBLA` → `Foggy`; `LLOVIZNA` → `Grain`; `LLUVIA` → `WaterDrop`; `NIEVE` → `AcUnit`; `TORMENTA` → `Thunderstorm`.
- Produces: `@Composable fun Cargando()`, `@Composable fun ErrorReintentar(mensaje: String, onReintentar: () -> Unit)`
- Produces: `@Composable fun MientrasVisible(alReanudar: () -> Unit, alPausar: () -> Unit)`: `DisposableEffect` con `LifecycleEventObserver` sobre `LocalLifecycleOwner` (ON_RESUME / ON_PAUSE). Las entradas del `NavHost` se pausan al salir de la ruta, así que el polling solo corre en la pantalla visible.
- Produces strings: `reintentar` (ya existe), `cargando` (ya existe), `sin_datos` (ya existe), `uv_bajo` "Bajo", `uv_moderado` "Moderado", `uv_alto` "Alto", `uv_muy_alto` "Muy alto", `uv_extremo` "Extremo", `actualizado_hace` "Actualizado %1$s".

- [ ] **Step 1: Implementar** los componentes con un `@Preview` claro y uno oscuro (`uiMode = UI_MODE_NIGHT_YES`) para `TarjetaClimaHero`, `BarraUv` y `TarjetaDato`.
- [ ] **Step 2: Verificar**: `.\gradlew.bat testDebugUnitTest assembleDebug` → `BUILD SUCCESSFUL`.
- [ ] **Step 3: Commit** `feat: componentes Compose compartidos (tarjetas, UV, íconos, estados)`.

---

### Task 6: Pestaña Inicio

**Files:**
- Create: `domain/ResumenAire.kt`, `domain/Saludo.kt`, `viewmodel/InicioViewModel.kt`, `ui/inicio/InicioScreen.kt`
- Modify: `di/ViewModelFactory.kt`, `ui/navegacion/AppNavegacion.kt`, `res/values/strings.xml`
- Test: `app/src/test/java/cl/machukeitor/datoschillan/InicioTest.kt`

**Interfaces:**
- Consumes: `ClimaRepository.obtenerClimaChillan(): Clima` (Tarea 2), `SincaRepository.obtenerEstacionesChillan(): List<Station>`, `FeriadoRepository.proximoFeriado(LocalDate)` (Tarea 3), `IndicadoresRepository.obtener()` (Tarea 4), componentes de la Tarea 5.
- Produces: `data class ResumenAire(val estacion: String, val nivel: String, val codigoNivel: Int, val valor: Double?, val unidad: String, val colorHex: String)`; `fun resumirAire(estaciones: List<Station>): ResumenAire?` (parámetro `code == "PM25"` con `tableRow` no nulo; gana el mayor `statusCode`; empate → la primera); `fun limpiarUnidad(html: String): String`.
- Produces: `enum class Saludo { MANANA, TARDE, NOCHE }`, `fun saludoPara(hora: Int): Saludo` (6–11 MANANA, 12–19 TARDE, resto NOCHE).
- Produces: `sealed interface EstadoTarjeta<out T> { object Cargando; data class Listo<T>(val dato: T); data class Error(val mensaje: String) }`
- Produces: `data class InicioUiState(val saludo: Saludo, val clima: EstadoTarjeta<Clima>, val aire: EstadoTarjeta<ResumenAire?>, val feriado: EstadoTarjeta<FeriadoProximo?>, val indicadores: EstadoTarjeta<Indicadores>)`
- Produces: `class InicioViewModel(clima: ClimaRepository, sinca: SincaRepository, feriados: FeriadoRepository, indicadores: IndicadoresRepository, ahora: () -> LocalDateTime = LocalDateTime::now) : ViewModel() { val estado: StateFlow<InicioUiState>; fun cargar() }`: `cargar()` lanza las 4 cargas en paralelo y cada una actualiza solo su tarjeta. Se llama en `init`.

- [ ] **Step 1: Tests que fallan** (`InicioTest`, con `Dispatchers.setMain(UnconfinedTestDispatcher())`):
  - `resumirAire elige el peor nivel de MP25` → INIA statuscode 1, Purén statuscode 3 ⇒ `estacion == "Puren"`, `codigoNivel == 3`.
  - `resumirAire usa la otra estacion si una no tiene MP25` → INIA sin `PM25` ⇒ Purén.
  - `resumirAire sin datos devuelve null` → ambas sin `tableRow` ⇒ `null`.
  - `limpiarUnidad convierte el html de SINCA` → `"&micro;g&#8725;m<sup>3</sup>N"` ⇒ `"µg/m³N"`; `"&micro;g&#8725;m<sup>3</sup>"` ⇒ `"µg/m³"`.
  - `saludoPara segun la hora` → `6→MANANA`, `11→MANANA`, `12→TARDE`, `19→TARDE`, `20→NOCHE`, `3→NOCHE`.
  - `una api caida solo afecta su tarjeta` → la API de indicadores falsa lanza `IOException` ⇒ `indicadores is Error`, y `clima`, `aire` y `feriado` son `Listo`.
- [ ] **Step 2: Ejecutar** `--tests "*InicioTest"` → FAIL.
- [ ] **Step 3: Implementar** las funciones y el ViewModel; registrar `InicioViewModel` en `ViewModelFactory` con los repos del `ServiceLocator`.
- [ ] **Step 4: Implementar `InicioScreen`** con el orden de la maqueta: encabezado (fecha con `formatearFechaCorta` + saludo `saludo_manana` "Buenos días, Chillán" / `saludo_tarde` "Buenas tardes, Chillán" / `saludo_noche` "Buenas noches, Chillán"); `TarjetaClimaHero`; fila UV (`BarraUv` + nivel) + Aire (nivel coloreado con `colorHex`, valor y unidad; al tocar navega a `"aire"`); tarjeta de 7 días (día abreviado, `IconoClima`, máxima); fila Feriado ("8 dic · en 10 días"; "hoy" si es 0; nombre) + Indicadores (UF grande, dólar y UTM debajo con `formatearPesos`). Cada tarjeta muestra su propio `Cargando`/error. Pull-to-refresh llama `cargar()`. Animación de entrada escalonada (`AnimatedVisibility` con 60 ms de retraso por tarjeta). `@Preview` claro y oscuro con datos de ejemplo.
- [ ] **Step 5: Conectar** la ruta `"inicio"` del `NavHost` a `InicioScreen`.
- [ ] **Step 6: Ejecutar** todos los tests y `assembleDebug` → PASS / `BUILD SUCCESSFUL`.
- [ ] **Step 7: Commit** `feat: pestaña Inicio con resumen de Chillán`.

---

### Task 7: Pestaña Aire (SINCA)

**Files:**
- Modify: `viewmodel/CalidadAireViewModel.kt`, `ui/navegacion/AppNavegacion.kt`, `res/values/strings.xml`
- Create: `ui/aire/AireScreen.kt`
- Delete: `ui/CalidadAireFragment.kt`, `ui/StationAdapter.kt`, `ui/ParameterAdapter.kt`, `res/layout/fragment_calidad_aire.xml`, `res/layout/item_station.xml`, `res/layout/item_parameter.xml`
- Test: `app/src/test/java/cl/machukeitor/datoschillan/ViewModelsTest.kt` (se crea aquí; las tareas 8–10 le agregan casos)

**Interfaces:**
- Consumes: `limpiarUnidad` (Tarea 6), componentes (Tarea 5).
- Produces: `CalidadAireViewModel.estado: StateFlow<CalidadAireState>` (reemplaza `uiState: LiveData`); `cargarEstaciones()` sin cambios de lógica. Estado inicial `Loading`.

- [ ] **Step 1: Test que falla** `calidadAire pasa de Loading a Success` (repo con API falsa que devuelve una estación INIA de Chillán) ⇒ `estado.value is CalidadAireState.Success` con 1 estación; y `calidadAire sin estaciones da Error` ⇒ mensaje `"No se encontraron estaciones para Chillán"`.
- [ ] **Step 2: Ejecutar** `--tests "*ViewModelsTest"` → FAIL.
- [ ] **Step 3: Migrar** el ViewModel a `MutableStateFlow`.
- [ ] **Step 4: `AireScreen`**: pull-to-refresh; por estación, una `TarjetaDato` con nombre y comuna; por parámetro, nombre (`MP-2,5`), valor + `limpiarUnidad(unit)`, chip con `status` en mayúscula inicial y fondo `color` de SINCA; hora del dato. Estados `Cargando` / `ErrorReintentar`. Previews claro/oscuro.
- [ ] **Step 5: Conectar** la ruta `"aire"` y borrar los archivos listados.
- [ ] **Step 6: Ejecutar** tests y `assembleDebug` → PASS / `BUILD SUCCESSFUL`.
- [ ] **Step 7: Commit** `feat: pestaña Aire en Compose`.

---

### Task 8: Pestaña Farmacias

**Files:**
- Modify: `viewmodel/FarmaciaViewModel.kt`, `ui/navegacion/AppNavegacion.kt`, `res/values/strings.xml`
- Create: `ui/farmacias/FarmaciasScreen.kt`
- Delete: `ui/FarmaciaFragment.kt`, `ui/FarmaciaAdapter.kt`, `res/layout/fragment_farmacias.xml`, `res/layout/item_farmacia.xml`
- Test: `ViewModelsTest.kt` (agregar)

**Interfaces:**
- Produces: `FarmaciaViewModel.estado: StateFlow<FarmaciaState>` (reemplaza `state: LiveData`).

- [ ] **Step 1: Test que falla** `farmacias filtra Chillan y queda en Success` (una de Chillán y una de Concepción ⇒ 1).
- [ ] **Step 2: Ejecutar** → FAIL.
- [ ] **Step 3: Migrar** el ViewModel a `StateFlow`.
- [ ] **Step 4: `FarmaciasScreen`**: tarjeta por farmacia con nombre (capitalizado como `FarmaciaAdapter.capitalizar` hoy: mover esa función a `ui/formato/Formato.kt` como `fun capitalizarPalabras(texto: String): String`), comuna, dirección, horario `HH:mm–HH:mm`, botón "Llamar" (`Intent.ACTION_DIAL`, `tel:`; si no hay teléfono, deshabilitado con texto "Sin teléfono") y botón "Mapa" (`geo:lat,lng?q=lat,lng(nombre)`). Contador arriba: "N farmacias de turno hoy". Previews.
- [ ] **Step 5: Test** `capitalizarPalabras` → `"FARMACIA CRUZ VERDE"` ⇒ `"Farmacia Cruz Verde"`.
- [ ] **Step 6: Conectar** la ruta, borrar archivos, ejecutar tests y `assembleDebug` → PASS.
- [ ] **Step 7: Commit** `feat: pestaña Farmacias en Compose`.

---

### Task 9: Pestaña Sismos

**Files:**
- Modify: `viewmodel/SismoViewModel.kt`, `ui/navegacion/AppNavegacion.kt`, `res/values/strings.xml`
- Create: `ui/sismos/SismosScreen.kt`
- Delete: `ui/SismoFragment.kt`, `ui/SismoAdapter.kt`, `res/layout/fragment_sismos.xml`, `res/layout/item_sismo.xml`
- Test: `ViewModelsTest.kt` (agregar)

**Interfaces:**
- Consumes: `SismoDomain.extraerLugar`, `SismoDomain.calcularDistanciaReal`, `MientrasVisible` (Tarea 5).
- Produces: `SismoViewModel.estado: StateFlow<SismoState>`; `iniciarPolling()` / `detenerPolling()` sin cambios de lógica.
- Produces: `fun colorMagnitud(magnitud: Double): Color` en `SismosScreen.kt` (≥4.0 `#D32F2F`, ≥3.5 `#F57C00`, ≥3.0 `#FBC02D`, resto `#388E3C`).

- [ ] **Step 1: Test que falla** `sismos expone cercanos y total` (3 sismos, 1 a <100 km ⇒ `Success(cercanos.size == 1, total == 3)`).
- [ ] **Step 2: Ejecutar** → FAIL.
- [ ] **Step 3: Migrar** el ViewModel.
- [ ] **Step 4: `SismosScreen`**: encabezado "N de M sismos a <100 km de Chillán" ("Ningún sismo cercano hoy" si N = 0, con un estado vacío amable); tarjeta por sismo con la magnitud grande coloreada, el lugar, "X km de Chillán" con un decimal, la profundidad y la fecha. `MientrasVisible(alReanudar = vm::iniciarPolling, alPausar = vm::detenerPolling)`. Pull-to-refresh. Previews.
- [ ] **Step 5: Conectar**, borrar archivos, ejecutar tests y `assembleDebug` → PASS.
- [ ] **Step 6: Commit** `feat: pestaña Sismos en Compose`.

---

### Task 10: Pestaña Clima y limpieza final

**Files:**
- Modify: `viewmodel/ClimaViewModel.kt`, `ui/navegacion/AppNavegacion.kt`, `res/values/strings.xml`, `res/values/colors.xml`, `app/build.gradle`, `README.md`
- Create: `ui/clima/ClimaScreen.kt`
- Delete: `ui/ClimaFragment.kt`, `res/layout/fragment_clima.xml`, `res/layout/activity_main.xml`, `res/menu/bottom_nav_menu.xml`, `res/drawable/bottom_nav_color_selector.xml`; los colores sin uso de `colors.xml`.
- Test: `ViewModelsTest.kt` (agregar)

**Interfaces:**
- Produces: `ClimaViewModel.estado: StateFlow<ClimaState>`.

- [ ] **Step 1: Test que falla** `clima queda en Success con pronostico` (API falsa con 7 días ⇒ `Success(clima.pronostico.size == 7)`).
- [ ] **Step 2: Ejecutar** → FAIL.
- [ ] **Step 3: Migrar** el ViewModel.
- [ ] **Step 4: `ClimaScreen`**: `TarjetaClimaHero`; cuadrícula de detalles (sensación térmica, humedad, viento con dirección, presión, precipitación); UV con `BarraUv` y su nivel; lista de 7 días (día, `IconoClima`, barra de rango mín–máx, probabilidad de lluvia, UV máx); tarjeta con `recomendacion`. `MientrasVisible` para el polling. Pull-to-refresh. Previews.
- [ ] **Step 5: Limpieza.** Borrar los archivos listados; en `app/build.gradle` quitar `viewBinding true` y la dependencia `swiperefreshlayout`, y también `constraintlayout` y `recyclerview` si ya no se usan; mover a `strings.xml` cualquier texto de UI que quede en los `*Screen.kt`.
- [ ] **Step 6: Verificar todo**: `.\gradlew.bat testDebugUnitTest assembleDebug lintDebug` → `BUILD SUCCESSFUL`; en `app/build/reports/lint-results-debug.xml`, 0 issues de severidad `Error`/`Fatal` y 0 `HardcodedText`.
- [ ] **Step 7: README.** Actualizar la estructura de paquetes (`cl/machukeitor/datoschillan`), las 5 pestañas, las fuentes de datos (SINCA, MINSAL, GAEL/CSN, Open-Meteo, boostr.cl, mindicador.cl), cómo compilar y la nota sobre los proxies que interceptan TLS (truststore en el `gradle.properties` del usuario).
- [ ] **Step 8: Commit y push**: `git status --short` sin archivos ignorados; `git commit -m "feat: pestaña Clima en Compose y limpieza de la UI anterior"`; `git push`.
