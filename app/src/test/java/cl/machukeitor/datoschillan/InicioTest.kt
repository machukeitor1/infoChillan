package cl.machukeitor.datoschillan

import cl.machukeitor.datoschillan.api.ClimaApi
import cl.machukeitor.datoschillan.api.FeriadoApi
import cl.machukeitor.datoschillan.api.IndicadoresApi
import cl.machukeitor.datoschillan.api.SincaApi
import cl.machukeitor.datoschillan.data.repository.ClimaRepository
import cl.machukeitor.datoschillan.data.repository.FeriadoRepository
import cl.machukeitor.datoschillan.data.repository.IndicadoresRepository
import cl.machukeitor.datoschillan.data.repository.SincaRepository
import cl.machukeitor.datoschillan.domain.Saludo
import cl.machukeitor.datoschillan.domain.limpiarUnidad
import cl.machukeitor.datoschillan.domain.resumirAire
import cl.machukeitor.datoschillan.domain.saludoPara
import cl.machukeitor.datoschillan.model.ClimaActual
import cl.machukeitor.datoschillan.model.ClimaResponse
import cl.machukeitor.datoschillan.model.FeriadoDto
import cl.machukeitor.datoschillan.model.FeriadosResponse
import cl.machukeitor.datoschillan.model.IndicadoresResponse
import cl.machukeitor.datoschillan.model.Parameter
import cl.machukeitor.datoschillan.model.Station
import cl.machukeitor.datoschillan.model.TableRow
import cl.machukeitor.datoschillan.viewmodel.EstadoTarjeta
import cl.machukeitor.datoschillan.viewmodel.InicioViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.IOException
import java.time.LocalDateTime

@OptIn(ExperimentalCoroutinesApi::class)
class InicioTest {

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun fila(codigo: Int, status: String = "bueno") =
        TableRow("#00FF00", status, codigo, "", "MP2,5", null, 12.0, "&micro;g&#8725;m<sup>3</sup>N", null, null)

    private fun estacion(nombre: String, fila: TableRow?, code: String = "PM25") = Station(
        nombre, nombre.lowercase(), 0.0, 0.0, "Chillán", null, "Ñuble", 0, "", "",
        listOf(Parameter(code, code, "", fila))
    )

    @Test
    fun `resumirAire elige el peor nivel de MP25`() {
        val r = resumirAire(
            listOf(estacion("INIA", fila(1)), estacion("Puren", fila(3, "alerta")))
        )!!
        assertEquals("Puren", r.estacion)
        assertEquals(3, r.codigoNivel)
        assertEquals("Alerta", r.nivel)
    }

    @Test
    fun `resumirAire usa la otra estacion si una no tiene MP25`() {
        val r = resumirAire(listOf(estacion("INIA", fila(1), code = "PM10"), estacion("Puren", fila(2))))!!
        assertEquals("Puren", r.estacion)
    }

    @Test
    fun `resumirAire sin datos devuelve null`() {
        assertNull(resumirAire(listOf(estacion("INIA", null), estacion("Puren", null))))
    }

    @Test
    fun `limpiarUnidad convierte el html de SINCA`() {
        assertEquals("µg/m³N", limpiarUnidad("&micro;g&#8725;m<sup>3</sup>N"))
        assertEquals("µg/m³", limpiarUnidad("&micro;g&#8725;m<sup>3</sup>"))
    }

    @Test
    fun `saludoPara segun la hora`() {
        assertEquals(Saludo.MANANA, saludoPara(6))
        assertEquals(Saludo.MANANA, saludoPara(11))
        assertEquals(Saludo.TARDE, saludoPara(12))
        assertEquals(Saludo.TARDE, saludoPara(19))
        assertEquals(Saludo.NOCHE, saludoPara(20))
        assertEquals(Saludo.NOCHE, saludoPara(3))
    }

    @Test
    fun `una api caida solo afecta su tarjeta`() {
        val clima = ClimaRepository(object : ClimaApi {
            override suspend fun getClimaChillan(
                lat: Double, lng: Double, current: String, daily: String,
                dias: Int, timezone: String, language: String
            ) = ClimaResponse(
                ClimaActual(20.0, 50, 0, 5.0, 19.0, 0.0, 1010.0, 180, "2026-11-28T14:00"),
                "America/Santiago"
            )
        })
        val sinca = SincaRepository(object : SincaApi {
            override suspend fun getEstaciones() = listOf(estacion("Puren", fila(1)))
        })
        val feriados = FeriadoRepository(object : FeriadoApi {
            override suspend fun delAnio(anio: Int) =
                FeriadosResponse("success", listOf(FeriadoDto("2026-12-08", "Inmaculada Concepción", "Civil")))
        })
        val indicadores = IndicadoresRepository(object : IndicadoresApi {
            override suspend fun obtener(): IndicadoresResponse = throw IOException("sin red")
        })

        val vm = InicioViewModel(clima, sinca, feriados, indicadores) { LocalDateTime.of(2026, 11, 28, 14, 20) }
        val e = vm.estado.value

        assertTrue(e.indicadores is EstadoTarjeta.Error)
        assertTrue(e.clima is EstadoTarjeta.Listo)
        assertTrue(e.aire is EstadoTarjeta.Listo)
        assertTrue(e.feriado is EstadoTarjeta.Listo)
        assertEquals(Saludo.TARDE, e.saludo)
    }
}
