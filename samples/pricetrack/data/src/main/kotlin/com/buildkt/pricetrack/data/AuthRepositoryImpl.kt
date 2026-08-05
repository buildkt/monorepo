package com.buildkt.pricetrack.data

import com.buildkt.pricetrack.data.local.SessionManager
import com.buildkt.pricetrack.data.remote.AuthRemoteDataSource
import com.buildkt.pricetrack.domain.Session
import com.buildkt.pricetrack.domain.repository.AuthRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class AuthRepositoryImpl @Inject constructor(
    private val authRemoteDataSource: AuthRemoteDataSource,
    private val sessionManager: SessionManager
) : AuthRepository {

    override val session: Flow<Session?> = sessionManager.session

    override suspend fun login(email: String, password: String): Result<Session> = runCatching {
        val response = authRemoteDataSource.login(email, password)
        val session = Session(
            accessToken = response.accessToken,
            refreshToken = response.refreshToken,
            userId = response.user?.id ?: ""
        )
        sessionManager.saveSession(session)
        session
    }

    override suspend fun signUp(email: String, password: String): Result<Session> = runCatching {
        val response = authRemoteDataSource.signUp(email, password)
        val session = Session(
            accessToken = response.accessToken,
            refreshToken = response.refreshToken,
            userId = response.user?.id ?: ""
        )
        sessionManager.saveSession(session)
        session
    }

    override suspend fun logout() {
        sessionManager.clearSession()
    }
}
