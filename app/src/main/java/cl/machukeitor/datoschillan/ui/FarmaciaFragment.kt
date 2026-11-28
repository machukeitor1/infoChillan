package cl.machukeitor.datoschillan.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import cl.machukeitor.datoschillan.databinding.FragmentFarmaciasBinding
import cl.machukeitor.datoschillan.di.ViewModelFactory
import cl.machukeitor.datoschillan.viewmodel.FarmaciaState
import cl.machukeitor.datoschillan.viewmodel.FarmaciaViewModel

class FarmaciaFragment : Fragment() {

    private var _binding: FragmentFarmaciasBinding? = null
    private val binding get() = _binding!!
    private val viewModel: FarmaciaViewModel by viewModels { ViewModelFactory() }
    private lateinit var adapter: FarmaciaAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentFarmaciasBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = FarmaciaAdapter(emptyList())
        binding.rvFarmacias.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = this@FarmaciaFragment.adapter
        }

        binding.swipeRefresh.setOnRefreshListener { viewModel.cargarFarmacias() }
        binding.btnReintentar.setOnClickListener { viewModel.cargarFarmacias() }

        viewModel.state.observe(viewLifecycleOwner) { estado ->
            binding.swipeRefresh.isRefreshing = false
            when (estado) {
                is FarmaciaState.Loading -> {
                    binding.progressBar.visibility = View.VISIBLE
                    binding.layoutError.visibility = View.GONE
                    binding.rvFarmacias.visibility = View.GONE
                    binding.tvInfo.visibility = View.GONE
                }
                is FarmaciaState.Success -> {
                    binding.progressBar.visibility = View.GONE
                    binding.layoutError.visibility = View.GONE
                    binding.rvFarmacias.visibility = View.VISIBLE
                    binding.tvInfo.visibility = View.VISIBLE
                    binding.tvInfo.text =
                        "${estado.farmacias.size} farmacia(s) de turno hoy en Chillán"
                    adapter.actualizar(estado.farmacias)
                }
                is FarmaciaState.Error -> {
                    binding.progressBar.visibility = View.GONE
                    binding.layoutError.visibility = View.VISIBLE
                    binding.rvFarmacias.visibility = View.GONE
                    binding.tvInfo.visibility = View.GONE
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
