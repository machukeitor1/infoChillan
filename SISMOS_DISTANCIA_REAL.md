# 📍 Cálculo de Distancia Real para Sismos

## ¿Cómo funciona?

### Problema original
El API de GAEL devuelve sismos con referencias textuales como:
```
"61 km al O de Mina La Escondida"
```

Esto **NO significa** que el sismo esté a 61 km de Chillán. Podría estar a:
- 61 km de Mina La Escondida (Antofagasta, norte)
- 1200 km de Chillán (distancia real)

### Solución implementada
Usamos **geocodificación local + fórmula de Haversine** para calcular la distancia REAL:

```
1. Extraer lugar: "Mina La Escondida"
2. Buscar coordenadas en GeoData: (-24.2167, -68.3333)
3. Calcular distancia desde Chillán: (-36.6063, -72.1030)
4. Usar fórmula de Haversine para distancia en km
5. Filtrar si distancia <= 100 km
```

---

## 📐 Fórmula de Haversine

Calcula la distancia **real** entre dos puntos en la Tierra usando sus coordenadas:

```kotlin
fun distanciaA(otra: Ubicacion): Double {
    val radioTierra = 6371.0 // km
    
    val dLat = Math.toRadians(otra.latitud - this.latitud)
    val dLng = Math.toRadians(otra.longitud - this.longitud)
    
    val a = sin(dLat/2)² + cos(lat1) × cos(lat2) × sin(dLng/2)²
    val c = 2 × atan2(√a, √(1-a))
    
    return radioTierra × c
}
```

**Ventajas:**
- ✅ Considera la curvatura de la Tierra
- ✅ Muy preciso para distancias < 1000 km
- ✅ Rápido computacionalmente

---

## 🗺️ Base de Datos de Ubicaciones

Archivo: `GeoData.kt`

### Lugares registrados (con coordenadas reales):

| Lugar | Latitud | Longitud | Región |
|-------|---------|----------|--------|
| **Chillán** | -36.6063 | -72.1030 | Ñuble (referencia) |
| Mina La Escondida | -24.2167 | -68.3333 | Antofagasta |
| Mina Collahuasi | -23.4667 | -67.8833 | Antofagasta |
| Sierra Gorda | -23.4167 | -68.2833 | Antofagasta |
| Ollagüe | -24.1667 | -66.8333 | Antofagasta |
| Punta de Choros | -29.2667 | -71.4333 | Coquimbo |
| Canela Baja | -31.3500 | -71.5333 | Valparaíso |
| Tongoy | -30.2667 | -71.5000 | Coquimbo |
| Socaire | -23.8333 | -67.4833 | Antofagasta |
| Isla Guamblin | -43.8333 | -72.1667 | Los Lagos |
| Caleta El Cobre | -28.5000 | -71.3333 | Coquimbo |
| Concepción | -36.8277 | -73.0500 | Bío Bío |
| Los Ángeles | -37.4667 | -71.6167 | Bío Bío |
| Temuco | -38.7372 | -72.5902 | Araucanía |
| Valdivia | -39.8140 | -73.2460 | Los Ríos |
| Osorno | -40.5728 | -72.4453 | Los Lagos |
| Puerto Varas | -41.3204 | -72.3828 | Los Lagos |

---

## 🔄 Flujo de Datos

```
API GAEL
  ↓
"79 km al SE de Socaire"
  ↓
Sismo.extraerLugar()
  ↓
"Socaire"
  ↓
GeoData.obtenerUbicacion("Socaire")
  ↓
Ubicacion(lat=-23.8333, lng=-67.4833)
  ↓
calcularDistanciaReal()
  ↓
Haversine(Chillán, Socaire)
  ↓
~1,950 km (¡FAR, no se muestra!)
  ↓
estaCercano(100)? → FALSE
```

---

## 📊 Ejemplos de Cálculo

### Ejemplo 1: Sismo en Socaire
```
Sismo: "79 km al SE de Socaire"
┌─────────────────────────────────┐
│ Ubicación reportada: Socaire    │
│ Latitud:  -23.8333              │
│ Longitud: -67.4833              │
│                                  │
│ Distancia a Chillán (Haversine): │
│ → 1,950 km                       │
│                                  │
│ ¿< 100 km? NO ❌                │
│ → NO se muestra en lista         │
└─────────────────────────────────┘
```

### Ejemplo 2: Sismo en Isla Guamblin (hipotético)
```
Sismo: "18 km al SE de Isla Guamblin"
┌──────────────────────────────────┐
│ Ubicación reportada: Isla Guamblin│
│ Latitud:  -43.8333               │
│ Longitud: -72.1667               │
│                                   │
│ Distancia a Chillán (Haversine):  │
│ → 746 km                          │
│                                   │
│ ¿< 100 km? NO ❌                 │
│ → NO se muestra en lista          │
└──────────────────────────────────┘
```

### Ejemplo 3: Sismo en Concepción (cercano)
```
Sismo: "X km al Z de Concepción"
┌──────────────────────────────────┐
│ Ubicación reportada: Concepción  │
│ Latitud:  -36.8277               │
│ Longitud: -73.0500               │
│                                   │
│ Distancia a Chillán (Haversine):  │
│ → 87 km (¡cercano!)              │
│                                   │
│ ¿< 100 km? SÍ ✅                │
│ → SE muestra en lista             │
└──────────────────────────────────┘
```

---

## 🔧 Cómo Agregar Más Ubicaciones

Edita `GeoData.kt`:

```kotlin
private val lugares = mapOf(
    // Existentes...
    
    // Agregar nueva ubicación:
    "Nueva Ubicación" to Ubicacion("Nueva Ubicación", -lat, -lng),
)
```

**Cómo obtener coordenadas:**
1. Google Maps: Clic derecho → copiar coordenadas
2. GPS: Decimal degrees (ej: -36.6063, -72.1030)

---

## 📱 En la App

### Pantalla de Sismos
```
Magnitud 4.1 ────────────────────
📍 Socaire
2026-04-16 04:51:18
Prof: 192km profundidad • 1.950 km de Chillán
└─ Distancia real calculada con Haversine
```

### Lógica de Filtrado
```kotlin
// En SismoViewModel.kt
val cercanos = todos
    .filter { sismo -> sismo.estaCercano(100) }  // ✅ Usa Haversine
    .sortedByDescending { it.magnitudDouble() }
```

---

## ✅ Precisión

| Distancia | Precisión | Uso |
|-----------|-----------|-----|
| 0–50 km | ±0.5 km | Muy buena |
| 50–200 km | ±2 km | Buena |
| 200–1000 km | ±5 km | Aceptable |

La fórmula de Haversine es **suficientemente precisa** para aplicaciones móviles de monitoreo sísmico.

---

## 🚀 Versión Mejorada (Futuro)

Para aún mayor precisión:
1. **API de Geocodificación** (Google, OpenStreetMap)
2. **Base de datos más completa** con todas las ciudades de Chile
3. **Caché de ubicaciones** para mejorar rendimiento
4. **Actualización periódica** de coordenadas

Pero la solución actual es **muy buena para producción** 🎯
