package com.buildkt.electronics.domain.repository

import com.buildkt.electronics.domain.User
import kotlinx.coroutines.flow.Flow

interface UserRepository {

    fun observeCurrentUser(): Flow<User?>

    suspend fun getCurrentUser(): User?

    suspend fun isLoggedIn(): Boolean

    suspend fun login(email: String, password: String): Result<User>

    suspend fun register(name: String, email: String, password: String): Result<User>

    suspend fun logout()

    suspend fun updateProfile(user: User)
}
