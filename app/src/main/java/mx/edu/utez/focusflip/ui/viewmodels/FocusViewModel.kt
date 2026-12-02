package mx.edu.utez.focusflip.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import mx.edu.utez.focusflip.data.local.UserPreferencesRepository
import mx.edu.utez.focusflip.data.local.UserSessionPrefs
import mx.edu.utez.focusflip.data.local.entity.FocusSessionEntity
import mx.edu.utez.focusflip.data.remote.RetrofitClient
import mx.edu.utez.focusflip.data.repository.FocusRepository
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private val DEFAULT_SUBJECTS = listOf(
    "Desarrollo de Apps Móviles",
    "Estructura de Datos",
    "Ética Profesional",
    "Inglés IV",
    "Base de Datos en la Nube"
)

data class FocusUiState(
    val selectedSubject: String = DEFAULT_SUBJECTS.first(),
    val subjects: List<String> = DEFAULT_SUBJECTS,
    val elapsedSeconds: Int = 0,
    val isTimerRunning: Boolean = false,
    val lastMeasuredMinutes: Int = 1
) {
    val formattedTimer: String
        get() = "%02d:%02d".format(elapsedSeconds / 60, elapsedSeconds % 60)
}

@OptIn(ExperimentalCoroutinesApi::class)
class FocusViewModel(
    private val focusRepository: FocusRepository,
    private val preferencesRepository: UserPreferencesRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(FocusUiState())
    val uiState: StateFlow<FocusUiState> = _uiState.asStateFlow()

    val userPrefs: StateFlow<UserSessionPrefs> = preferencesRepository.userPrefsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserSessionPrefs())

    val sessions: StateFlow<List<FocusSessionEntity>> = preferencesRepository.userPrefsFlow
        .flatMapLatest { prefs ->
            if (prefs.isLoggedIn && prefs.matricula.isNotBlank()) {
                focusRepository.observeSessionsForUser(prefs.matricula)
            } else {
                flowOf(emptyList())
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val totalMinutesFlow: StateFlow<Int> = sessions
        .map { list -> list.sumOf { it.duracionMinutos } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val todayMinutesFlow: StateFlow<Int> = sessions
        .map { list ->
            list.filter { it.fecha.contains("Hoy", ignoreCase = true) }
                .sumOf { it.duracionMinutos }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val streakDaysFlow: StateFlow<Int> = sessions
        .map { list -> list.map { it.fecha }.distinct().size }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    init {
        viewModelScope.launch {
            preferencesRepository.userPrefsFlow.collect { prefs ->
                val allSubjects = (DEFAULT_SUBJECTS + prefs.customSubjects)
                    .distinctBy { it.lowercase() }
                _uiState.update { it.copy(subjects = allSubjects) }
                RetrofitClient.updateBaseUrl(prefs.oracleBaseUrl)
                if (prefs.isLoggedIn && prefs.matricula.isNotBlank()) {
                    focusRepository.refreshFromBackend(prefs.matricula)
                }
            }
        }
    }

    fun selectSubject(subject: String) {
        _uiState.update { it.copy(selectedSubject = subject) }
    }

    fun addSubject(subject: String) {
        val clean = subject.trim()
        if (clean.isBlank()) return
        viewModelScope.launch {
            preferencesRepository.addCustomSubject(clean)
            _uiState.update { state ->
                val existing = state.subjects.find { it.equals(clean, ignoreCase = true) }
                val updatedList = if (existing == null) state.subjects + clean else state.subjects
                state.copy(
                    subjects = updatedList,
                    selectedSubject = existing ?: clean
                )
            }
        }
    }

    fun startFocusTimer() {
        _uiState.update { it.copy(isTimerRunning = true) }
    }

    fun tickOneSecond() {
        _uiState.update {
            if (it.isTimerRunning) it.copy(elapsedSeconds = it.elapsedSeconds + 1) else it
        }
    }

    fun pauseFocusTimer() {
        _uiState.update {
            it.copy(
                isTimerRunning = false,
                lastMeasuredMinutes = ((it.elapsedSeconds + 59) / 60).coerceAtLeast(1)
            )
        }
    }

    fun finishFocusTimerAndPrepareCreate() {
        _uiState.update {
            it.copy(
                isTimerRunning = false,
                lastMeasuredMinutes = ((it.elapsedSeconds + 59) / 60).coerceAtLeast(1)
            )
        }
    }

    fun createSession(
        asignatura: String,
        duracionMinutos: Int,
        notas: String,
        currentLux: Float,
        onComplete: () -> Unit
    ) {
        viewModelScope.launch {
            val formatter = DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.forLanguageTag("es-MX"))
            val todayStr = "Hoy • ${LocalDate.now().format(formatter)}"
            val matricula = userPrefs.value.matricula
            if (matricula.isNotBlank()) {
                focusRepository.createSession(
                    userMatricula = matricula,
                    asignatura = asignatura,
                    duracionMinutos = duracionMinutos,
                    notas = notas,
                    fecha = todayStr,
                    promedioLux = currentLux,
                    sensorModo = "Modo Enfoque"
                )
            }
            _uiState.update { it.copy(elapsedSeconds = 0) }
            onComplete()
        }
    }

    fun updateSessionNotes(session: FocusSessionEntity, notas: String) {
        viewModelScope.launch {
            focusRepository.updateSession(
                sessionId = session.id,
                asignatura = session.asignatura,
                duracionMinutos = session.duracionMinutos,
                notas = notas
            )
        }
    }

    fun deleteSession(sessionId: Int) {
        viewModelScope.launch {
            focusRepository.deleteSession(sessionId)
        }
    }

    fun updateDailyGoal(goalMinutes: Int) {
        viewModelScope.launch {
            val matricula = userPrefs.value.matricula
            if (matricula.isNotBlank()) {
                focusRepository.updateDailyGoal(matricula, goalMinutes)
            }
        }
    }
}
