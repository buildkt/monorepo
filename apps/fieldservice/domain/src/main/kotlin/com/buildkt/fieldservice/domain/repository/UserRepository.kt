package com.buildkt.fieldservice.domain.repository

import com.buildkt.fieldservice.domain.Profile
import kotlinx.coroutines.flow.Flow

interface UserRepository {
    fun observeCurrentProfile(): Flow<Profile?>
    suspend fun login(email: String, password: String): Result<Unit>
    suspend fun logout(): Result<Unit>
}
