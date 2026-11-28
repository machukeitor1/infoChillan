# MultiDatos Chillán 📱

Aplicación Android que muestra **datos en tiempo real** sobre Chillán:
- 🌍 **Calidad del Aire** (SINCA)
- 💊 **Farmacias de Turno** (MINSAL)
- 📍 **Sismos Detectados** (GAEL)

---

## 📋 Estructura del Proyecto

```
app/
├── src/main/
│   ├── java/cl/chillan/multidatos/
│   │   ├── api/               (Servicios Retrofit)
│   │   │   ├── SincaService.kt       (Calidad aire)
│   │   │   ├── FarmaciaService.kt    (Farmacias MINSAL)
│   │   │   └── SismoService.kt       (Sismos GAEL)
│   │   ├── model/              (Modelos de datos)
│   │   │   ├── Station.kt
│   │   │   ├── Farmacia.kt
│   │   │   └── Sismo.kt
│   │   ├── viewmodel/          (Lógica & Estado)
│   │   │   ├── CalidadAireViewModel.kt (Estaciones SINCA)
│   │   │   ├── FarmaciaViewModel.kt  (Filtro Ñuble)
│   │   │   └── SismoViewModel.kt     (Filtro <100km)
│   │   └── ui/                 (UI & Adaptadores)
│   │       ├── MainActivity.kt       (BottomNavigation)
│   │       ├── CalidadAireFragment.kt
│   │       ├── FarmaciaFragment.kt
│   │       ├── SismoFragment.kt
│   │       ├── StationAdapter.kt
│   │       ├── FarmaciaAdapter.kt
│   │       └── SismoAdapter.kt
│   ├── res/
│   │   ├── layout/
│   │   │   ├── activity_main.xml
│   │   │   ├── fragment_calidad_aire.xml
│   │   │   ├── fragment_farmacias.xml
│   │   │   ├── fragment_sismos.xml
│   │   │   ├── item_station.xml
│   │   │   ├── item_farmacia.xml
│   │   │   └── item_sismo.xml
│   │   ├── menu/
│   │   │   └── bottom_nav_menu.xml   (3 pestañas)
│   │   ├── values/
│   │   │   ├── colors.xml
│   │   │   ├── strings.xml
│   │   │   └── themes.xml
│   │   └── color/
│   │       └── bottom_nav_color.xml
│   └── AndroidManifest.xml
├── build.gradle                (Dependencias: Retrofit, Gson, ViewModel, Coroutines)
└── proguard-rules.pro

settings.gradle
build.gradle (raíz)
```

---

## 🔧 Dependencias Principales

| Librería | Versión | Uso |
|----------|---------|-----|
| **Retrofit 2** | 2.9.0 | Cliente HTTP REST |
| **Gson** | (via Retrofit) | Parser JSON |
| **OkHttp** | 4.12.0 | Interceptor logs |
| **ViewModel** | 2.7.0 | Gestión estado UI |
| **LiveData** | 2.7.0 | Reactividad |
| **Coroutines** | 1.7.3 | Async/await |
| **RecyclerView** | 1.3.2 | Listas |
| **SwipeRefreshLayout** | 1.1.0 | Pull-to-refresh |

---

## 📡 APIs Consumidas

### 1. Calidad del Aire (SINCA)
**Endpoint:** `https://sinca.mma.gob.cl/index.php/json/listadomapa2k19/`

**Filtro:** Estaciones de Chillán/Ñuble
```
Parámetros monitoreados:
  • MP-2.5  (Partículas <2.5 µm)
  • MP-10   (Partículas <10 µm)
  • NO2     (Dióxido de nitrógeno)
  • SO2     (Dióxido de azufre)
  • O3      (Ozono)
```

### 2. Farmacias de Turno (MINSAL)
**Endpoint:** `https://midas.minsal.cl/farmacia_v2/WS/getLocalesTurnos.php`

**Filtro:** Región 16 (Ñuble)
```
Datos por farmacia:
  • Nombre y dirección
  • Teléfono (clickeable para llamar)
  • Horario apertura/cierre
  • Coordenadas (botón Mapa → Google Maps)
  • Día de turno
```

### 3. Sismos (GAEL)
**Endpoint:** `https://api.gael.cloud/general/public/sismos`

**Filtro:** Distancia ≤ 100km (parseado de referencia geográfica)
```
Datos por sismo:
  • Magnitud (color según intensidad: verde/amarillo/naranja/rojo)
  • Profundidad
  • Ubicación relativa
  • Fecha/hora exacta
  • Descripción completa
```

---

## 🚀 Cómo Compilar

### En Android Studio

1. **Abrir proyecto:**
   ```
   File → Open → multidatos chillan/
   ```

2. **Gradle se sincronizará automáticamente**

3. **Compilar:**
   ```
   Build → Build Bundle(s) / APK(s) → Build APK(s)
   ```

4. **Ejecutar en dispositivo/emulador:**
   ```
   Run → Run 'app'
   ```

### Desde línea de comandos

```bash
cd multidatos\ chillan/
./gradlew assembleDebug        # APK debug
./gradlew assembleRelease      # APK release
./gradlew bundleRelease        # Bundle para Play Store
```

---

## 📱 Pantalla Principal

### BottomNavigationView con 3 tabs:

```
┌─────────────────────────────────┐
│ MultiDatos Chillán              │
│ Chillán · Datos en tiempo real  │
├─────────────────────────────────┤
│                                 │
│  [Contenido del Fragment]       │
│                                 │
├─────────────────────────────────┤
│  [Aire] [Farmacias] [Sismos]    │  ← BottomNavigationView
└─────────────────────────────────┘
```

### Tab 1: Calidad del Aire
- Lista de estaciones con parámetros horizontales
- Cards con indicadores de color (ICAP)
- Pull-to-refresh para actualizar

### Tab 2: Farmacias de Turno
- Listado de farmacias de Chillán/Ñuble
- Botón teléfono: abre marcador
- Botón Mapa: abre Google Maps
- Horario y dirección

### Tab 3: Sismos
- Sismos a <100km ordenados por magnitud
- Código de color: 🟢 <3.0 | 🟡 3.0-3.5 | 🟠 3.5-4.0 | 🔴 ≥4.0
- Ubicación relativa (ej: "61 km al O de Mina La Escondida")
- Profundidad y fecha exacta

---

## 🎨 Colores

| Elemento | Color | Código |
|----------|-------|--------|
| Primary | Azul marino | #1B6CA8 |
| Farmacias | Verde | #0F9D58 |
| Sismos (Bueno) | Verde | #2eae00 |
| Sismos (Malo) | Rojo | #c80000 |
| Fondo | Gris claro | #F0F4F8 |

---

## ⚙️ Detalles de Implementación

### Arquitectura
- **MVVM** (Model-View-ViewModel)
- **Fragment** para modularidad
- **LiveData** para reactividad
- **Coroutines** para operaciones asincrónicas

### Handling de Errores
- Try-catch con mensajes amigables
- Botón "Reintentar" en caso de fallos
- Estado de carga con ProgressBar

### Certificados SSL
El endpoint MINSAL requiere trust manager personalizado. `FarmaciaService.kt` maneja esto automáticamente.

### Filtrado de Datos
- **SINCA:** Filtra por región/comuna
- **MINSAL:** Filtra por `fk_region = "16"`
- **GAEL:** Parsea distancia del texto con Regex

---

## 📝 Ejemplo de Datos Reales

### Estación SINCA (Chillán)
```json
{
  "nombre": "Estación Central",
  "comuna": "Chillán",
  "region": "Región del Ñuble",
  "realtime": [
    {
      "name": "MP-2.5",
      "value": 12.5,
      "unit": "µg/m³",
      "status": "bueno",
      "color": "#2eae00"
    }
  ]
}
```

### Farmacia MINSAL (Chillán)
```json
{
  "local_nombre": "AHUMADA",
  "local_direccion": "CALLE 5 DE ABRIL 702",
  "local_telefono": "2216984",
  "local_lat": "-36.609155",
  "local_lng": "-72.1019562",
  "funcionamiento_hora_apertura": "09:00:00",
  "funcionamiento_hora_cierre": "23:59:00"
}
```

### Sismo GAEL
```json
{
  "Fecha": "2026-04-16 08:47:40",
  "Magnitud": "3.3",
  "Profundidad": "71",
  "RefGeografica": "61 km al O de Mina La Escondida"
}
```

---

## 🐛 Troubleshooting

### APK no instala
→ Verificar que MinSDK sea 26+ en el dispositivo

### API retorna 403
→ Certificado MINSAL: `FarmaciaService.kt` ya lo maneja

### Datos no actualizan
→ Deslizar hacia abajo para refrescar (SwipeRefresh)

### Fragment no muestra datos
→ Verificar conexión a internet
→ Revisar logcat para errores de Retrofit

---

## 📧 Autor
Generado con **Claude Code** - MultiDatos Chillán v1.0

## 📄 Licencia
MIT (libre para usar/modificar)

---

**¡Listo para compilar y publicar en Play Store!** 🚀
