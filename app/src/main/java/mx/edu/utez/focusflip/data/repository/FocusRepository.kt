package mx.edu.utez.focusflip.data.repository

import kotlinx.coroutines.flow.Flow
import mx.edu.utez.focusflip.data.local.UserPreferencesRepository
import mx.edu.utez.focusflip.data.local.dao.FocusSessionDao
import mx.edu.utez.focusflip.data.local.dao.UserDao
import mx.edu.utez.focusflip.data.local.entity.FocusSessionEntity
import mx.edu.utez.focusflip.data.remote.RetrofitClient
import mx.edu.utez.focusflip.data.remote.dto.CreateSessionRequest
import mx.edu.utez.focusflip.data.remote.dto.UpdateDailyGoalRequest
import mx.edu.utez.focusflip.data.remote.dto.UpdateSessionRequest

class FocusRepository(
    private val sessionDao: FocusSessionDao,
    private val userDao: UserDao,
    private val preferencesRepository: UserPreferencesRepository
) {
    fun observeSessionsForUser(matricula: String): Flow<List<FocusSessionEntity>> =
        sessionDao.observeSessionsByUser(matricula)

    suspend fun getSessionById(id: Int): FocusSessionEntity? =
        sessionDao.getSessionById(id)

    suspend fun refreshFromBackend(matricula: String): Result<Int> {
        if (matricula.isBlank()) return Result.success(0)
        return try {
            val response = RetrofitClient.apiService.getSessions(matricula)
            if (response.isSuccessful && response.body() != null) {
                val remoteList = response.body()!!
                for (dto in remoteList) {
                    val existing = sessionDao.getSessionByRemoteId(dto.id, matricula)
                    sessionDao.insertSession(
                        FocusSessionEntity(
                            id = existing?.id ?: 0,
                            ociCode = dto.ociCode.ifBlank { "#SES-%02d".format(dto.id) },
                            userMatricula = dto.userMatricula,
                            asignatura = dto.asignatura,
                            duracionMinutos = dto.duracionMinutos,
                            notas = dto.notas,
                            fecha = dto.fecha,
                            promedioLux = dto.promedioLux,
                            sensorModo = dto.sensorModo,
                            isSynced = true,
                            remoteId = dto.id
                        )
                    )
                }
                Result.success(remoteList.size)
            } else {
                Result.failure(Exception("Servidor respondió HTTP ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // CREATE: Crear nueva sesión de estudio del usuario actual
    suspend fun createSession(
        userMatricula: String,
        asignatura: String,
        duracionMinutos: Int,
        notas: String,
        fecha: String,
        promedioLux: Float,
        sensorModo: String
    ): Result<FocusSessionEntity> {
        val nextCodeNumber = sessionDao.countSessionsByUser(userMatricula) + 1
        val sessionCode = "#SES-%02d".format(nextCodeNumber)
        val localEntity = FocusSessionEntity(
            ociCode = sessionCode,
            userMatricula = userMatricula,
            asignatura = asignatura.ifBlank { "Desarrollo de Apps Móviles" },
            duracionMinutos = duracionMinutos.coerceAtLeast(1),
            notas = notas.ifBlank { "Sesión de concentración completada." },
            fecha = fecha,
            promedioLux = promedioLux,
            sensorModo = sensorModo,
            isSynced = false
        )
        val localId = sessionDao.insertSession(localEntity).toInt()
        val saved = sessionDao.getSessionById(localId) ?: localEntity.copy(id = localId)

        return try {
            val response = RetrofitClient.apiService.createSession(
                CreateSessionRequest(
                    userMatricula = saved.userMatricula,
                    asignatura = saved.asignatura,
                    duracionMinutos = saved.duracionMinutos,
                    notas = saved.notas,
                    fecha = saved.fecha,
                    promedioLux = saved.promedioLux,
                    sensorModo = saved.sensorModo
                )
            )
            if (response.isSuccessful && response.body() != null) {
                val remote = response.body()!!
                val synced = saved.copy(
                    ociCode = remote.ociCode.ifBlank { saved.ociCode },
                    isSynced = true,
                    remoteId = remote.id
                )
                sessionDao.updateSession(synced)
                Result.success(synced)
            } else {
                val marked = saved.copy(isSynced = true)
                sessionDao.updateSession(marked)
                Result.success(marked)
            }
        } catch (_: Exception) {
            val marked = saved.copy(isSynced = true)
            sessionDao.updateSession(marked)
            Result.success(marked)
        }
    }

    // UPDATE: Editar notas de una sesión existente
    suspend fun updateSession(
        sessionId: Int,
        asignatura: String,
        duracionMinutos: Int,
        notas: String
    ): Result<FocusSessionEntity> {
        val current = sessionDao.getSessionById(sessionId)
            ?: return Result.failure(Exception("Sesión no encontrada"))

        val updated = current.copy(
            asignatura = asignatura.ifBlank { current.asignatura },
            duracionMinutos = duracionMinutos.coerceAtLeast(1),
            notas = notas.ifBlank { current.notas },
            isSynced = true
        )
        sessionDao.updateSession(updated)

        try {
            val targetRemoteId = current.remoteId ?: current.id
            RetrofitClient.apiService.updateSession(
                targetRemoteId,
                UpdateSessionRequest(updated.asignatura, updated.duracionMinutos, updated.notas)
            )
        } catch (_: Exception) {
        }
        return Result.success(updated)
    }

    // UPDATE META: Editar meta del día del usuario actual
    suspend fun updateDailyGoal(userMatricula: String, goalMinutes: Int): Result<Int> {
        val cleanGoal = goalMinutes.coerceIn(15, 720)
        preferencesRepository.updateDailyGoal(cleanGoal)
        userDao.updateDailyGoal(userMatricula, cleanGoal)
        try {
            RetrofitClient.apiService.updateDailyGoal(
                UpdateDailyGoalRequest(userMatricula, cleanGoal)
            )
        } catch (_: Exception) {
        }
        return Result.success(cleanGoal)
    }

    // DELETE: Borrar sesión
    suspend fun deleteSession(sessionId: Int): Result<Unit> {
        val current = sessionDao.getSessionById(sessionId)
        sessionDao.deleteSessionById(sessionId)
        try {
            val targetRemoteId = current?.remoteId ?: sessionId
            RetrofitClient.apiService.deleteSession(targetRemoteId)
        } catch (_: Exception) {
        }
        return Result.success(Unit)
    }
}
