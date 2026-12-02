package mx.edu.utez.focusflip.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "focusflip_auth_prefs_v2")

data class UserSessionPrefs(
    val matricula: String = "",
    val nombreCompleto: String = "",
    val correo: String = "",
    val isLoggedIn: Boolean = false,
    val dailyGoalMinutes: Int = 120,
    val oracleBaseUrl: String = "http://10.0.2.2:8080/",
    val customSubjects: List<String> = emptyList()
)

class UserPreferencesRepository(private val context: Context) {
    private object Keys {
        val MATRICULA = stringPreferencesKey("matricula")
        val NOMBRE_COMPLETO = stringPreferencesKey("nombre_completo")
        val CORREO = stringPreferencesKey("correo")
        val IS_LOGGED_IN = booleanPreferencesKey("is_logged_in")
        val DAILY_GOAL_MINUTES = intPreferencesKey("daily_goal_minutes")
        val ORACLE_BASE_URL = stringPreferencesKey("oracle_base_url")
        val CUSTOM_SUBJECTS = stringPreferencesKey("custom_subjects")
    }

    val userPrefsFlow: Flow<UserSessionPrefs> = context.dataStore.data.map { prefs ->
        val savedSubjects = prefs[Keys.CUSTOM_SUBJECTS]
            ?.split("\n")
            ?.map { it.trim() }
            ?.filter { it.isNotBlank() }
            ?: emptyList()
        UserSessionPrefs(
            matricula = prefs[Keys.MATRICULA] ?: "",
            nombreCompleto = prefs[Keys.NOMBRE_COMPLETO] ?: "",
            correo = prefs[Keys.CORREO] ?: "",
            isLoggedIn = prefs[Keys.IS_LOGGED_IN] ?: false,
            dailyGoalMinutes = prefs[Keys.DAILY_GOAL_MINUTES] ?: 120,
            oracleBaseUrl = prefs[Keys.ORACLE_BASE_URL] ?: "http://10.0.2.2:8080/",
            customSubjects = savedSubjects
        )
    }

    suspend fun saveSession(
        matricula: String,
        nombreCompleto: String,
        correo: String,
        dailyGoalMinutes: Int = 120
    ) {
        context.dataStore.edit { prefs ->
            prefs[Keys.MATRICULA] = matricula
            prefs[Keys.NOMBRE_COMPLETO] = nombreCompleto
            prefs[Keys.CORREO] = correo
            prefs[Keys.DAILY_GOAL_MINUTES] = dailyGoalMinutes
            prefs[Keys.IS_LOGGED_IN] = true
        }
    }

    suspend fun updateDailyGoal(minutes: Int) {
        context.dataStore.edit { prefs ->
            prefs[Keys.DAILY_GOAL_MINUTES] = minutes.coerceIn(15, 720)
        }
    }

    suspend fun addCustomSubject(subject: String) {
        val clean = subject.trim().replace("\n", " ")
        if (clean.isBlank()) return
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.CUSTOM_SUBJECTS]
                ?.split("\n")
                ?.map { it.trim() }
                ?.filter { it.isNotBlank() }
                ?: emptyList()
            if (current.none { it.equals(clean, ignoreCase = true) }) {
                prefs[Keys.CUSTOM_SUBJECTS] = (current + clean).joinToString("\n")
            }
        }
    }

    suspend fun clearSession() {
        context.dataStore.edit { prefs ->
            prefs[Keys.IS_LOGGED_IN] = false
        }
    }
}
