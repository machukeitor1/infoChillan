package cl.machukeitor.datoschillan.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.google.gson.Gson
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "sismos_data")

data class SismoGuardado(
    val fecha: String,
    val magnitud: Double
)

class SismoStore(private val context: Context) {

    private val gson = Gson()

    val sismosGuardados: Flow<List<SismoGuardado>> = context.dataStore.data.map { prefs ->
        val json = prefs[KEY_SISMOS]
        if (json.isNullOrEmpty()) {
            emptyList()
        } else {
            runCatching {
                gson.fromJson(json, Array<SismoGuardado>::class.java).toList()
            }.getOrDefault(emptyList())
        }
    }

    suspend fun guardar(sismos: List<SismoGuardado>) {
        context.dataStore.edit { prefs ->
            prefs[KEY_SISMOS] = gson.toJson(sismos)
        }
    }

    companion object {
        private val KEY_SISMOS = stringPreferencesKey("sismos_cercanos")
    }
}
