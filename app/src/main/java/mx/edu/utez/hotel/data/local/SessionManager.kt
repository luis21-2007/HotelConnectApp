package mx.edu.utez.hotel.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "hotel_session_prefs")

data class SesionUsuario(
    val idUsuario: Int,
    val nombre: String,
    val rol: String
)

class SessionManager(private val context: Context) {

    companion object {
        private val KEY_USER_ID = intPreferencesKey("user_id")
        private val KEY_USER_NAME = stringPreferencesKey("user_name")
        private val KEY_USER_ROLE = stringPreferencesKey("user_role")
    }

    val sesionActiva: Flow<SesionUsuario?> = context.dataStore.data.map { prefs ->
        val id = prefs[KEY_USER_ID] ?: -1
        val nombre = prefs[KEY_USER_NAME] ?: ""
        val rol = prefs[KEY_USER_ROLE] ?: ""
        if (id != -1 && rol.isNotEmpty()) {
            SesionUsuario(idUsuario = id, nombre = nombre, rol = rol)
        } else {
            null
        }
    }

    suspend fun guardarSesion(idUsuario: Int, nombre: String, rol: String) {
        context.dataStore.edit { prefs ->
            prefs[KEY_USER_ID] = idUsuario
            prefs[KEY_USER_NAME] = nombre
            prefs[KEY_USER_ROLE] = rol
        }
    }

    suspend fun cerrarSesion() {
        context.dataStore.edit { prefs ->
            prefs.clear()
        }
    }
}