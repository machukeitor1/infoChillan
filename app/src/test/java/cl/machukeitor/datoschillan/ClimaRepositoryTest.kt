package cl.machukeitor.datoschillan

import cl.machukeitor.datoschillan.api.ClimaApi
import cl.machukeitor.datoschillan.data.repository.ClimaRepository
import cl.machukeitor.datoschillan.model.ClimaActual
import cl.machukeitor.datoschillan.model.ClimaResponse
import cl.machukeitor.datoschillan.model.Diario
import cl.machukeitor.datoschillan.model.NivelUv
import cl.machukeitor.datoschillan.model.TipoClima
import cl.machukeitor.datoschillan.model.nivelUv
import cl.machukeitor.datoschillan.model.tipoClima
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class ClimaRepositoryTest {

    private fun actual(uv: Double? = null, esDia: Int? = null, codigo: Int = 0) = ClimaActual(
        temperatura = 20.5,
        humedad = 50,
        codigoClima = codigo,
        velocidadViento = 10.0,
        sensacionTermica = 19.0,
        precipitacion = 0.0,
        presion = 1015.0,
        direccionViento = 180,
        tiempo = "2026-11-28T12:00",
        uv = uv,
        esDia = esDia
    )

    private fun diario(maximas: List<Double?> = List(7) { 31.9 }) = Diario(
        fechas = List(7) { LocalDate.of(2026, 11, 28).plusDays(it.toLong()).toString() },
        codigos = List(7) { 3 },
        maximas = maximas,
        minimas = List(7) { 13.6 },
        probLluvia = List(7) { 10 },
        uvMax = List(7) { 8.95 }
    )

    private fun repo(response: ClimaResponse) = ClimaRepository(object : ClimaApi {
        override suspend fun getClimaChillan(
            lat: Double,
            lng: Double,
            current: String,
            daily: String,
            dias: Int,
            timezone: String,
            language: String
        ): ClimaResponse = response
    })

    @Test
    fun `pronostico arma 7 dias con fecha, maxima y minima`() = runBlocking {
        val clima = repo(ClimaResponse(actual(), "America/Santiago", diario())).obtenerClimaChillan()
        assertEquals(7, clima.pronostico.size)
        assertEquals(LocalDate.of(2026, 11, 28), clima.pronostico[0].fecha)
        assertEquals(31.9, clima.pronostico[0].maxima, 0.0)
        assertEquals(13.6, clima.pronostico[0].minima, 0.0)
    }

    @Test
    fun `dia con valores nulos se omite`() = runBlocking {
        val maximas = List<Double?>(7) { 30.0 }.toMutableList().also { it[2] = null }
        val clima = repo(ClimaResponse(actual(), "America/Santiago", diario(maximas))).obtenerClimaChillan()
        assertEquals(6, clima.pronostico.size)
        assertFalse(clima.pronostico.any { it.fecha == LocalDate.of(2026, 11, 30) })
    }

    @Test
    fun `sin daily el clima actual sigue funcionando`() = runBlocking {
        val clima = repo(ClimaResponse(actual(), "America/Santiago", null)).obtenerClimaChillan()
        assertTrue(clima.pronostico.isEmpty())
        assertEquals(20.5, clima.temperatura, 0.0)
    }

    @Test
    fun `uv y esDeDia vienen del current`() = runBlocking {
        val noche = repo(ClimaResponse(actual(uv = 7.35, esDia = 0), "x", null)).obtenerClimaChillan()
        assertEquals(7.35, noche.uv!!, 0.0)
        assertFalse(noche.esDeDia)
        val sinDato = repo(ClimaResponse(actual(esDia = null), "x", null)).obtenerClimaChillan()
        assertTrue(sinDato.esDeDia)
    }

    @Test
    fun `codigoActual viene del current`() = runBlocking {
        val clima = repo(ClimaResponse(actual(codigo = 61), "x", diario())).obtenerClimaChillan()
        assertEquals(61, clima.codigoActual)
    }

    @Test
    fun `tipoClima mapea codigos WMO`() {
        assertEquals(TipoClima.DESPEJADO, tipoClima(0))
        listOf(1, 2).forEach { assertEquals(TipoClima.PARCIAL, tipoClima(it)) }
        assertEquals(TipoClima.NUBLADO, tipoClima(3))
        listOf(45, 48).forEach { assertEquals(TipoClima.NIEBLA, tipoClima(it)) }
        (51..57).forEach { assertEquals(TipoClima.LLOVIZNA, tipoClima(it)) }
        (listOf(61..67, 80..82)).flatten().forEach { assertEquals(TipoClima.LLUVIA, tipoClima(it)) }
        (listOf(71..77, 85..86)).flatten().forEach { assertEquals(TipoClima.NIEVE, tipoClima(it)) }
        (95..99).forEach { assertEquals(TipoClima.TORMENTA, tipoClima(it)) }
        assertEquals(TipoClima.NUBLADO, tipoClima(42))
    }

    @Test
    fun `nivelUv usa la escala de la OMS`() {
        listOf(0.0, 2.9).forEach { assertEquals(NivelUv.BAJO, nivelUv(it)) }
        listOf(3.0, 5.9).forEach { assertEquals(NivelUv.MODERADO, nivelUv(it)) }
        listOf(6.0, 7.9).forEach { assertEquals(NivelUv.ALTO, nivelUv(it)) }
        listOf(8.0, 10.9).forEach { assertEquals(NivelUv.MUY_ALTO, nivelUv(it)) }
        assertEquals(NivelUv.EXTREMO, nivelUv(11.0))
    }
}


