package com.chronosmed.app.core.hardware.biometric.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import com.chronosmed.app.core.hardware.biometric.domain.repository.BiometricPreferencesRepository
import com.chronosmed.app.core.hardware.biometric.domain.repository.BiometricUnlockState
import com.chronosmed.app.core.session.domain.model.UserRole
import com.chronosmed.app.core.session.domain.model.UserSession
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

@Singleton
class DataStoreBiometricPreferencesImpl @Inject constructor(
    private val dataStore: DataStore<Preferences>
) : BiometricPreferencesRepository {

    override val biometricStateFlow: Flow<BiometricUnlockState> = dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { prefs ->
            val enabled = prefs[KEY_BIO_ENABLED] ?: false
            val token = prefs[KEY_BIO_TOKEN]?.takeIf { it.isNotBlank() }
            val userId = prefs[KEY_BIO_USER_ID]?.takeIf { it.isNotBlank() }
            val role = UserRole.fromRaw(prefs[KEY_BIO_ROLE])
            BiometricUnlockState(
                isEnabled = enabled,
                savedEmail = prefs[KEY_BIO_EMAIL]?.takeIf { it.isNotBlank() },
                hasSavedSession = enabled && token != null && userId != null && role != null
            )
        }

    override suspend fun enableBiometric(session: UserSession) {
        dataStore.edit { prefs ->
            prefs[KEY_BIO_ENABLED] = true
            prefs[KEY_BIO_USER_ID] = session.userId
            prefs[KEY_BIO_FULL_NAME] = session.fullName
            prefs[KEY_BIO_EMAIL] = session.email
            prefs[KEY_BIO_ROLE] = session.role.name
            prefs[KEY_BIO_TOKEN] = session.accessToken
        }
    }

    override suspend fun disableBiometric() {
        dataStore.edit { prefs ->
            prefs[KEY_BIO_ENABLED] = false
            prefs.remove(KEY_BIO_USER_ID)
            prefs.remove(KEY_BIO_FULL_NAME)
            prefs.remove(KEY_BIO_EMAIL)
            prefs.remove(KEY_BIO_ROLE)
            prefs.remove(KEY_BIO_TOKEN)
        }
    }

    override suspend fun getSavedBiometricSession(): UserSession? {
        val prefs = dataStore.data.first()
        if (prefs[KEY_BIO_ENABLED] != true) return null
        val userId = prefs[KEY_BIO_USER_ID]?.takeIf { it.isNotBlank() } ?: return null
        val token = prefs[KEY_BIO_TOKEN]?.takeIf { it.isNotBlank() } ?: return null
        val role = UserRole.fromRaw(prefs[KEY_BIO_ROLE]) ?: return null
        return UserSession(
            userId = userId,
            fullName = prefs[KEY_BIO_FULL_NAME].orEmpty(),
            email = prefs[KEY_BIO_EMAIL].orEmpty(),
            role = role,
            accessToken = token
        )
    }

    private companion object {
        val KEY_BIO_ENABLED = booleanPreferencesKey("biometric_login_enabled")
        val KEY_BIO_USER_ID = stringPreferencesKey("biometric_user_id")
        val KEY_BIO_FULL_NAME = stringPreferencesKey("biometric_full_name")
        val KEY_BIO_EMAIL = stringPreferencesKey("biometric_email")
        val KEY_BIO_ROLE = stringPreferencesKey("biometric_role")
        val KEY_BIO_TOKEN = stringPreferencesKey("biometric_access_token")
    }
}
