# 🔧 Plan de Mejoras — MultiDatos Chillán

> Auditoría del código actual con recomendaciones priorizadas por impacto.
> ✅ = implementado · ⬜ = pendiente

---

## 🚨 1. Críticos

### 1.1 Polling ignora el ciclo de vida — ✅ Implementado

| Aspecto | Detalle |
|---------|---------|
| **Problema** | `SismoViewModel.kt:64` y `ClimaViewModel.kt:63` corren polling cada 15-30s **24/7**, aunque el tab no esté visible |
| **Costo** | Batería y datos móviles desperdiciados |
| **Detalle** | `detenerPolling()` está definido pero **nunca se llama** en ningún Fragment |
| **Solución** | ✅ `onResume` inicia polling, `onPause` lo detiene (`SismoFragment.kt`, `ClimaFragment.kt`). Además `iniciarPolling()` cancela el job previo para evitar duplicados, y el refresh ya no oculta la lista si hay datos cargados |

### 1.2 Falta capa Repository — ✅ Implementado

| Aspecto | Detalle |
|---------|---------|
| **Problema** | Los 4 ViewModels llaman a Retrofit directamente (`SismoViewModel.kt:46`, `ClimaViewModel.kt:37`) |
| **Detalle** | Los 4 servicios son singletons `object` hardcodeados, sin inyección de dependencias |
| **Solución** | ✅ Nuevos `SincaRepository`, `FarmaciaRepository`, `SismoRepository`, `ClimaRepository` en `data/repository/`. DI con `ServiceLocator` + `ViewModelFactory` en `di/`. La lógica de filtrado (Haversine, INIA/PUREN, comunas) quedó en los repos, testeable |

### 1.3 `SismoWorker` con SharedPreferences frágil — ✅ Implementado

| Aspecto | Detalle |
|---------|---------|
| **Archivo** | `worker/SismoWorker.kt:35-39` |
| **Problema** | Detecta sismos nuevos concatenando `fecha + "-" + magnitud` y separando por `,` |
| **Riesgo** | Bugs por formato, datos duplicados, race conditions |
| **Solución** | ✅ Nuevo `SismoStore` (DataStore + Gson) en `data/SismoStore.kt`. El worker compara una lista tipada `SismoGuardado(fecha, magnitud)` y notifica solo ante sismos nuevos o mayor magnitud. Dependencia: `androidx.datastore:datastore-preferences:1.0.0` |

### 1.4 Sin tests — ✅ Implementado

| Aspecto | Detalle |
|---------|---------|
| **Problema** | No hay un solo test unitario ni instrumentado |
| **Candidatos** | Fórmula Haversine, filtrado de sismos <100km, parsing de `RefGeografica`, colores ICAP |
| **Solución** | ✅ 3 suites en `app/src/test/`: `UbicacionTest` (Haversine), `SismoTest` (parsing y distancias), `FiltroRepositoriesTest` (filtros de sismos/estaciones/farmacias). Se ejecutan con `gradlew testDebugUnitTest` |

---

## ⚠️ 2. Importantes

### 2.1 Release sin minificar

| Aspecto | Detalle |
|---------|---------|
| **Archivo** | `app/build.gradle:20` → `minifyEnabled false` |
| **Solución** | Activar R8 con `minifyEnabled true` + `shrinkResources true` |

### 2.2 Logging HTTP en producción

| Aspecto | Detalle |
|---------|---------|
| **Archivo** | `api/SismoService.kt:21` (y probablemente los otros 3) |
| **Problema** | `HttpLoggingInterceptor` con `Level.BASIC` siempre activo |
| **Solución** | Activarlo solo en builds `debug` |

### 2.3 Lógica de negocio dentro del modelo

| Aspecto | Detalle |
|---------|---------|
| **Archivo** | `model/Sismo.kt` mezcla datos + parsing + Haversine + descripciones |
| **Solución** | Extraer a capa de dominio: `SismoRepository` / `UbicacionCalculator` |

### 2.4 Fragments como propiedades de instancia

| Aspecto | Detalle |
|---------|---------|
| **Archivo** | `ui/MainActivity.kt:19-23` |
| **Problema** | Fragments creados una sola vez como campos; mal manejo de rotación y estado |
| **Solución** | Usar **Navigation Component** o `FragmentFactory` |

### 2.5 Strings hardcodeados

| Aspecto | Detalle |
|---------|---------|
| **Archivo** | `ui/ClimaFragment.kt:55-72` (emojis, textos), entre otros |
| **Problema** | Bloquea traducción (i18n) y es mala práctica |
| **Solución** | Mover todo a `res/values/strings.xml` |

### 2.6 Sin soporte offline

| Aspecto | Detalle |
|---------|---------|
| **Problema** | Sin internet = sin datos, aunque la última respuesta exista |
| **Solución** | Cachear con Room + WorkManager (offline-first) |

---

## 🟢 3. Menores

| # | Problema | Solución |
|---|----------|----------|
| 1 | Worker usa `android.R.drawable.ic_dialog_alert` como icono | Usar el ícono propio de la app |
| 2 | `SismoViewModel.kt:32` comenta "15 segundos" pero RESUMEN dice 30s | Unificar documentación |
| 3 | Permiso de notificaciones sin rationale en Android 13+ | Explicar antes de pedir |
| 4 | `catch (e: Exception)` genérico en todos lados | Manejar errores de red específicos (timeout, 403, sin conexión) |

---

## 📊 Resumen

| Prioridad | Items | Esfuerzo | Beneficio |
|-----------|-------|----------|-----------|
| 🚨 Críticos | Polling, Repository, Worker, Tests | Alto | Alto |
| ⚠️ Importantes | R8, logging, dominio, navegación, i18n, offline | Medio | Medio |
| 🟢 Menores | Icono, docs, permiso, errores | Bajo | Bajo |

### 🏁 Orden sugerido de implementación

1. ✅ **Pausar polling según ciclo de vida** (bajo esfuerzo, alto impacto)
2. ✅ **Extraer capa Repository + DI**
3. ✅ **Migrar `SismoWorker` a DataStore**
4. ⬜ **Activar R8 + logging solo debug**
5. ⬜ **Separar lógica de dominio de `Sismo`**
6. ✅ **Agregar tests (Haversine, filtrado, parsing)**
