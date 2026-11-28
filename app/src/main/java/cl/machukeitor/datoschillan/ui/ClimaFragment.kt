package cl.machukeitor.datoschillan.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import cl.machukeitor.datoschillan.databinding.FragmentClimaBinding
import cl.machukeitor.datoschillan.di.ViewModelFactory
import cl.machukeitor.datoschillan.viewmodel.ClimaState
import cl.machukeitor.datoschillan.viewmodel.ClimaViewModel

class ClimaFragment : Fragment() {

    private var _binding: FragmentClimaBinding? = null
    private val binding get() = _binding!!
    private val viewModel: ClimaViewModel by viewModels { ViewModelFactory() }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentClimaBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnReintentar.setOnClickListener {
            viewModel.cargarClima()
        }

        viewModel.state.observe(viewLifecycleOwner) { estado ->
            when (estado) {
                is ClimaState.Loading -> {
                    binding.progressBar.visibility = View.VISIBLE
                    binding.layoutClima.visibility = View.GONE
                    binding.layoutError.visibility = View.GONE
                }

                is ClimaState.Success -> {
                    val clima = estado.clima
                    binding.progressBar.visibility = View.GONE
                    binding.layoutClima.visibility = View.VISIBLE
                    binding.layoutError.visibility = View.GONE

                    // Emoji y descripción grande
                    binding.tvEmojiClima.text = clima.emoji
                    binding.tvDescripcion.text = "${clima.diaNoche} • ${clima.descripcion}"
                    binding.tvTemperatura.text = String.format("%.1f°C", clima.temperatura)

                    // Detalles
                    binding.tvHumedad.text = "💧 Humedad: ${clima.humedad}%"
                    binding.tvSensacionTermica.text = clima.sensacionTermica?.let {
                        "🌡️ Sensación: ${String.format("%.1f", it)}°C"
                    } ?: "🌡️ Sensación: --"
                    binding.tvPrecipitacion.text = clima.precipitacion?.let {
                        "🌧️ Precip: ${String.format("%.1f", it)} mm"
                    } ?: "🌧️ Precip: 0.0 mm"
                    binding.tvPresion.text = clima.presion?.let {
                        "🔽 Presión: ${String.format("%.0f", it)} hPa"
                    } ?: "🔽 Presión: --"
                    binding.tvDireccionViento.text = "🧭 Dir: ${clima.direccionVientoTexto}"
                    binding.tvViento.text = "💨 Viento: ${String.format("%.1f", clima.velocidadViento)} km/h"

                    // Recomendación
                    binding.tvRecomendacion.text = clima.recomendacion

                    // Hora de actualización
                    binding.tvHora.text = "Actualizado: ${clima.hora}"
                }

                is ClimaState.Error -> {
                    binding.progressBar.visibility = View.GONE
                    binding.layoutClima.visibility = View.GONE
                    binding.layoutError.visibility = View.VISIBLE
                    binding.tvError.text = estado.message
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.iniciarPolling()
    }

    override fun onPause() {
        super.onPause()
        viewModel.detenerPolling()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
