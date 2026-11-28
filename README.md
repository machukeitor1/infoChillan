# Datos Chillán

Aplicación Android con datos en tiempo real de Chillán, organizada en 5 pestañas:

| Pestaña | Contenido |
|---------|-----------|
| **Inicio** | Resumen: clima actual con UV, aire, próximos 7 días, próximo feriado e indicadores económicos (UF, dólar, UTM) |
| **Aire** | Estaciones de calidad del aire con sus parámetros e ICAP |
| **Farmacias** | Farmacias de turno de Chillán, con llamada y mapa |
| **Sismos** | Sismos a menos de 100 km de Chillán, con notificaciones en segundo plano |
| **Clima** | Clima actual, detalles, índice UV, pronóstico de 7 días y recomendación |

## Fuentes de datos

- **Calidad del aire:** SINCA (Ministerio del Medio Ambiente).
- **Farmacias de turno:** MINSAL.
- **Sismos:** GAEL / CSN (Centro Sismológico Nacional).
- **Clima, pronóstico y UV:** Open-Meteo.
- **Feriados:** boostr.cl.
- **Indicadores económicos:** mindicador.cl.

## Tecnología

- Kotlin, paquete `cl.machukeitor.datoschillan`, minSdk 26, targetSdk 34.
- UI 100 % **Jetpack Compose** con **Material 3** (Compose BOM 2024.02.00), navegación con `navigation-compose` y barra inferior de 5 destinos.
- Tema claro y oscuro con paleta fija (sin color dinámico).
- MVVM: `ViewModel` con `StateFlow`, corrutinas, Retrofit + Gson + OkHttp.
- WorkManager para revisar sismos en segundo plano y DataStore para persistencia.

## Estructura

```
app/src/main/java/cl/machukeitor/datoschillan/
├── api/         Servicios Retrofit (SINCA, MINSAL, GAEL, Open-Meteo, feriados, indicadores)
├── data/        Repositorios y almacenamiento local
├── di/          ServiceLocator y ViewModelFactory
├── domain/      Lógica pura (saludo, resumen de aire, dominio de sismos)
├── model/       Modelos de las APIs y de la UI
├── ui/
│   ├── inicio, aire, farmacias, sismos, clima   Una pantalla Compose por pestaña
│   ├── componentes/   Tarjetas, barra UV, iconos de clima, estados de carga y error
│   ├── formato/       Formato chileno (es-CL): pesos, fechas, días
│   ├── navegacion/    NavHost y barra inferior
│   └── theme/         Colores, tipografía y gradientes
├── viewmodel/   Un ViewModel por pestaña
└── worker/      Revisión periódica de sismos
```

## Compilar y probar

Desde la raíz del proyecto, en Windows:

```powershell
.\gradlew.bat testDebugUnitTest assembleDebug
```

Para el análisis estático: `.\gradlew.bat lintDebug` (informe en `app/build/reports/`).

También se puede abrir la carpeta en Android Studio y ejecutar la configuración `app`.

### Proxy o antivirus que intercepta TLS

Si Gradle falla con errores `PKIX path building failed`, un proxy o antivirus está reemplazando los certificados HTTPS. Importa su certificado raíz en un truststore propio y configúralo en el archivo **del usuario** `~/.gradle/gradle.properties` (nunca en el repositorio):

```properties
systemProp.javax.net.ssl.trustStore=<ruta al truststore>
systemProp.javax.net.ssl.trustStorePassword=<contraseña del truststore>
```

## Licencia

MIT.
