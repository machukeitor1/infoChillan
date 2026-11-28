package cl.machukeitor.datoschillan.ui

import android.content.Intent
import android.net.Uri
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import cl.machukeitor.datoschillan.databinding.ItemFarmaciaBinding
import cl.machukeitor.datoschillan.model.Farmacia

class FarmaciaAdapter(private var farmacias: List<Farmacia>) :
    RecyclerView.Adapter<FarmaciaAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: ItemFarmaciaBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemFarmaciaBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val f = farmacias[position]
        holder.binding.apply {

            tvNombreFarmacia.text = f.localNombre
            tvComuna.text = "${f.comunaNombre.capitalizar()} · ${f.localidadNombre.capitalizar()}"
            tvDireccion.text = f.localDireccion.capitalizar()

            val apertura = f.horaApertura.take(5)   // "09:00"
            val cierre   = f.horaCierre.take(5)     // "23:59"
            tvHorario.text = "Horario: $apertura – $cierre  |  ${f.funcionamientoDia.capitalizar()}"

            // Teléfono: abrir marcador al tocar
            val tel = f.localTelefono.trim()
            if (tel.isNotEmpty()) {
                tvTelefono.text = "Tel: $tel"
                tvTelefono.setOnClickListener {
                    val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$tel"))
                    root.context.startActivity(intent)
                }
            } else {
                tvTelefono.text = "Sin teléfono"
            }

            // Mapa: abrir Google Maps al tocar
            val lat = f.localLat.toDoubleOrNull()
            val lng = f.localLng.toDoubleOrNull()
            if (lat != null && lng != null) {
                btnMapa.isEnabled = true
                btnMapa.setOnClickListener {
                    val uri = Uri.parse("geo:$lat,$lng?q=$lat,$lng(${f.localNombre})")
                    val intent = Intent(Intent.ACTION_VIEW, uri)
                    root.context.startActivity(intent)
                }
            } else {
                btnMapa.isEnabled = false
            }
        }
    }

    override fun getItemCount() = farmacias.size

    fun actualizar(nuevas: List<Farmacia>) {
        farmacias = nuevas
        notifyDataSetChanged()
    }

    private fun String.capitalizar(): String =
        lowercase().replaceFirstChar { it.uppercase() }
}
