package com.buildkt.pricetrack.data

import com.buildkt.pricetrack.data.local.SessionManager
import com.buildkt.pricetrack.data.remote.auth.AuthRemoteDataSource
import com.buildkt.pricetrack.data.remote.auth.dto.AuthErrorResponseDto
import com.buildkt.pricetrack.data.remote.auth.dto.AuthResponseDto.Companion.toSession
import com.buildkt.pricetrack.domain.Session
import com.buildkt.pricetrack.domain.repository.AuthRepository
import io.ktor.client.call.body
import io.ktor.client.plugins.ResponseException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.onEach
import javax.inject.Inject

class AuthRepositoryImpl @Inject constructor(
    private val authRemoteDataSource: AuthRemoteDataSource,
    private val sessionManager: SessionManager
) : AuthRepository {

    override val session: Flow<Session?> = sessionManager
        .session
        .onEach { session ->
            if (session?.expiresAt?.let { expiresAt -> expiresAt <= currentTimeSeconds() } == true) {
                refreshSession()
            }
        }

    override suspend fun login(email: String, password: String): Session {
        return try {
            val response = authRemoteDataSource.login(email, password)
            val session = response.toSession()

            sessionManager.saveSession(session)

            session
        } catch (e: ResponseException) {
            val errorBody = try {
                e.response.body<AuthErrorResponseDto>()
            } catch (serializationException: Exception) {
                null
            }
            throw Exception(errorBody?.msg ?: e.message)
        }
    }

    override suspend fun logout() {
        sessionManager.clearSession()
    }

    override suspend fun refreshSession() {
        val session = sessionManager.getSession() ?: error(message = "No session available")

        runCatching { authRemoteDataSource.refreshToken(refreshToken = session.refreshToken).toSession() }
            .onSuccess { session -> sessionManager.saveSession(session) }
            .onFailure { sessionManager.clearSession() }
    }

    override suspend fun signUp(email: String, password: String): Result<Session> = runCatching {
        try {
            val response = authRemoteDataSource.signUp(email, password)
            val session = response.toSession()

            sessionManager.saveSession(session)

            session
        } catch (e: ResponseException) {
            val errorBody = try {
                e.response.body<AuthErrorResponseDto>()
            } catch (ignored: Exception) {
                null
            }
            throw Exception(errorBody?.msg ?: e.message)
        }
    }

    private fun currentTimeSeconds(): Long = System.currentTimeMillis() / 1000
}
