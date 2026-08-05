package com.buildkt.pricetrack.data.remote

import com.buildkt.pricetrack.data.remote.dto.AuthRequestDto
import com.buildkt.pricetrack.data.remote.dto.AuthResponseDto
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import javax.inject.Inject

interface AuthRemoteDataSource {
    suspend fun signUp(email: String, password: String): AuthResponseDto
    suspend fun login(email: String, password: String): AuthResponseDto
}

class AuthRemoteDataSourceImpl @Inject constructor(
    private val httpClient: HttpClient
) : AuthRemoteDataSource {

    override suspend fun signUp(email: String, password: String): AuthResponseDto {
        return httpClient.post("auth/v1/signup") {
            setBody(AuthRequestDto(email, password))
        }.body()
    }

    override suspend fun login(email: String, password: String): AuthResponseDto {
        return httpClient.post("auth/v1/token?grant_type=password") {
            setBody(AuthRequestDto(email, password))
        }.body()
    }
}
