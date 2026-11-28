package cl.machukeitor.datoschillan.data.repository

import cl.machukeitor.datoschillan.api.IndicadoresApi
import cl.machukeitor.datoschillan.model.Indicadores

class IndicadoresRepository(private val api: IndicadoresApi) {

    suspend fun obtener(): Indicadores {
        val r = api.obtener()
        val indicadores = Indicadores(r.uf?.valor, r.dolar?.valor, r.utm?.valor)
        check(indicadores.uf != null || indicadores.dolar != null || indicadores.utm != null) {
            "mindicador.cl no entregó ningún indicador"
        }
        return indicadores
    }
}
