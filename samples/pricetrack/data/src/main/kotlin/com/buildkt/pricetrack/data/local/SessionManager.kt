package com.buildkt.pricetrack.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.buildkt.pricetrack.domain.Session
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.sessionDataStore: DataStore<Preferences> by preferencesDataStore(name = "session_prefs")

@Singleton
open class SessionManager @Inject constructor(@ApplicationContext private val context: Context) {
    private val accessTokenKey = stringPreferencesKey("access_token")

    private val expiresAtKey = longPreferencesKey("expires_at")

    private val userIdKey = stringPreferencesKey("user_id")

    private val userEmailKey = stringPreferencesKey("user_email")

    private val lastUserIdKey = stringPreferencesKey("last_user_id")

    private val isSessionExpiredKey = booleanPreferencesKey("is_session_expired")

    private val refreshTokenKey = stringPreferencesKey("refresh_token")

    private val isBiometricEnabledKey = booleanPreferencesKey("is_biometric_enabled")

    open val isBiometricEnabled: Flow<Boolean>
        get() = context
            .sessionDataStore
            .data
            .map { prefs -> prefs[isBiometricEnabledKey] ?: false }
            .distinctUntilChanged()

    /** The server ended the last session; the user didn't sign out. Until the next sign-in. */
    open val isSessionExpired: Flow<Boolean>
        get() = context
            .sessionDataStore
            .data
            .map { prefs -> prefs[isSessionExpiredKey] ?: false }
            .distinctUntilChanged()

    open val session: Flow<Session?>
        get() = context.sessionDataStore.data.map { prefs ->
            val accessToken = prefs[accessTokenKey]
            val refreshToken = prefs[refreshTokenKey]
            val userId = prefs[userIdKey]
            val expiresAt = prefs[expiresAtKey]
            val userEmail = prefs[userEmailKey]

            if (accessToken != null && refreshToken != null && userId != null) {
                Session(accessToken, refreshToken, userId, userEmail, expiresAt)
            } else {
                null
            }
        }

    open suspend fun saveSession(session: Session) {
        context.sessionDataStore.edit { prefs ->
            prefs[accessTokenKey] = session.accessToken
            prefs[refreshTokenKey] = session.refreshToken
            prefs[userIdKey] = session.userId
            prefs.remove(isSessionExpiredKey)

            session.expiresAt?.let { prefs[expiresAtKey] = it }
            session.email?.let { prefs[userEmailKey] = it }
        }
    }

    /** Signs out. The user's local data stays, for them only: see [getLocalDataUserId]. */
    open suspend fun clearSession() {
        context.sessionDataStore.edit { prefs -> prefs.removeSession() }
    }

    /** The server ended the session: like [clearSession], and [isSessionExpired] says so. */
    open suspend fun expireSession() {
        context.sessionDataStore.edit { prefs ->
            prefs.removeSession()
            prefs[isSessionExpiredKey] = true
        }
    }

    private fun MutablePreferences.removeSession() {
        this[userIdKey]?.let { this[lastUserIdKey] = it }
        remove(accessTokenKey)
        remove(refreshTokenKey)
        remove(userIdKey)
        remove(expiresAtKey)
        remove(userEmailKey)
    }

    suspend fun getSession() = session.first()

    /** Whose data is in the local database: the signed-in user's or, signed out, the last one's. */
    open suspend fun getLocalDataUserId(): String? {
        val prefs = context.sessionDataStore.data.first()
        return prefs[userIdKey] ?: prefs[lastUserIdKey]
    }

    suspend fun setBiometricEnabled(enabled: Boolean) {
        context.sessionDataStore.edit { prefs ->
            prefs[isBiometricEnabledKey] = enabled
        }
    }
}
