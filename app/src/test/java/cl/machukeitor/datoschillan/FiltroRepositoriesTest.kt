package cl.machukeitor.datoschillan

import cl.machukeitor.datoschillan.api.FarmaciaApi
import cl.machukeitor.datoschillan.api.SincaApi
import cl.machukeitor.datoschillan.api.SismoApi
import cl.machukeitor.datoschillan.data.repository.FarmaciaRepository
import cl.machukeitor.datoschillan.data.repository.SincaRepository
import cl.machukeitor.datoschillan.data.repository.SismoRepository
import cl.machukeitor.datoschillan.model.Farmacia
import cl.machukeitor.datoschillan.model.Sismo
import cl.machukeitor.datoschillan.model.Station
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FiltroRepositoriesTest {

    // ── Fábricas de datos de prueba ──────────────────────────────────────────

    private fun sismo(
        ref: String,
        magnitud: String,
        fecha: String = "2026-04-16 08:47:40"
    ) = Sismo(fecha, "71", magnitud, ref, "2026-04-16 08:50:00")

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

    private fun farmacia(comuna: String) = Farmacia(
        fecha = "2026-04-16",
        localId = "1",
        fkRegion = "16",
        fkComuna = "1",
        fkLocalidad = "1",
        localNombre = "FARMACIA TEST",
        comunaNombre = comuna,
        localidadNombre = comuna,
        localDireccion = "AV. TEST 123",
        horaApertura = "09:00:00",
        horaCierre = "23:59:00",
        localTelefono = "1234567",
        localLat = "-36.6",
        localLng = "-72.1",
        funcionamientoDia = "Hoy"
    )

    // ── Stubs de las APIs ────────────────────────────────────────────────────

    private fun sismoRepositoryCon(vararg sismos: Sismo) = SismoRepository(
        object : SismoApi {
            override suspend fun getSismos(): List<Sismo> = sismos.toList()
        }
    )

    private fun sincaRepositoryCon(vararg estaciones: Station) = SincaRepository(
        object : SincaApi {
            override suspend fun getEstaciones(): List<Station> = estaciones.toList()
        }
    )

    private fun farmaciaRepositoryCon(vararg farmacias: Farmacia) = FarmaciaRepository(
        object : FarmaciaApi {
            override suspend fun getLocalesTurnos(): List<Farmacia> = farmacias.toList()
        }
    )

    // ── Sismos ───────────────────────────────────────────────────────────────

    @Test
    fun `filtrarCercanos conserva solo sismos a menos de 100 km y ordena por magnitud`() {
        val repo = sismoRepositoryCon(
            sismo("5 km al S de Chillán", "2.5"),
            sismo("61 km al O de Mina La Escondida", "4.0"),
            sismo("20 km al O de Concepción", "3.8"),
            sismo("3 km al N de San Carlos", "2.1")
        )

        val todos = listOf(
            sismo("5 km al S de Chillán", "2.5"),
            sismo("61 km al O de Mina La Escondida", "4.0"),
            sismo("20 km al E de Concepción", "3.8"),  // epicentro a ~68 km de Chillán
            sismo("20 km al O de Concepción", "4.2"),  // epicentro a ~108 km: queda fuera
            sismo("3 km al N de San Carlos", "2.1")
        )

        val cercanos = repo.filtrarCercanos(todos, 100)

        assertEquals(3, cercanos.size)
        assertEquals("3.8", cercanos[0].magnitud)
        assertEquals("2.5", cercanos[1].magnitud)
        assertEquals("2.1", cercanos[2].magnitud)
    }

    @Test
    fun `obtenerSismosCercanos reporta el total de sismos de la api`() = runBlocking {
        val repo = sismoRepositoryCon(
            sismo("5 km al S de Chillán", "2.5"),
            sismo("61 km al O de Mina La Escondida", "4.0")
        )

        val resultado = repo.obtenerSismosCercanos(100)

        assertEquals(2, resultado.total)
        assertEquals(1, resultado.cercanos.size)
    }

    // ── Estaciones SINCA ─────────────────────────────────────────────────────

    @Test
    fun `filtrarEstacionesChillan conserva solo INIA o PUREN en Chillan`() {
        val repo = sincaRepositoryCon(
            station("INIA CHILLÁN", "Chillán"),
            station("PUREN CHILLAN", "Chillán"),
            station("OTRA ESTACIÓN", "Chillán"),
            station("INIA QUILAMAPU", "Rengo")
        )

        val filtradas = repo.filtrarEstacionesChillan(
            listOf(
                station("INIA CHILLÁN", "Chillán"),
                station("PUREN CHILLAN", "Chillán"),
                station("OTRA ESTACIÓN", "Chillán"),
                station("INIA QUILAMAPU", "Rengo")
            )
        )

        assertEquals(2, filtradas.size)
        assertEquals("INIA CHILLÁN", filtradas[0].nombre)
        assertEquals("PUREN CHILLAN", filtradas[1].nombre)
    }

    @Test
    fun `filtrarEstacionesChillan normaliza tildes en la comuna`() {
        val repo = sincaRepositoryCon()
        val filtradas = repo.filtrarEstacionesChillan(
            listOf(station("INIA CHILLÁN", "Chillán"))
        )
        assertEquals(1, filtradas.size)
    }

    // ── Farmacias ────────────────────────────────────────────────────────────

    @Test
    fun `filtrarChillan conserva solo farmacias de Chillan y Chillan Viejo`() {
        val repo = farmaciaRepositoryCon()
        val filtradas = repo.filtrarChillan(
            listOf(
                farmacia("Chillán"),
                farmacia("Chillán Viejo"),
                farmacia("Bulnes"),
                farmacia("Concepción")
            )
        )

        assertEquals(2, filtradas.size)
        assertEquals("Chillán", filtradas[0].comunaNombre)
        assertEquals("Chillán Viejo", filtradas[1].comunaNombre)
    }

    @Test
    fun `filtrarChillan devuelve lista vacia si no hay farmacias de la zona`() {
        val repo = farmaciaRepositoryCon()
        assertTrue(repo.filtrarChillan(listOf(farmacia("Concepción"))).isEmpty())
    }
}
