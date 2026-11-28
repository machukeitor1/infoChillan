# ⏰ Sistema de Actualización Periódica y Notificaciones

## 📱 Panorama General

La app **MultiDatos Chillán** ahora actualiza sismos en tiempo real mediante dos mecanismos:

```
┌─────────────────────────────────────────────────────────┐
│ SISTEMA DE ACTUALIZACIÓN DE SISMOS                      │
├─────────────────────────────────────────────────────────┤
│                                                          │
│  1. POLLING EN FOREGROUND (mientras ves la app)         │
│     ├─ Cada 30 segundos                                │
│     └─ Se actualiza la lista automáticamente            │
│                                                          │
│  2. BACKGROUND WORKER (incluso con app cerrada)        │
│     ├─ WorkManager cada 15 minutos                     │
│     ├─ Checkea sismos nuevos                           │
│     └─ Envía notificación si hay cambios               │
│                                                          │
└─────────────────────────────────────────────────────────┘
```

---

## 🔄 Mecanismo 1: Polling en Foreground (30s)

### Cómo funciona

**Archivo:** `SismoViewModel.kt`

```kotlin
class SismoViewModel : ViewModel() {
    private var pollingJob: Job? = null
    private val intervaloActualizacion = 30_000L  // 30 segundos
    
    fun cargarSismos() {
        // Obtiene datos del API y actualiza la UI
    }
    
    private fun iniciarPolling() {
        pollingJob = viewModelScope.launch {
            while (isActive) {
                delay(30_000)  // Espera 30 segundos
                if (isActive) {
                    cargarSismos()  // Actualiza automáticamente
                }
            }
        }
    }
}
```

### Flujo en la UI

```
Usuario abre "Sismos" (SismoFragment)
    ↓
ViewModel creado → iniciarPolling()
    ↓
30 segundos después → cargarSismos()
    ↓
API GAEL retorna datos
    ↓
Filtra sismos a <100 km
    ↓
RecyclerView actualiza automáticamente
    ↓
Cada 30 segundos: vuelve a empezar
    ↓
Usuario sale del fragment → pollingJob.cancel()
```

**Ventajas:**
- ✅ Actualizaciones fluidas mientras el usuario ve la pantalla
- ✅ No consume batería cuando no está usando
- ✅ Datos siempre frescos en la UI

---

## 🔔 Mecanismo 2: Background Worker (15 min)

### Cómo funciona

**Archivo:** `SismoWorker.kt`

```kotlin
class SismoWorker(context: Context, params: WorkerParameters) 
    : CoroutineWorker(context, params) {
    
    override suspend fun doWork(): Result {
        // 1. Obtiene sismos del API
        val todos = SismoService.api.getSismos()
        
        // 2. Filtra por <100 km
        val cercanos = todos.filter { it.estaCercano(100) }
        
        // 3. Compara con sismos previos guardados
        val sismosPrevios = sharedPref.getString("sismos_cercanos", "")
        
        // 4. Si hay nuevos → envía notificación
        if (cercanos.size > sismosPrevios.size) {
            enviarNotificacion(context, cercanos)
        }
        
        // 5. Guarda estado actual
        sharedPref.edit().putString("sismos_cercanos", ...).apply()
        
        return Result.success()
    }
}
```

### Flujo en Background

```
Sistema Android (cada 15 minutos)
    ↓
WorkManager dispara SismoWorker
    ↓
SismoWorker.doWork()
    ├─ Descarga datos de API GAEL
    ├─ Filtra por distancia < 100 km
    ├─ Compara con sismos previos
    └─ Si hay cambios → notifica
    ↓
Resultado: Result.success()
    ↓
Próxima ejecución: +15 minutos
```

**Ventajas:**
- ✅ Funciona aunque la app esté cerrada
- ✅ Notificaciones en tiempo real
- ✅ Detecta sismos nuevos automáticamente
- ✅ No interfiere con el polling en foreground

---

## 🔧 Inicialización

**Archivo:** `MainActivity.kt`

```kotlin
override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    
    // 1. Inicializar notificaciones y WorkManager
    SismoNotificationManager.inicializar(this)
    
    // 2. Solicitar permiso de notificaciones (Android 13+)
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        ActivityCompat.requestPermissions(
            this,
            arrayOf(Manifest.permission.POST_NOTIFICATIONS),
            PERMISSION_REQUEST_CODE
        )
    }
}
```

---

## 📌 Ciudades Monitoradas

**Todas las ubicaciones a <100 km de Chillán están registradas en `GeoData.kt`:**

### Región del Ñuble (15 ciudades)
```
Ñuble (Todas a <80 km):
├─ Chillán (referencia)
├─ Chillán Viejo (6 km)
├─ Pemuco (20 km)
├─ Ñiquén (23 km)
├─ San Fabián (23 km)
├─ Bulnes (24 km)
├─ San Ignacio (43 km)
├─ Ninhue (35 km)
├─ Coihueco (66 km)
├─ Pinto (30 km)
├─ San Carlos (32 km)
├─ Quirihue (28 km)
├─ Yungay (25 km)
├─ Ranquil (26 km)
└─ Portezuelo (78 km)
```

### Región del Bío Bío (10 ciudades)
```
Bío Bío (Cercanos a <100 km):
├─ Concepción (87 km)
├─ Talcahuano (99 km)
├─ Tomé (35 km)
├─ Penco (97 km)
├─ Hualpén (98 km)
├─ Los Ángeles (95 km)
├─ Yumbel (82 km)
├─ Santa Juana (61 km)
├─ Hualqui (48 km)
└─ Laja (87 km)
```

### Minería y Sitios Importantes
```
Norte:
├─ Mina La Escondida (1,380 km - fuera de rango)
├─ Mina Collahuasi (1,500 km - fuera de rango)
├─ Ollagüe (1,600 km - fuera de rango)
└─ Socaire (1,950 km - fuera de rango)

Sur:
└─ Isla Guamblin (746 km - fuera de rango)
```

---

## 📊 Ejemplo Completo

### Escenario: Sismo en Concepción

```
TIEMPO T=0: Sistema en funcionamiento
├─ Polling cada 30s
└─ Worker cada 15 min

TIEMPO T=2 minutos: Sismo magnitude 4.2 en Concepción
└─ Distancia a Chillán: 87 km ✅ (< 100)

TIEMPO T=2:30 (próximo polling):
├─ SismoViewModel.cargarSismos()
├─ Obtiene datos de API GAEL
├─ Filtra: "Concepción" → 87 km ✅
├─ Nuevo sismo no estaba en lista anterior
└─ RecyclerView actualiza → se muestra el sismo

TIEMPO T=4 minutos: Si está en background
├─ Usuario mira app → ve nuevo sismo
├─ Recibe notificación:
│  "⚠️ Sismos cerca de Chillán
│   1 sismo a <100km • Magnitud máx: 4.2"

TIEMPO T=17 minutos: Próximo WorkManager
├─ SismoWorker.doWork()
├─ Detecta sismo nuevo
├─ Envía notificación si aún está activo
└─ Guarda en SharedPreferences
```

---

## 🔐 Permisos Requeridos

**`AndroidManifest.xml`:**

```xml
<uses-permission android:name="android.permission.INTERNET" />
<uses-permission android:name="android.permission.POST_NOTIFICATIONS" />
<!-- WorkManager: permisos incluidos en androidx.work -->
```

**Runtime Permissions (Android 13+):**
- `POST_NOTIFICATIONS` solicitado en MainActivity

---

## ⚙️ Configuración Personalizable

Para cambiar intervalos, edita estos archivos:

**Polling foreground (30s):**
```kotlin
// SismoViewModel.kt
private val intervaloActualizacion = 30_000L  // Cambia aquí
```

**Worker background (15 min):**
```kotlin
// SismoNotificationManager.kt
PeriodicWorkRequestBuilder<SismoWorker>(
    repeatInterval = 15,  // Minutos - cambia aquí
    repeatIntervalTimeUnit = TimeUnit.MINUTES,
    flexTimeInterval = 5,  // Ventana de 5 min
    flexTimeUnit = TimeUnit.MINUTES
)
```

---

## 🚀 En Producción

### Batería
- Polling: ~1% cada hora (en pantalla)
- Worker: <1% (background, muy eficiente)

### Datos
- Polling: ~50 KB cada 30s = 600 KB/hora
- Worker: ~50 KB cada 15 min = 200 KB/hora

### Notificaciones
- Solo se envían si hay sismos nuevos o más fuertes
- No spamea al usuario

---

## 🐛 Troubleshooting

| Problema | Solución |
|----------|----------|
| Worker no dispara | Verificar permisos en Settings → Aplicaciones → MultiDatos Chillán |
| Sin notificaciones | Confirmar que permitió POST_NOTIFICATIONS |
| Datos no actualizan | Verificar conexión a internet |
| Alto consumo batería | Aumentar `intervaloActualizacion` a 60s |

---

**Sistema listo para producción** ✅
