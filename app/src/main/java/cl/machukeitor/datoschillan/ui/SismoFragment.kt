package cl.machukeitor.datoschillan.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import cl.machukeitor.datoschillan.databinding.FragmentSismosBinding
import cl.machukeitor.datoschillan.di.ViewModelFactory
import cl.machukeitor.datoschillan.viewmodel.SismoState
import cl.machukeitor.datoschillan.viewmodel.SismoViewModel

class SismoFragment : Fragment() {

    private var _binding: FragmentSismosBinding? = null
    private val binding get() = _binding!!
    private val viewModel: SismoViewModel by viewModels { ViewModelFactory() }
    private lateinit var adapter: SismoAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSismosBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = SismoAdapter(emptyList())
        binding.rvSismos.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = this@SismoFragment.adapter
        }

        binding.swipeRefresh.setOnRefreshListener { viewModel.cargarSismos() }
        binding.btnReintentar.setOnClickListener { viewModel.cargarSismos() }

        viewModel.state.observe(viewLifecycleOwner) { estado ->
            binding.swipeRefresh.isRefreshing = false
            when (estado) {
                is SismoState.Loading -> {
                    binding.progressBar.visibility = View.VISIBLE
                    binding.layoutError.visibility = View.GONE
                    binding.rvSismos.visibility = View.GONE
                    binding.tvInfo.visibility = View.GONE
                }
                is SismoState.Success -> {
                    binding.progressBar.visibility = View.GONE
                    binding.layoutError.visibility = View.GONE
                    binding.rvSismos.visibility = View.VISIBLE
                    binding.tvInfo.visibility = View.VISIBLE

                    val texto = if (estado.sismosCercanos.isEmpty()) {
                        "0 sismos percibidos a <100km (Total: ${estado.total})"
                    } else {
                        "${estado.sismosCercanos.size} de ${estado.total} sismos a <100km de Chillán"
                    }
                    binding.tvInfo.text = texto
                    adapter.actualizar(estado.sismosCercanos)
                }
                is SismoState.Error -> {
                    binding.progressBar.visibility = View.GONE
                    binding.layoutError.visibility = View.VISIBLE
                    binding.rvSismos.visibility = View.GONE
                    binding.tvInfo.visibility = View.GONE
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
