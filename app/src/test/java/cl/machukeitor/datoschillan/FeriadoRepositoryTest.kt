package cl.machukeitor.datoschillan

import cl.machukeitor.datoschillan.api.FeriadoApi
import cl.machukeitor.datoschillan.data.repository.FeriadoRepository
import cl.machukeitor.datoschillan.model.FeriadoDto
import cl.machukeitor.datoschillan.model.FeriadosResponse
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class FeriadoRepositoryTest {

    private val pedidos = mutableListOf<Int>()

    private fun dto(date: String?, title: String?, extra: String? = "Civil") =
        FeriadoDto(date, title, extra)

    private fun repo(datos: Map<Int, List<FeriadoDto>>) = FeriadoRepository(object : FeriadoApi {
        override suspend fun delAnio(anio: Int): FeriadosResponse {
            pedidos += anio
            return FeriadosResponse("success", datos[anio] ?: emptyList())
        }
    })

    private val datos2026 = listOf(
        dto("2026-11-01", "Todos los Santos"),
        dto("2026-12-08", "Inmaculada Concepción"),
        dto("2026-12-25", "Navidad", "Civil e Irrenunciable")
    )

    @Test
    fun `devuelve el feriado mas cercano desde hoy`() = runBlocking {
        val r = repo(mapOf(2026 to datos2026)).proximoFeriado(LocalDate.of(2026, 11, 28))
        assertNotNull(r)
        assertEquals("Inmaculada Concepción", r!!.feriado.nombre)
        assertEquals(10L, r.diasRestantes)
    }

    @Test
    fun `si hoy es feriado devuelve hoy con 0 dias`() = runBlocking {
        val r = repo(mapOf(2026 to datos2026)).proximoFeriado(LocalDate.of(2026, 12, 8))!!
        assertEquals(LocalDate.of(2026, 12, 8), r.feriado.fecha)
        assertEquals(0L, r.diasRestantes)
    }

    @Test
    fun `despues del ultimo feriado del año consulta el año siguiente`() = runBlocking {
        val datos = mapOf(2027 to listOf(dto("2027-01-01", "Año Nuevo", "Civil e Irrenunciable")))
        val r = repo(datos + (2026 to datos2026)).proximoFeriado(LocalDate.of(2026, 12, 26))!!
        assertTrue(2027 in pedidos)
        assertEquals("Año Nuevo", r.feriado.nombre)
        assertEquals(LocalDate.of(2027, 1, 1), r.feriado.fecha)
        assertEquals(6L, r.diasRestantes)
    }

    @Test
    fun `incluye el 20 de agosto de Chillan aunque la API no lo traiga`() = runBlocking {
        val datos = listOf(dto("2026-08-15", "Asunción de la Virgen"), dto("2026-09-18", "Independencia"))
        val r = repo(mapOf(2026 to datos)).proximoFeriado(LocalDate.of(2026, 8, 16))!!
        assertEquals(LocalDate.of(2026, 8, 20), r.feriado.fecha)
        assertEquals("Natalicio de Bernardo O'Higgins (Chillán y Chillán Viejo)", r.feriado.nombre)
        assertFalse(r.feriado.irrenunciable)
    }

    @Test
    fun `no duplica el 20 de agosto si la API ya lo trae`() = runBlocking {
        val datos = listOf(dto("2026-08-20", "Otro nombre"))
        val r = repo(mapOf(2026 to datos)).proximoFeriado(LocalDate.of(2026, 8, 16))!!
        assertEquals("Otro nombre", r.feriado.nombre)
    }

    @Test
    fun `irrenunciable segun el campo extra`() = runBlocking {
        val datos = listOf(
            dto("2026-12-08", "A", "Civil"),
            dto("2026-12-25", "B", "Civil e Irrenunciable")
        )
        val repo = repo(mapOf(2026 to datos))
        assertFalse(repo.proximoFeriado(LocalDate.of(2026, 12, 8))!!.feriado.irrenunciable)
        assertTrue(repo.proximoFeriado(LocalDate.of(2026, 12, 9))!!.feriado.irrenunciable)
    }

    @Test
    fun `fechas invalidas se ignoran`() = runBlocking {
        val datos = listOf(dto("xx", "Roto"), dto("2026-12-25", "Navidad"))
        val r = repo(mapOf(2026 to datos)).proximoFeriado(LocalDate.of(2026, 12, 1))!!
        assertEquals("Navidad", r.feriado.nombre)
    }

    @Test
    fun `ignora entradas con fecha o titulo nulos`() = runBlocking {
        val datos = listOf(
            dto("2026-12-01", null),
            dto(null, "Sin fecha"),
            dto("2026-12-08", "Inmaculada Concepción")
        )
        val r = repo(mapOf(2026 to datos)).proximoFeriado(LocalDate.of(2026, 11, 28))!!
        assertEquals("Inmaculada Concepción", r.feriado.nombre)
    }
}
