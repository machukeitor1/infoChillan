package cl.machukeitor.datoschillan.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import cl.machukeitor.datoschillan.R
import cl.machukeitor.datoschillan.SismoNotificationManager
import cl.machukeitor.datoschillan.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private lateinit var fragmentCalidadAire: Fragment
    private lateinit var fragmentFarmacias: Fragment
    private lateinit var fragmentSismos: Fragment
    private lateinit var fragmentClima: Fragment
    private lateinit var fragmentActivo: Fragment

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)

        // Inicializar sistema de notificaciones de sismos
        SismoNotificationManager.inicializar(this)

        // Solicitar permiso de notificaciones (Android 13+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                    PERMISSION_REQUEST_CODE
                )
            }
        }

        // Tras rotar la pantalla o recrear la actividad, el FragmentManager ya restauró
        // los fragments: hay que reutilizarlos en vez de crear instancias nuevas.
        val fm = supportFragmentManager
        fragmentCalidadAire = fm.findFragmentByTag(TAG_AIRE) ?: CalidadAireFragment()
        fragmentFarmacias   = fm.findFragmentByTag(TAG_FARMA) ?: FarmaciaFragment()
        fragmentSismos      = fm.findFragmentByTag(TAG_SISMOS) ?: SismoFragment()
        fragmentClima       = fm.findFragmentByTag(TAG_CLIMA) ?: ClimaFragment()

        if (savedInstanceState == null) {
            // Los fragments ocultos quedan en STARTED para que onPause() detenga su polling.
            fm.beginTransaction()
                .add(R.id.fragmentContainer, fragmentCalidadAire, TAG_AIRE)
                .add(R.id.fragmentContainer, fragmentFarmacias,  TAG_FARMA)
                .add(R.id.fragmentContainer, fragmentSismos,     TAG_SISMOS)
                .add(R.id.fragmentContainer, fragmentClima,      TAG_CLIMA)
                .hide(fragmentFarmacias).setMaxLifecycle(fragmentFarmacias, Lifecycle.State.STARTED)
                .hide(fragmentSismos).setMaxLifecycle(fragmentSismos, Lifecycle.State.STARTED)
                .hide(fragmentClima).setMaxLifecycle(fragmentClima, Lifecycle.State.STARTED)
                .commit()
            fragmentActivo = fragmentCalidadAire
        } else {
            fragmentActivo = listOf(fragmentCalidadAire, fragmentFarmacias, fragmentSismos, fragmentClima)
                .firstOrNull { !it.isHidden } ?: fragmentCalidadAire
        }

        binding.bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_calidad_aire -> { mostrarFragment(fragmentCalidadAire); true }
                R.id.nav_farmacias    -> { mostrarFragment(fragmentFarmacias); true }
                R.id.nav_sismos       -> { mostrarFragment(fragmentSismos); true }
                R.id.nav_clima        -> { mostrarFragment(fragmentClima); true }
                else -> false
            }.also { if (it) binding.toolbar.subtitle = subtitulo(item.itemId) }
        }

        // La BottomNavigationView restaura sola la pestaña seleccionada; solo fijamos la inicial.
        if (savedInstanceState == null) {
            binding.bottomNav.selectedItemId = R.id.nav_calidad_aire
        }
        binding.toolbar.subtitle = subtitulo(binding.bottomNav.selectedItemId)
    }

    private fun subtitulo(itemId: Int): String = when (itemId) {
        R.id.nav_farmacias -> "Farmacias de Turno · MINSAL"
        R.id.nav_sismos    -> "Sismos detectados · GAEL"
        R.id.nav_clima     -> "Clima en Chillán · Open-Meteo"
        else               -> "Calidad del Aire · SINCA"
    }

    private fun mostrarFragment(destino: Fragment) {
        if (destino === fragmentActivo) return
        supportFragmentManager.beginTransaction()
            .hide(fragmentActivo)
            .setMaxLifecycle(fragmentActivo, Lifecycle.State.STARTED)
            .show(destino)
            .setMaxLifecycle(destino, Lifecycle.State.RESUMED)
            .commit()
        fragmentActivo = destino
    }

    companion object {
        private const val PERMISSION_REQUEST_CODE = 1001
        private const val TAG_AIRE = "AIRE"
        private const val TAG_FARMA = "FARMA"
        private const val TAG_SISMOS = "SISMOS"
        private const val TAG_CLIMA = "CLIMA"
    }
}
