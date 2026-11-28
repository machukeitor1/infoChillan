package cl.machukeitor.datoschillan

import cl.machukeitor.datoschillan.api.IndicadoresApi
import cl.machukeitor.datoschillan.data.repository.IndicadoresRepository
import cl.machukeitor.datoschillan.model.IndicadorDto
import cl.machukeitor.datoschillan.model.IndicadoresResponse
import cl.machukeitor.datoschillan.ui.formato.formatearFechaCorta
import cl.machukeitor.datoschillan.ui.formato.formatearPesos
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate

class IndicadoresRepositoryTest {

    private fun api(respuesta: IndicadoresResponse) = object : IndicadoresApi {
        override suspend fun obtener() = respuesta
    }

    private fun dto(valor: Double) = IndicadorDto(valor, "2026-11-28T03:00:00.000Z")

    @Test
    fun `mapea uf dolar y utm`() = runBlocking {
        val repo = IndicadoresRepository(
            api(IndicadoresResponse(dto(41426.11), dto(1037.91), dto(72440.0)))
        )
        val i = repo.obtener()
        assertEquals(41426.11, i.uf!!, 0.0001)
        assertEquals(1037.91, i.dolar!!, 0.0001)
        assertEquals(72440.0, i.utm!!, 0.0001)
    }

    @Test
    fun `indicador faltante queda null`() = runBlocking {
        val repo = IndicadoresRepository(
            api(IndicadoresResponse(dto(41426.11), null, dto(72440.0)))
        )
        val i = repo.obtener()
        assertNull(i.dolar)
        assertEquals(41426.11, i.uf!!, 0.0001)
        assertEquals(72440.0, i.utm!!, 0.0001)
    }

    @Test(expected = IllegalStateException::class)
    fun `sin ningun indicador lanza error`() {
        runBlocking {
            IndicadoresRepository(api(IndicadoresResponse(null, null, null))).obtener()
        }
    }

    @Test
    fun `formatearPesos usa formato chileno`() {
        assertEquals("$41.426", formatearPesos(41426.11))
        assertEquals("$1.037,91", formatearPesos(1037.91, 2))
        assertEquals("$72.440", formatearPesos(72440.0))
    }

    @Test
    fun `formatearFechaCorta en español`() {
        assertEquals("sáb 28 nov", formatearFechaCorta(LocalDate.of(2026, 11, 28)))
    }
}
