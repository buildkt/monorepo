package com.buildkt.pricetrack.domain.repository

import com.buildkt.pricetrack.domain.Session
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    val session: Flow<Session?>
    suspend fun login(email: String, password: String): Result<Session>
    suspend fun signUp(email: String, password: String): Result<Session>
    suspend fun logout()
}
