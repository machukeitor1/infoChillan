package cl.machukeitor.datoschillan.ui

import android.graphics.Color
import android.text.Html
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import cl.machukeitor.datoschillan.databinding.ItemParameterBinding
import cl.machukeitor.datoschillan.model.Parameter

class ParameterAdapter(private val parametros: List<Parameter>) :
    RecyclerView.Adapter<ParameterAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: ItemParameterBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemParameterBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val param = parametros[position]
        val row = param.tableRow

        holder.binding.apply {
            tvNombreParametro.text = param.name
            tvFecha.text = param.datetime

            if (row != null) {
                val valor = row.value?.let { "%.1f".format(it) } ?: "--"
                val unidad = Html.fromHtml(row.unit, Html.FROM_HTML_MODE_COMPACT)
                tvValor.text = "$valor $unidad"
                tvEstado.text = row.status.replaceFirstChar { it.uppercase() }

                try {
                    val color = Color.parseColor(row.color)
                    viewIndicador.setBackgroundColor(color)
                    tvEstado.setTextColor(color)
                } catch (e: IllegalArgumentException) {
                    viewIndicador.setBackgroundColor(Color.GRAY)
                }

                row.icap?.let {
                    tvIcap.text = "ICAP: $it"
                } ?: run {
                    tvIcap.text = ""
                }
            } else {
                tvValor.text = "--"
                tvEstado.text = "Sin datos"
                tvIcap.text = ""
            }
        }
    }

    override fun getItemCount() = parametros.size
}
