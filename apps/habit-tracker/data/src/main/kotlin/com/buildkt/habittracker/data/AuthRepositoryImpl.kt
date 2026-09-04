package com.buildkt.habittracker.data

import com.buildkt.habittracker.data.local.SessionManager
import com.buildkt.habittracker.data.remote.AuthRemoteDataSource
import com.buildkt.habittracker.data.remote.dto.AuthResponseDto
import com.buildkt.habittracker.domain.Session
import com.buildkt.habittracker.domain.repository.AuthRepository
import javax.inject.Inject
import javax.inject.Singleton

import com.buildkt.habittracker.data.mapper.runDataCatching

@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val authRemoteDataSource: AuthRemoteDataSource,
    private val sessionManager: SessionManager
) : AuthRepository {

    override suspend fun login(email: String, password: String): Session = runDataCatching {
        val response = authRemoteDataSource.login(email, password)
        val session = response.toSession()
        sessionManager.saveSession(session)
        session
    }

    override suspend fun signUp(email: String, password: String): Session = runDataCatching {
        val response = authRemoteDataSource.signUp(email, password)
        val session = response.toSession()
        sessionManager.saveSession(session)
        session
    }

    override suspend fun logout() = runDataCatching {
        sessionManager.clearSession()
    }

    private fun AuthResponseDto.toSession() = Session(
        accessToken = accessToken,
        refreshToken = refreshToken,
        userId = user?.id ?: "",
        email = user?.email,
        expiresAt = expiresAt
    )
}
