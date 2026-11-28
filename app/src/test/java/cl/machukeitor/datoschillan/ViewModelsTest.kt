package cl.machukeitor.datoschillan

import cl.machukeitor.datoschillan.api.SincaApi
import cl.machukeitor.datoschillan.data.repository.SincaRepository
import cl.machukeitor.datoschillan.model.Station
import cl.machukeitor.datoschillan.viewmodel.CalidadAireState
import cl.machukeitor.datoschillan.viewmodel.CalidadAireViewModel
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ViewModelsTest {

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun station(nombre: String, comuna: String) = Station(
        nombre = nombre,
        key = "k",
        latitud = -36.6,
        longitud = -72.1,
        comuna = comuna,
        red = null,
        region = "Región del Ñuble",
        regionIndex = 16,
        calificacion = "",
        empresa = "",
        realtime = emptyList()
    )

    private fun repoSinca(estaciones: List<Station>) = SincaRepository(object : SincaApi {
        override suspend fun getEstaciones(): List<Station> = estaciones
    })

    @Test
    fun `calidadAire pasa de Loading a Success`() {
        val vm = CalidadAireViewModel(repoSinca(listOf(station("Chillán INIA", "Chillán"))))
        val estado = vm.estado.value
        assertTrue(estado is CalidadAireState.Success)
        assertEquals(1, (estado as CalidadAireState.Success).stations.size)
    }

    @Test
    fun `calidadAire sin estaciones da Error`() {
        val vm = CalidadAireViewModel(repoSinca(emptyList()))
        val estado = vm.estado.value
        assertTrue(estado is CalidadAireState.Error)
        assertEquals("No se encontraron estaciones para Chillán", (estado as CalidadAireState.Error).message)
    }

    @Test
    fun `calidadAire refrescando solo durante una recarga`() {
        val lista = listOf(station("Chillán INIA", "Chillán"))
        var gate: CompletableDeferred<Unit>? = null
        val repo = SincaRepository(object : SincaApi {
            override suspend fun getEstaciones(): List<Station> {
                gate?.await()
                return lista
            }
        })
        val vm = CalidadAireViewModel(repo)
        assertTrue(vm.estado.value is CalidadAireState.Success)
        assertEquals(false, vm.refrescando.value)

        gate = CompletableDeferred()
        vm.cargarEstaciones()
        assertEquals(true, vm.refrescando.value)
        assertTrue(vm.estado.value is CalidadAireState.Success)

        gate?.complete(Unit)
        assertEquals(false, vm.refrescando.value)
    }

    @Test
    fun `calidadAire no marca refrescando en la primera carga`() {
        val gate = CompletableDeferred<Unit>()
        val repo = SincaRepository(object : SincaApi {
            override suspend fun getEstaciones(): List<Station> {
                gate.await()
                return emptyList()
            }
        })
        val vm = CalidadAireViewModel(repo)
        assertTrue(vm.estado.value is CalidadAireState.Loading)
        assertEquals(false, vm.refrescando.value)
        gate.complete(Unit)
        assertEquals(false, vm.refrescando.value)
    }

    @Test
    fun `calidadAire reintento desde Error no marca refrescando`() {
        var gate: CompletableDeferred<Unit>? = null
        val repo = SincaRepository(object : SincaApi {
            override suspend fun getEstaciones(): List<Station> {
                gate?.await()
                return emptyList()
            }
        })
        val vm = CalidadAireViewModel(repo)
        assertTrue(vm.estado.value is CalidadAireState.Error)

        gate = CompletableDeferred()
        vm.cargarEstaciones()
        assertTrue(vm.estado.value is CalidadAireState.Loading)
        assertEquals(false, vm.refrescando.value)

        gate?.complete(Unit)
        assertEquals(false, vm.refrescando.value)
    }
}