package com.buildkt.fieldservice.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.buildkt.fieldservice.domain.Session
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.sessionDataStore: DataStore<Preferences> by preferencesDataStore(name = "fieldservice_session_prefs")

@Singleton
class SessionManager @Inject constructor(@ApplicationContext private val context: Context) {
    private val accessTokenKey = stringPreferencesKey("access_token")
    private val refreshTokenKey = stringPreferencesKey("refresh_token")
    private val userIdKey = stringPreferencesKey("user_id")
    private val userEmailKey = stringPreferencesKey("user_email")
    private val expiresAtKey = longPreferencesKey("expires_at")

    val session: Flow<Session?> = context.sessionDataStore.data.map { prefs ->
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

    suspend fun saveSession(session: Session) {
        context.sessionDataStore.edit { prefs ->
            prefs[accessTokenKey] = session.accessToken
            prefs[refreshTokenKey] = session.refreshToken
            prefs[userIdKey] = session.userId
            session.expiresAt?.let { prefs[expiresAtKey] = it }
            session.email?.let { prefs[userEmailKey] = it }
        }
    }

    suspend fun clearSession() {
        context.sessionDataStore.edit { it.clear() }
    }

    suspend fun getSession() = session.first()
}
