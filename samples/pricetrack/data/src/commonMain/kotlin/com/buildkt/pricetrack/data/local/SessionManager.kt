package com.buildkt.pricetrack.data.local

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.buildkt.pricetrack.domain.Session
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

/** Each platform has an `openSessionManager` that says where the session is kept and how its tokens are protected. */
open class SessionManager(private val dataStore: DataStore<Preferences>, private val tokenCipher: TokenCipher) :
    SessionStore {

    private val accessTokenKey = stringPreferencesKey("access_token")

    private val expiresAtKey = longPreferencesKey("expires_at")

    private val userIdKey = stringPreferencesKey("user_id")

    private val userEmailKey = stringPreferencesKey("user_email")

    private val refreshTokenKey = stringPreferencesKey("refresh_token")

    private val isBiometricEnabledKey = booleanPreferencesKey("is_biometric_enabled")

    open val isBiometricEnabled: Flow<Boolean>
        get() = dataStore
            .data
            .map { prefs -> prefs[isBiometricEnabledKey] ?: false }
            .distinctUntilChanged()

    /** The session, or `null` if nobody is signed in. Fails with [TokensUnavailableException] if it can't tell. */
    open val session: Flow<Session?>
        get() = dataStore.data.map { prefs ->
            val accessToken = prefs[accessTokenKey]
            val refreshToken = prefs[refreshTokenKey]
            val userId = prefs[userIdKey]
            val expiresAt = prefs[expiresAtKey]
            val userEmail = prefs[userEmailKey]

            if (accessToken != null && refreshToken != null && userId != null) {
                Session(
                    accessToken = tokenCipher.decrypt(accessToken),
                    refreshToken = tokenCipher.decrypt(refreshToken),
                    userId = userId,
                    email = userEmail,
                    expiresAt = expiresAt,
                )
            } else {
                null
            }
        }

    override suspend fun saveSession(session: Session) {
        val accessToken = tokenCipher.encrypt(session.accessToken)
        val refreshToken = tokenCipher.encrypt(session.refreshToken)
        dataStore.edit { prefs ->
            prefs[accessTokenKey] = accessToken
            prefs[refreshTokenKey] = refreshToken
            prefs[userIdKey] = session.userId

            session.expiresAt?.let { prefs[expiresAtKey] = it }
            session.email?.let { prefs[userEmailKey] = it }
        }
    }

    override suspend fun clearSession() {
        dataStore.edit { prefs ->
            prefs.remove(accessTokenKey)
            prefs.remove(refreshTokenKey)
            prefs.remove(userIdKey)
            prefs.remove(expiresAtKey)
            prefs.remove(userEmailKey)
        }
    }

    override suspend fun getSession() = session.first()

    suspend fun setBiometricEnabled(enabled: Boolean) {
        dataStore.edit { prefs ->
            prefs[isBiometricEnabledKey] = enabled
        }
    }
}
