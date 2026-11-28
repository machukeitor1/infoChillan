package cl.machukeitor.datoschillan.di

import cl.machukeitor.datoschillan.api.ClimaService
import cl.machukeitor.datoschillan.api.FarmaciaService
import cl.machukeitor.datoschillan.api.FeriadoService
import cl.machukeitor.datoschillan.api.IndicadoresService
import cl.machukeitor.datoschillan.api.SincaService
import cl.machukeitor.datoschillan.api.SismoService
import cl.machukeitor.datoschillan.data.repository.ClimaRepository
import cl.machukeitor.datoschillan.data.repository.FarmaciaRepository
import cl.machukeitor.datoschillan.data.repository.FeriadoRepository
import cl.machukeitor.datoschillan.data.repository.IndicadoresRepository
import cl.machukeitor.datoschillan.data.repository.SincaRepository
import cl.machukeitor.datoschillan.data.repository.SismoRepository

object ServiceLocator {

    val sincaRepository: SincaRepository by lazy { SincaRepository(SincaService.api) }
    val farmaciaRepository: FarmaciaRepository by lazy { FarmaciaRepository(FarmaciaService.api) }
    val sismoRepository: SismoRepository by lazy { SismoRepository(SismoService.api) }
    val climaRepository: ClimaRepository by lazy { ClimaRepository(ClimaService.api) }
    val feriadoRepository: FeriadoRepository by lazy { FeriadoRepository(FeriadoService.api) }
    val indicadoresRepository: IndicadoresRepository by lazy { IndicadoresRepository(IndicadoresService.api) }
}
