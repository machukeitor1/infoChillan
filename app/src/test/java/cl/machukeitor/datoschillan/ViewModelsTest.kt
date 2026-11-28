package cl.machukeitor.datoschillan

import cl.machukeitor.datoschillan.api.ClimaApi
import cl.machukeitor.datoschillan.api.FarmaciaApi
import cl.machukeitor.datoschillan.api.SincaApi
import cl.machukeitor.datoschillan.api.SismoApi
import cl.machukeitor.datoschillan.data.repository.ClimaRepository
import cl.machukeitor.datoschillan.data.repository.SismoRepository
import cl.machukeitor.datoschillan.model.ClimaActual
import cl.machukeitor.datoschillan.model.ClimaResponse
import cl.machukeitor.datoschillan.model.Diario
import cl.machukeitor.datoschillan.model.Sismo
import cl.machukeitor.datoschillan.viewmodel.ClimaState
import cl.machukeitor.datoschillan.viewmodel.ClimaViewModel
import cl.machukeitor.datoschillan.viewmodel.SismoState
import cl.machukeitor.datoschillan.viewmodel.SismoViewModel
import cl.machukeitor.datoschillan.data.repository.FarmaciaRepository
import cl.machukeitor.datoschillan.model.Farmacia
import cl.machukeitor.datoschillan.ui.formato.capitalizarPalabras
import cl.machukeitor.datoschillan.ui.formato.etiquetaDia
import cl.machukeitor.datoschillan.viewmodel.FarmaciaState
import cl.machukeitor.datoschillan.viewmodel.FarmaciaViewModel
import cl.machukeitor.datoschillan.data.repository.SincaRepository
import cl.machukeitor.datoschillan.model.Station
import cl.machukeitor.datoschillan.viewmodel.CalidadAireState
import cl.machukeitor.datoschillan.viewmodel.CalidadAireViewModel
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.time.LocalDate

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

    private fun farmacia(nombre: String, comuna: String) = Farmacia(
        fecha = "", localId = "1", fkRegion = "", fkComuna = "", fkLocalidad = "",
        localNombre = nombre, comunaNombre = comuna, localidadNombre = comuna,
        localDireccion = "Dir 1", horaApertura = "09:00:00", horaCierre = "23:59:00",
        localTelefono = "", localLat = "-36.6", localLng = "-72.1", funcionamientoDia = "lunes"
    )

    private fun repoFarmacia(lista: List<Farmacia>) = FarmaciaRepository(object : FarmaciaApi {
        override suspend fun getLocalesTurnos(): List<Farmacia> = lista
    })

    @Test
    fun `farmacias filtra Chillan y queda en Success`() {
        val vm = FarmaciaViewModel(
            repoFarmacia(listOf(farmacia("A", "CHILLÁN"), farmacia("B", "CONCEPCION")))
        )
        val estado = vm.estado.value
        assertTrue(estado is FarmaciaState.Success)
        assertEquals(1, (estado as FarmaciaState.Success).farmacias.size)
    }

    @Test
    fun `farmacias refrescando solo durante una recarga`() {
        var gate: CompletableDeferred<Unit>? = null
        val repo = FarmaciaRepository(object : FarmaciaApi {
            override suspend fun getLocalesTurnos(): List<Farmacia> {
                gate?.await()
                return listOf(farmacia("A", "CHILLAN"))
            }
        })
        val vm = FarmaciaViewModel(repo)
        assertTrue(vm.estado.value is FarmaciaState.Success)
        assertEquals(false, vm.refrescando.value)

        gate = CompletableDeferred()
        vm.cargarFarmacias()
        assertEquals(true, vm.refrescando.value)
        assertTrue(vm.estado.value is FarmaciaState.Success)

        gate?.complete(Unit)
        assertEquals(false, vm.refrescando.value)
    }

    @Test
    fun `farmacias reintento desde Error no marca refrescando`() {
        var falla = true
        var gate: CompletableDeferred<Unit>? = null
        val repo = FarmaciaRepository(object : FarmaciaApi {
            override suspend fun getLocalesTurnos(): List<Farmacia> {
                gate?.await()
                if (falla) throw RuntimeException("boom")
                return emptyList()
            }
        })
        val vm = FarmaciaViewModel(repo)
        assertTrue(vm.estado.value is FarmaciaState.Error)

        gate = CompletableDeferred()
        vm.cargarFarmacias()
        assertTrue(vm.estado.value is FarmaciaState.Loading)
        assertEquals(false, vm.refrescando.value)
        falla = false
        gate?.complete(Unit)
        assertEquals(false, vm.refrescando.value)
    }

    private fun sismo(ref: String, mag: String = "3.5") = Sismo(
        fecha = "2026-11-28 10:00:00", profundidad = "30", magnitud = mag,
        refGeografica = ref, fechaUpdate = ""
    )

    private val sismoCercano = "5 km al S de Chillán"
    private val sismoLejano = "61 km al O de Mina La Escondida"

    @Test
    fun `sismos expone cercanos y total`() {
        val repo = SismoRepository(object : SismoApi {
            override suspend fun getSismos(): List<Sismo> =
                listOf(sismo(sismoCercano), sismo(sismoLejano), sismo(sismoLejano, "2.0"))
        })
        val vm = SismoViewModel(repo)
        val estado = vm.estado.value
        assertTrue(estado is SismoState.Success)
        estado as SismoState.Success
        assertEquals(1, estado.sismosCercanos.size)
        assertEquals(3, estado.total)
    }

    @Test
    fun `sismos refrescando solo en recarga manual y no en polling`() {
        var gate: CompletableDeferred<Unit>? = null
        val repo = SismoRepository(object : SismoApi {
            override suspend fun getSismos(): List<Sismo> {
                gate?.await()
                return listOf(sismo(sismoCercano))
            }
        })
        val vm = SismoViewModel(repo)
        assertTrue(vm.estado.value is SismoState.Success)
        assertEquals(false, vm.refrescando.value)

        // recarga estilo polling: no debe mostrar el spinner
        gate = CompletableDeferred()
        vm.cargarSismos()
        assertEquals(false, vm.refrescando.value)
        assertTrue(vm.estado.value is SismoState.Success)
        gate.complete(Unit)
        assertEquals(false, vm.refrescando.value)

        // pull manual
        gate = CompletableDeferred()
        vm.cargarSismos(manual = true)
        assertEquals(true, vm.refrescando.value)
        assertTrue(vm.estado.value is SismoState.Success)
        gate.complete(Unit)
        assertEquals(false, vm.refrescando.value)
    }

    @Test
    fun `sismos reintento desde Error no marca refrescando`() {
        var falla = true
        val repo = SismoRepository(object : SismoApi {
            override suspend fun getSismos(): List<Sismo> {
                if (falla) throw RuntimeException("boom")
                return emptyList()
            }
        })
        val vm = SismoViewModel(repo)
        assertTrue(vm.estado.value is SismoState.Error)
        falla = false
        vm.cargarSismos(manual = true)
        assertEquals(false, vm.refrescando.value)
        assertTrue(vm.estado.value is SismoState.Success)
    }

    private fun respuestaClima(dias: Int = 7) = ClimaResponse(
        current = ClimaActual(
            temperatura = 20.5, humedad = 50, codigoClima = 0, velocidadViento = 10.0,
            sensacionTermica = 19.0, precipitacion = 0.0, presion = 1015.0, direccionViento = 180,
            tiempo = "2026-11-28T12:00", uv = 7.2, esDia = 1
        ),
        timezone = "America/Santiago",
        diario = Diario(
            fechas = List(dias) { LocalDate.of(2026, 11, 28).plusDays(it.toLong()).toString() },
            codigos = List(dias) { 3 },
            maximas = List(dias) { 28.0 },
            minimas = List(dias) { 12.0 },
            probLluvia = List(dias) { 10 },
            uvMax = List(dias) { 8.0 }
        )
    )

    private fun repoClima(respuesta: () -> ClimaResponse) = ClimaRepository(object : ClimaApi {
        override suspend fun getClimaChillan(
            lat: Double, lng: Double, current: String, daily: String,
            dias: Int, timezone: String, language: String
        ): ClimaResponse = respuesta()
    })

    @Test
    fun `clima queda en Success con pronostico`() {
        val vm = ClimaViewModel(repoClima { respuestaClima() })
        val estado = vm.estado.value
        assertTrue(estado is ClimaState.Success)
        assertEquals(7, (estado as ClimaState.Success).clima.pronostico.size)
    }

    @Test
    fun `clima refrescando solo en recarga manual y no en polling`() {
        var gate: CompletableDeferred<Unit>? = null
        val repo = ClimaRepository(object : ClimaApi {
            override suspend fun getClimaChillan(
                lat: Double, lng: Double, current: String, daily: String,
                dias: Int, timezone: String, language: String
            ): ClimaResponse {
                gate?.await()
                return respuestaClima()
            }
        })
        val vm = ClimaViewModel(repo)
        assertTrue(vm.estado.value is ClimaState.Success)
        assertEquals(false, vm.refrescando.value)

        // recarga estilo polling: no debe mostrar el spinner
        gate = CompletableDeferred()
        vm.cargarClima()
        assertEquals(false, vm.refrescando.value)
        assertTrue(vm.estado.value is ClimaState.Success)
        gate.complete(Unit)

        // pull manual
        gate = CompletableDeferred()
        vm.cargarClima(manual = true)
        assertEquals(true, vm.refrescando.value)
        assertTrue(vm.estado.value is ClimaState.Success)
        gate.complete(Unit)
        assertEquals(false, vm.refrescando.value)
    }

    @Test
    fun `clima reintento desde Error no marca refrescando`() {
        var falla = true
        val vm = ClimaViewModel(repoClima {
            if (falla) throw RuntimeException("boom")
            respuestaClima()
        })
        assertTrue(vm.estado.value is ClimaState.Error)
        falla = false
        vm.cargarClima(manual = true)
        assertEquals(false, vm.refrescando.value)
        assertTrue(vm.estado.value is ClimaState.Success)
    }

    @Test
    fun `sismos polling que falla desde Success conserva el Success`() {
        var falla = false
        val repo = SismoRepository(object : SismoApi {
            override suspend fun getSismos(): List<Sismo> {
                if (falla) throw RuntimeException("boom")
                return listOf(sismo(sismoCercano))
            }
        })
        val vm = SismoViewModel(repo)
        assertTrue(vm.estado.value is SismoState.Success)
        falla = true
        vm.cargarSismos(polling = true)
        assertTrue(vm.estado.value is SismoState.Success)
        assertEquals(false, vm.refrescando.value)
    }

    @Test
    fun `sismos polling desde Error nunca pasa por Loading`() {
        var falla = true
        val repo = SismoRepository(object : SismoApi {
            override suspend fun getSismos(): List<Sismo> {
                if (falla) throw RuntimeException("boom")
                return listOf(sismo(sismoCercano))
            }
        })
        val vm = SismoViewModel(repo)
        val vistos = mutableListOf<SismoState>()
        val job = kotlinx.coroutines.CoroutineScope(UnconfinedTestDispatcher())
            .launch { vm.estado.toList(vistos) }
        vm.cargarSismos(polling = true)
        assertTrue(vm.estado.value is SismoState.Error)
        falla = false
        vm.cargarSismos(polling = true)
        assertTrue(vm.estado.value is SismoState.Success)
        job.cancel()
        assertTrue(vistos.none { it is SismoState.Loading })
    }

    @Test
    fun `clima polling que falla desde Success conserva el Success`() {
        var falla = false
        val vm = ClimaViewModel(repoClima {
            if (falla) throw RuntimeException("boom")
            respuestaClima()
        })
        assertTrue(vm.estado.value is ClimaState.Success)
        falla = true
        vm.cargarClima(polling = true)
        assertTrue(vm.estado.value is ClimaState.Success)
    }

    @Test
    fun `clima polling desde Error nunca pasa por Loading`() {
        var falla = true
        val vm = ClimaViewModel(repoClima {
            if (falla) throw RuntimeException("boom")
            respuestaClima()
        })
        val vistos = mutableListOf<ClimaState>()
        val job = kotlinx.coroutines.CoroutineScope(UnconfinedTestDispatcher())
            .launch { vm.estado.toList(vistos) }
        vm.cargarClima(polling = true)
        assertTrue(vm.estado.value is ClimaState.Error)
        falla = false
        vm.cargarClima(polling = true)
        assertTrue(vm.estado.value is ClimaState.Success)
        job.cancel()
        assertTrue(vistos.none { it is ClimaState.Loading })
    }

    @Test
    fun `etiquetaDia usa Hoy para hoy y abreviatura para el resto`() {
        val hoy = LocalDate.of(2026, 11, 28)
        assertEquals("Hoy", etiquetaDia(hoy, hoy, "Hoy"))
        assertEquals("Dom", etiquetaDia(hoy.plusDays(1), hoy, "Hoy"))
        assertEquals("Lun", etiquetaDia(hoy.plusDays(2), hoy, "Hoy"))
    }

    @Test
    fun `capitalizarPalabras deja cada palabra con mayuscula inicial`() {
        assertEquals("Farmacia Cruz Verde", capitalizarPalabras("FARMACIA CRUZ VERDE"))
    }
}