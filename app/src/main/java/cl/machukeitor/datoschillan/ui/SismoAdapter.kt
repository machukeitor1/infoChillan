package cl.machukeitor.datoschillan.ui

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import cl.machukeitor.datoschillan.databinding.ItemSismoBinding
import cl.machukeitor.datoschillan.domain.SismoDomain
import cl.machukeitor.datoschillan.model.Sismo

class SismoAdapter(private var sismos: List<Sismo>) :
    RecyclerView.Adapter<SismoAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: ItemSismoBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemSismoBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val sismo = sismos[position]
        holder.binding.apply {

            // Magnitud (grande, rojo/naranja según intensidad)
            val mag = sismo.magnitud.toDoubleOrNull() ?: 0.0
            tvMagnitud.text = String.format("%.1f", mag)
            val colorMag = when {
                mag >= 4.0 -> Color.parseColor("#d32f2f") // Rojo oscuro
                mag >= 3.5 -> Color.parseColor("#f57c00") // Naranja
                mag >= 3.0 -> Color.parseColor("#fbc02d") // Amarillo
                else -> Color.parseColor("#388e3c")       // Verde
            }
            tvMagnitud.setTextColor(colorMag)
            viewIndicador.setBackgroundColor(colorMag)

            // Ubicación y distancia REAL desde Chillán (Haversine) - usando dominio
            val lugar = SismoDomain.extraerLugar(sismo.refGeografica)
            val distReal = SismoDomain.calcularDistanciaReal(sismo.refGeografica)
            val distanciaTexto = if (distReal != null) {
                String.format("%.1f km de Chillán", distReal)
            } else {
                "Ubicación: $lugar"
            }
            tvUbicacion.text = lugar
            tvProfundidad.text = distanciaTexto // Reutilizamos este campo para mostrar distancia

            // Fecha
            tvFecha.text = sismo.fecha

            // Descripción completa con cálculo real - usando dominio
            tvDescripcion.text = SismoDomain.descripcion(sismo)
        }
    }

    override fun getItemCount() = sismos.size

    fun actualizar(nuevos: List<Sismo>) {
        sismos = nuevos
        notifyDataSetChanged()
    }
}
