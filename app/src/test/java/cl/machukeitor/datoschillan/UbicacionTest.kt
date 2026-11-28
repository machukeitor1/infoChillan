package cl.machukeitor.datoschillan

import cl.machukeitor.datoschillan.model.GeoData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class UbicacionTest {

    @Test
    fun `distancia de una ubicacion a si misma es cero`() {
        assertEquals(0.0, GeoData.CHILLAN.distanciaA(GeoData.CHILLAN), 0.001)
    }

    @Test
    fun `distancia Chillan a Concepcion es de aproximadamente 88 km`() {
        val concepcion = GeoData.obtenerUbicacion("Concepción")
        assertTrue("Concepción debería estar registrada", concepcion != null)

        val dist = GeoData.CHILLAN.distanciaA(concepcion!!)
        assertTrue("Distancia real calculada: $dist km", dist in 80.0..95.0)
    }

    @Test
    fun `distancia es simetrica`() {
        val concepcion = GeoData.obtenerUbicacion("Concepción")!!
        val ida = GeoData.CHILLAN.distanciaA(concepcion)
        val vuelta = concepcion.distanciaA(GeoData.CHILLAN)
        assertEquals(ida, vuelta, 0.001)
    }

    @Test
    fun `todas las ubicaciones cercanas estan a menos de 100 km`() {
        GeoData.obtenerCercanas().forEach { ubicacion ->
            val dist = GeoData.CHILLAN.distanciaA(ubicacion)
            assertTrue("${ubicacion.nombre} está a $dist km", dist < 100)
        }
    }

    @Test
    fun `la busqueda ignora tildes y mayusculas`() {
        assertEquals("Chillán", GeoData.obtenerUbicacion("CHILLAN")?.nombre)
        assertEquals("Concepción", GeoData.obtenerUbicacion("concepcion")?.nombre)
        assertEquals("Ñiquén", GeoData.obtenerUbicacion("Niquen")?.nombre)
    }

    @Test
    fun `Chillan Viejo no se confunde con Chillan`() {
        assertEquals("Chillán Viejo", GeoData.obtenerUbicacion("Chillán Viejo")?.nombre)
        assertEquals("Chillán Viejo", GeoData.obtenerUbicacion("sector Chillán Viejo")?.nombre)
    }

    @Test
    fun `la busqueda parcial exige palabras completas`() {
        assertEquals("Cobquecura", GeoData.obtenerUbicacion("Cobquecura, Ñuble")?.nombre)
        // "Laja" no debe coincidir dentro de "Lajas", ni "Lota" dentro de "Pelota"
        assertNull(GeoData.obtenerUbicacion("Las Lajas"))
        assertNull(GeoData.obtenerUbicacion("Pelotas"))
        assertNull(GeoData.obtenerUbicacion(""))
    }

    @Test
    fun `las comunas de Nuble estan a menos de 100 km de Chillan`() {
        listOf(
            "Bulnes", "Cobquecura", "Coelemu", "Coihueco", "El Carmen", "Ninhue", "Ñiquén",
            "Pemuco", "Pinto", "Portezuelo", "Quillón", "Quirihue", "Ránquil", "San Carlos",
            "San Fabián", "San Ignacio", "San Nicolás", "Trehuaco", "Yungay"
        ).forEach { nombre ->
            val lugar = GeoData.obtenerUbicacion(nombre)
            assertNotNull("$nombre debería estar registrado", lugar)
            val dist = GeoData.CHILLAN.distanciaA(lugar!!)
            assertTrue("$nombre está a $dist km", dist < 100)
        }
    }

    @Test
    fun `Pemuco queda al sur de Chillan y Niquen al norte`() {
        val pemuco = GeoData.obtenerUbicacion("Pemuco")!!
        val niquen = GeoData.obtenerUbicacion("Ñiquén")!!
        assertTrue(pemuco.latitud < GeoData.CHILLAN.latitud)
        assertTrue(niquen.latitud > GeoData.CHILLAN.latitud)
    }

    @Test
    fun `una mina del norte queda fuera del rango de 100 km`() {
        val escondida = GeoData.obtenerUbicacion("Mina La Escondida")!!
        val dist = GeoData.CHILLAN.distanciaA(escondida)
        assertTrue("Mina La Escondida está a $dist km", dist > 1000)
    }
}
