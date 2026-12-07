package com.chronosmed.app.features.auth.data.repository

import com.chronosmed.app.core.database.dao.DoctorDao
import com.chronosmed.app.core.database.dao.PatientPlanDao
import com.chronosmed.app.core.database.dao.TrackingDao
import com.chronosmed.app.core.network.util.safeApiCall
import com.chronosmed.app.core.session.domain.model.UserRole
import com.chronosmed.app.core.session.domain.model.UserSession
import com.chronosmed.app.core.session.domain.repository.SessionManager
import com.chronosmed.app.features.auth.data.remote.api.AuthApiService
import com.chronosmed.app.features.auth.data.remote.dto.AuthResponseDto
import com.chronosmed.app.features.auth.data.remote.dto.DeviceTokenRequestDto
import com.chronosmed.app.features.auth.data.remote.dto.LoginRequestDto
import com.chronosmed.app.features.auth.data.remote.dto.RegisterRequestDto
import com.chronosmed.app.features.auth.domain.repository.AuthRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.serialization.json.Json

@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val authApiService: AuthApiService,
    private val sessionManager: SessionManager,
    private val doctorDao: DoctorDao,
    private val patientPlanDao: PatientPlanDao,
    private val trackingDao: TrackingDao,
    private val json: Json
) : AuthRepository {

    override fun observeSession(): Flow<UserSession?> = sessionManager.sessionFlow

    override suspend fun login(email: String, password: String): Result<UserSession> {
        return safeApiCall(json) {
            authApiService.login(LoginRequestDto(email = email, password = password))
        }.mapCatching { dto ->
            val session = dto.toDomainSession()
            clearLocalClinicalCache()
            sessionManager.saveSession(session)
            session
        }
    }

    override suspend fun register(
        fullName: String,
        email: String,
        password: String,
        role: UserRole
    ): Result<UserSession> {
        return safeApiCall(json) {
            authApiService.register(
                RegisterRequestDto(
                    fullName = fullName,
                    email = email,
                    password = password,
                    role = role.name
                )
            )
        }.mapCatching { dto ->
            val session = dto.toDomainSession()
            clearLocalClinicalCache()
            sessionManager.saveSession(session)
            session
        }
    }

    override suspend fun logout(fcmToken: String?): Result<Unit> {
        if (!fcmToken.isNullOrBlank()) {
            runCatching {
                safeApiCall(json) {
                    authApiService.unregisterDevice(DeviceTokenRequestDto(fcmToken = fcmToken))
                }
            }
        }
        clearLocalClinicalCache()
        sessionManager.clearSession()
        return Result.success(Unit)
    }

    private suspend fun clearLocalClinicalCache() {
        runCatching {
            doctorDao.clearAllPatients()
            doctorDao.clearAllMeasurements()
            doctorDao.clearAllRecipes()
            patientPlanDao.clearPatientPlan()
            trackingDao.clearMeasurements()
            trackingDao.clearMedicationLogs()
        }
    }

    override suspend fun registerDeviceToken(fcmToken: String): Result<Unit> {
        if (fcmToken.isBlank()) {
            return Result.failure(IllegalArgumentException("Token FCM vacío."))
        }
        return safeApiCall(json) {
            authApiService.registerDevice(DeviceTokenRequestDto(fcmToken = fcmToken))
        }
    }

    private fun AuthResponseDto.toDomainSession(): UserSession {
        val parsedRole = UserRole.fromRaw(user.role)
            ?: throw IllegalStateException("Rol de usuario no reconocido: ${user.role}")
        return UserSession(
            userId = user.id,
            fullName = user.fullName,
            email = user.email,
            role = parsedRole,
            accessToken = token
        )
    }
}
