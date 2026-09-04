package com.buildkt.habittracker.domain.repository

import com.buildkt.habittracker.domain.Session

interface AuthRepository {
    suspend fun login(email: String, password: String): Session
    suspend fun signUp(email: String, password: String): Session
    suspend fun logout()
}
