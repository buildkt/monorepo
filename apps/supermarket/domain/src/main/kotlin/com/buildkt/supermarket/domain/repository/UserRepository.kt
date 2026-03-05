package com.buildkt.supermarket.domain.repository

import com.buildkt.supermarket.domain.User
import kotlinx.coroutines.flow.Flow

interface UserRepository {
    fun getCurrentUser(): Flow<User?>
    suspend fun login(email: String, password: String): User
    suspend fun register(email: String, password: String, displayName: String): User
    suspend fun logout()
    suspend fun updateProfile(user: User)
}
