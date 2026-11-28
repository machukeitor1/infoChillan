package cl.machukeitor.datoschillan.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import cl.machukeitor.datoschillan.databinding.FragmentCalidadAireBinding
import cl.machukeitor.datoschillan.di.ViewModelFactory
import cl.machukeitor.datoschillan.viewmodel.CalidadAireViewModel
import cl.machukeitor.datoschillan.viewmodel.CalidadAireState

class CalidadAireFragment : Fragment() {

    private var _binding: FragmentCalidadAireBinding? = null
    private val binding get() = _binding!!
    private val viewModel: CalidadAireViewModel by viewModels { ViewModelFactory() }
    private lateinit var adapter: StationAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCalidadAireBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = StationAdapter(emptyList())
        binding.rvEstaciones.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = this@CalidadAireFragment.adapter
        }

        binding.swipeRefresh.setOnRefreshListener { viewModel.cargarEstaciones() }
        binding.btnReintentar.setOnClickListener { viewModel.cargarEstaciones() }

        viewModel.uiState.observe(viewLifecycleOwner) { estado ->
            binding.swipeRefresh.isRefreshing = false
            when (estado) {
                is CalidadAireState.Loading -> {
                    binding.progressBar.visibility = View.VISIBLE
                    binding.layoutError.visibility = View.GONE
                    binding.rvEstaciones.visibility = View.GONE
                }
                is CalidadAireState.Success -> {
                    binding.progressBar.visibility = View.GONE
                    binding.layoutError.visibility = View.GONE
                    binding.rvEstaciones.visibility = View.VISIBLE
                    binding.tvConteo.text = "${estado.stations.size} estación(es)"
                    adapter.actualizar(estado.stations)
                }
                is CalidadAireState.Error -> {
                    binding.progressBar.visibility = View.GONE
                    binding.layoutError.visibility = View.VISIBLE
                    binding.rvEstaciones.visibility = View.GONE
                    binding.tvError.text = estado.message
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
