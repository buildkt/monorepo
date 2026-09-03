package com.buildkt.pricetrack.data

import com.buildkt.coroutines.IoDispatcher
import com.buildkt.pricetrack.data.local.PriceTrackDatabase
import com.buildkt.pricetrack.data.local.SessionManager
import com.buildkt.pricetrack.data.mapper.runDataCatching
import com.buildkt.pricetrack.data.remote.AuthRemoteDataSource
import com.buildkt.pricetrack.data.remote.AuthResponseDto.Companion.toSession
import com.buildkt.pricetrack.domain.Session
import com.buildkt.pricetrack.domain.repository.AuthRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import javax.inject.Inject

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
            val response = authRemoteDataSource.login(email, password)
            val session = response.toSession()

            database.clearAllTables()
            sessionManager.saveSession(session)

            session
        }
    }

    override suspend fun logout(): Unit = withContext(ioDispatcher) {
        runDataCatching {
            sessionManager.clearSession()
            database.clearAllTables()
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

    override suspend fun signUp(email: String, password: String): Session = withContext(ioDispatcher) {
        runDataCatching {
            val response = authRemoteDataSource.signUp(email, password)
            val session = response.toSession()

            database.clearAllTables()
            sessionManager.saveSession(session)

            session
        }
    }

    override suspend fun setBiometricEnabled(enabled: Boolean) {
        sessionManager.setBiometricEnabled(enabled)
    }
}
