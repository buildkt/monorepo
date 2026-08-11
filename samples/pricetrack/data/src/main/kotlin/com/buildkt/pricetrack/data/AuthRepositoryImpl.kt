package com.buildkt.pricetrack.data

import com.buildkt.pricetrack.data.local.PriceTrackDatabase
import com.buildkt.pricetrack.data.local.SessionManager
import com.buildkt.pricetrack.data.remote.auth.AuthRemoteDataSource
import com.buildkt.pricetrack.data.remote.auth.dto.AuthErrorResponseDto
import com.buildkt.pricetrack.data.remote.auth.dto.AuthResponseDto.Companion.toSession
import com.buildkt.pricetrack.domain.Session
import com.buildkt.pricetrack.domain.repository.AuthRepository
import io.ktor.client.call.body
import io.ktor.client.plugins.ResponseException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject

class AuthRepositoryImpl @Inject constructor(
    private val authRemoteDataSource: AuthRemoteDataSource,
    private val sessionManager: SessionManager,
    private val database: PriceTrackDatabase,
) : AuthRepository {

    private val refreshMutex = Mutex()

    override val session: Flow<Session?> = sessionManager
        .session
        .onEach { session -> if (session != null && session.isExpired()) { refreshSession() } }
        .distinctUntilChanged()

    override suspend fun login(email: String, password: String): Session {
        return runAuthCatching {
            val response = authRemoteDataSource.login(email, password)
            val session = response.toSession()
            database.clearAllTables()
            sessionManager.saveSession(session)
            session
        }
    }

    override suspend fun logout() {
        sessionManager.clearSession()
        database.clearAllTables()
    }

    override suspend fun refreshSession() {
        refreshMutex.withLock {
            val session = sessionManager.getSession() ?: return
            if (!session.isExpired()) return

            runCatching { authRemoteDataSource.refreshToken(refreshToken = session.refreshToken).toSession() }
                .onSuccess { sessionManager.saveSession(it) }
                .onFailure { sessionManager.clearSession() }
        }
    }

    override suspend fun signUp(email: String, password: String): Result<Session> = runCatching {
        runAuthCatching {
            val response = authRemoteDataSource.signUp(email, password)
            val session = response.toSession()
            database.clearAllTables()
            sessionManager.saveSession(session)
            session
        }
    }

    private suspend fun <T> runAuthCatching(block: suspend () -> T): T {
        return try {
            block()
        } catch (e: ResponseException) {
            val errorBody = try {
                e.response.body<AuthErrorResponseDto>()
            } catch (_: Exception) {
                null
            }
            throw Exception(errorBody?.msg ?: e.message)
        }
    }

    private fun Session.isExpired(): Boolean {
        return expiresAt?.let { it <= currentTimeSeconds() } ?: false
    }

    private fun currentTimeSeconds(): Long = System.currentTimeMillis() / 1000
}
