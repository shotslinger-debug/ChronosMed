package com.chronosmed.app.core.session.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import com.chronosmed.app.core.session.domain.model.UserRole
import com.chronosmed.app.core.session.domain.model.UserSession
import com.chronosmed.app.core.session.domain.repository.SessionManager
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

@Singleton
class DataStoreSessionManagerImpl @Inject constructor(
    private val dataStore: DataStore<Preferences>
) : SessionManager {

    override val sessionFlow: Flow<UserSession?> = dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { prefs ->
            val userId = prefs[KEY_USER_ID]?.takeIf { it.isNotBlank() } ?: return@map null
            val token = prefs[KEY_ACCESS_TOKEN]?.takeIf { it.isNotBlank() } ?: return@map null
            val role = UserRole.fromRaw(prefs[KEY_ROLE]) ?: return@map null
            UserSession(
                userId = userId,
                fullName = prefs[KEY_FULL_NAME].orEmpty(),
                email = prefs[KEY_EMAIL].orEmpty(),
                role = role,
                accessToken = token
            )
        }

    override suspend fun getAccessToken(): String? =
        sessionFlow.first()?.accessToken

    override suspend fun saveSession(session: UserSession) {
        dataStore.edit { prefs ->
            prefs[KEY_USER_ID] = session.userId
            prefs[KEY_FULL_NAME] = session.fullName
            prefs[KEY_EMAIL] = session.email
            prefs[KEY_ROLE] = session.role.name
            prefs[KEY_ACCESS_TOKEN] = session.accessToken
        }
    }

    override suspend fun clearSession() {
        dataStore.edit { prefs ->
            prefs.remove(KEY_USER_ID)
            prefs.remove(KEY_FULL_NAME)
            prefs.remove(KEY_EMAIL)
            prefs.remove(KEY_ROLE)
            prefs.remove(KEY_ACCESS_TOKEN)
        }
    }

    private companion object {
        val KEY_USER_ID = stringPreferencesKey("session_user_id")
        val KEY_FULL_NAME = stringPreferencesKey("session_full_name")
        val KEY_EMAIL = stringPreferencesKey("session_email")
        val KEY_ROLE = stringPreferencesKey("session_role")
        val KEY_ACCESS_TOKEN = stringPreferencesKey("session_access_token")
    }
}
