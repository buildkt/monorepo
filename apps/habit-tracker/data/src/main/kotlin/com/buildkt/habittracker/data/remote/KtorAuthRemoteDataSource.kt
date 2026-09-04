package com.buildkt.habittracker.data.remote

import com.buildkt.habittracker.data.remote.dto.AuthRequestDto
import com.buildkt.habittracker.data.remote.dto.AuthResponseDto
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import javax.inject.Inject

class KtorAuthRemoteDataSource @Inject constructor(
    private val httpClient: HttpClient
) : AuthRemoteDataSource {

    override suspend fun login(email: String, password: String): AuthResponseDto =
        httpClient.post("auth/v1/token?grant_type=password") {
            setBody(AuthRequestDto(email, password))
        }.body()

    override suspend fun signUp(email: String, password: String): AuthResponseDto =
        httpClient.post("auth/v1/signup") {
            setBody(AuthRequestDto(email, password))
        }.body()
}
