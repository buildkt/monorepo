package com.buildkt.pricetrack.data

import com.buildkt.coroutines.IoDispatcher
import com.buildkt.pricetrack.api.SessionDto
import com.buildkt.pricetrack.data.local.PriceTrackDatabase
import com.buildkt.pricetrack.data.local.SessionManager
import com.buildkt.pricetrack.data.mapper.runDataCatching
import com.buildkt.pricetrack.data.remote.AuthRemoteDataSource
import com.buildkt.pricetrack.data.remote.toSession
import com.buildkt.pricetrack.domain.Session
import com.buildkt.pricetrack.domain.repository.AuthRepository
import javax.inject.Inject
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

class AuthRepositoryImpl @Inject constructor(
    private val authRemoteDataSource: AuthRemoteDataSource,
    private val sessionManager: SessionManager,
    private val database: PriceTrackDatabase,
    @param:IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : AuthRepository {

    private val refreshMutex = Mutex()

    override val session: Flow<Session?> = sessionManager
        .session
        .onEach { session ->
            if (session != null && session.isExpired()) {
                refreshSession()
            }
        }
        .distinctUntilChanged()

    override val isBiometricEnabled: Flow<Boolean> = sessionManager.isBiometricEnabled

    override suspend fun login(email: String, password: String): Session = withContext(ioDispatcher) {
        runDataCatching {
            startSession(authRemoteDataSource.login(email, password))
        }
    }

    override suspend fun logout(): Unit = withContext(ioDispatcher) {
        runDataCatching {
            val session = sessionManager.getSession()
            sessionManager.clearSession()
            database.clearAllTables()
            // Best effort: offline, the refresh token just expires on its own. Clearing the session already left the
            // screen that asked, which must not cancel the call.
            if (session != null) {
                withContext(NonCancellable) { runCatching { authRemoteDataSource.logOut(session.refreshToken) } }
            }
        }
    }

    override suspend fun refreshSession(): Unit = withContext(ioDispatcher) {
        runDataCatching {
            refreshMutex.withLock {
                val session = sessionManager.getSession() ?: return@runDataCatching
                if (!session.isExpired()) return@runDataCatching

                runCatching { authRemoteDataSource.refreshToken(refreshToken = session.refreshToken).toSession() }
                    .onSuccess { sessionManager.saveSession(it) }
                    .onFailure { sessionManager.clearSession() }
            }
        }
    }

    override suspend fun signUp(email: String, password: String): Unit = withContext(ioDispatcher) {
        runDataCatching { authRemoteDataSource.signUp(email, password) }
    }

    override suspend fun verifyEmail(token: String): Session = withContext(ioDispatcher) {
        runDataCatching { startSession(authRemoteDataSource.verifyEmail(token)) }
    }

    override suspend fun resendVerification(email: String): Unit = withContext(ioDispatcher) {
        runDataCatching { authRemoteDataSource.resendVerification(email) }
    }

    override suspend fun requestPasswordReset(email: String): Unit = withContext(ioDispatcher) {
        runDataCatching { authRemoteDataSource.requestPasswordReset(email) }
    }

    override suspend fun resetPassword(token: String, newPassword: String): Unit = withContext(ioDispatcher) {
        runDataCatching {
            authRemoteDataSource.resetPassword(token, newPassword)
            // The server ended every session, this device's included
            if (sessionManager.getSession() != null) sessionManager.clearSession()
        }
    }

    override suspend fun signInWithGoogle(idToken: String, nonce: String): Session = withContext(ioDispatcher) {
        runDataCatching { startSession(authRemoteDataSource.signInWithGoogle(idToken, nonce)) }
    }

    /** Replaces whatever the previous user left on the device with the new session. */
    private suspend fun startSession(response: SessionDto): Session {
        val session = response.toSession()
        database.clearAllTables()
        sessionManager.saveSession(session)
        return session
    }

    override suspend fun setBiometricEnabled(enabled: Boolean) {
        sessionManager.setBiometricEnabled(enabled)
    }
}
