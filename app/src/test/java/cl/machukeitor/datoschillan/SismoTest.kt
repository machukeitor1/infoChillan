package cl.machukeitor.datoschillan

import cl.machukeitor.datoschillan.domain.SismoDomain
import cl.machukeitor.datoschillan.model.Sismo
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SismoTest {

    private fun sismo(
        refGeografica: String,
        magnitud: String = "3.3",
        profundidad: String = "71",
        fecha: String = "2026-04-16 08:47:40"
    ) = Sismo(
        fecha = fecha,
        profundidad = profundidad,
        magnitud = magnitud,
        refGeografica = refGeografica,
        fechaUpdate = "2026-04-16 08:50:00"
    )

    @Test
    fun `extraerLugar obtiene el lugar despues de la preposicion de`() {
        assertEquals("Mina La Escondida", SismoDomain.extraerLugar("61 km al O de Mina La Escondida"))
    }

    @Test
    fun `extraerLugar devuelve la referencia completa si no contiene de`() {
        assertEquals("Chillán", SismoDomain.extraerLugar("Chillán"))
    }

    @Test
    fun `extraerDistanciaReportada obtiene los km del texto`() {
        assertEquals(61, SismoDomain.extraerDistanciaReportada("61 km al O de Mina La Escondida"))
    }

    @Test
    fun `extraerDistanciaReportada devuelve null sin numeros`() {
        assertEquals(null, SismoDomain.extraerDistanciaReportada("Al sur de Chillán"))
    }

    @Test
    fun `extraerDireccionCardinal obtiene la orientacion`() {
        assertEquals("SO", SismoDomain.extraerDireccionCardinal("61 km al SO de Concepción"))
    }

    @Test
    fun `extraerDireccionCardinal vacia sin direccion`() {
        assertEquals("", SismoDomain.extraerDireccionCardinal("Chillán"))
    }

    @Test
    fun `magnitudDouble convierte el string a double`() {
        assertEquals(3.3, sismo("x").magnitud.toDoubleOrNull() ?: 0.0, 0.001)
    }

    @Test
    fun `magnitudDouble devuelve 0 si no es numerica`() {
        val s = sismo("x", magnitud = "N/A")
        assertEquals(0.0, s.magnitud.toDoubleOrNull() ?: 0.0, 0.001)
    }

    @Test
    fun `profundidadInt convierte el string a int`() {
        assertEquals(71, sismo("x").profundidad.toIntOrNull() ?: 0)
    }

    @Test
    fun `profundidadInt devuelve 0 si no es numerica`() {
        val s = sismo("x", profundidad = "--")
        assertEquals(0, s.profundidad.toIntOrNull() ?: 0)
    }

    @Test
    fun `estaCercano es falso para un sismo en el norte de Chile`() {
        assertFalse(SismoDomain.estaCercano("61 km al O de Mina La Escondida", 100))
    }

    @Test
    fun `estaCercano es verdadero para un sismo cerca de Chillan`() {
        assertTrue(SismoDomain.estaCercano("5 km al S de Chillán", 100))
    }

    @Test
    fun `estaCercano es falso para un sismo en Concepción a mas de 100 km`() {
        assertFalse(SismoDomain.estaCercano("50 km al O de Concepción", 50))
    }

    @Test
    fun `la distancia se mide al epicentro, no al lugar de referencia`() {
        // Antes contaba como 0 km por estar referido a Chillán
        val dist = SismoDomain.calcularDistanciaReal("90 km al O de Chillán")!!
        assertEquals(90.0, dist, 0.5)
        assertFalse(SismoDomain.estaCercano("120 km al E de Chillán", 100))
    }

    @Test
    fun `el rumbo acerca o aleja el epicentro de Chillan`() {
        // Concepción está a ~88 km al OSO de Chillán
        val haciaChillan = SismoDomain.calcularDistanciaReal("40 km al E de Concepción")!!
        val alejandose = SismoDomain.calcularDistanciaReal("40 km al O de Concepción")!!
        assertTrue("hacia Chillán: $haciaChillan km", haciaChillan in 40.0..60.0)
        assertTrue("alejándose: $alejandose km", alejandose in 115.0..135.0)
        assertTrue(SismoDomain.estaCercano("40 km al E de Concepción", 100))
    }

    @Test
    fun `entiende los rumbos de 16 vientos`() {
        val nne = SismoDomain.calcularEpicentro("10 km al NNE de Chillán")!!
        assertTrue("debe quedar al norte", nne.latitud > -36.6063)
        assertTrue("y algo al este", nne.longitud > -72.1033)
        val ono = SismoDomain.calcularEpicentro("10 km al ONO de Chillán")!!
        assertTrue("debe quedar al oeste", ono.longitud < -72.1033)
    }

    @Test
    fun `sin distancia o rumbo usa el lugar de referencia`() {
        val sinRumbo = SismoDomain.calcularDistanciaReal("Cerca de Bulnes")!!
        assertEquals(23.1, sinRumbo, 0.5)
        assertEquals(null, SismoDomain.calcularDistanciaReal("30 km al S de Lugar Inexistente"))
    }

    @Test
    fun `descripcion incluye la distancia real calculada`() {
        val s = sismo("5 km al S de Chillán")
        assertTrue(SismoDomain.descripcion(s).contains("km de Chillán"))
    }
}
