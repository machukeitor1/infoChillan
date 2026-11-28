package cl.machukeitor.datoschillan.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import cl.machukeitor.datoschillan.databinding.ItemStationBinding
import cl.machukeitor.datoschillan.model.Station

class StationAdapter(private var estaciones: List<Station>) :
    RecyclerView.Adapter<StationAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: ItemStationBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemStationBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val estacion = estaciones[position]

        holder.binding.apply {
            tvNombreEstacion.text = estacion.nombre
            tvComuna.text = "${estacion.comuna} · ${estacion.region}"
            tvEmpresa.text = estacion.empresa
            tvRed.text = estacion.red ?: estacion.calificacion

            val paramAdapter = ParameterAdapter(estacion.realtime)
            rvParametros.apply {
                layoutManager = LinearLayoutManager(
                    root.context, LinearLayoutManager.HORIZONTAL, false
                )
                adapter = paramAdapter
                isNestedScrollingEnabled = false
            }
        }
    }

    override fun getItemCount() = estaciones.size

    fun actualizar(nuevas: List<Station>) {
        estaciones = nuevas
        notifyDataSetChanged()
    }
}
