package com.buildkt.habittracker.data.remote

import com.buildkt.habittracker.data.remote.dto.AuthResponseDto

interface AuthRemoteDataSource {
    suspend fun login(email: String, password: String): AuthResponseDto
    suspend fun signUp(email: String, password: String): AuthResponseDto
}
