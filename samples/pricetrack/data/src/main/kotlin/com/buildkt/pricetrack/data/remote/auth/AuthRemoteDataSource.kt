package com.buildkt.pricetrack.data.remote.auth

import com.buildkt.pricetrack.data.remote.auth.dto.AuthRequestDto
import com.buildkt.pricetrack.data.remote.auth.dto.AuthResponseDto
import com.buildkt.pricetrack.domain.Session
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import javax.inject.Inject
import kotlin.collections.mapOf

interface AuthRemoteDataSource {

    suspend fun login(email: String, password: String): AuthResponseDto

    suspend fun refreshToken(refreshToken: String): AuthResponseDto
    suspend fun signUp(email: String, password: String): AuthResponseDto
}

class KtorAuthRemoteDataSource @Inject constructor(
    private val httpClient: HttpClient
) : AuthRemoteDataSource {

    override suspend fun login(email: String, password: String): AuthResponseDto {
        val request = httpClient.post(urlString = "auth/v1/token?grant_type=password") {
            setBody(body = AuthRequestDto(email, password))
        }

        return request.body()
    }

    override suspend fun refreshToken(refreshToken: String): AuthResponseDto {
        val request = httpClient.post(urlString = "auth/v1/token") {
            parameter("grant_type", "refresh_token")
            setBody(body = mapOf("refresh_token" to refreshToken))
        }

        return request.body()
    }

    override suspend fun signUp(email: String, password: String): AuthResponseDto {
        val request = httpClient.post(urlString = "auth/v1/signup") {
            setBody(body = AuthRequestDto(email, password))
        }

        return request.body()
    }
}
