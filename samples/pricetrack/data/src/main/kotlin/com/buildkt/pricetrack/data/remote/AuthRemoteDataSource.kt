package com.buildkt.pricetrack.data.remote

import com.buildkt.pricetrack.api.ApiRoutes
import com.buildkt.pricetrack.api.CredentialsDto
import com.buildkt.pricetrack.api.RefreshTokenDto
import com.buildkt.pricetrack.api.SessionDto
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import javax.inject.Inject

interface AuthRemoteDataSource {

    suspend fun login(email: String, password: String): SessionDto

    suspend fun refreshToken(refreshToken: String): SessionDto

    suspend fun signUp(email: String, password: String): SessionDto
}

class KtorAuthRemoteDataSource @Inject constructor(private val httpClient: HttpClient) : AuthRemoteDataSource {

    override suspend fun login(email: String, password: String): SessionDto =
        httpClient.post(ApiRoutes.Auth.LOG_IN) { setBody(CredentialsDto(email, password)) }.body()

    override suspend fun refreshToken(refreshToken: String): SessionDto =
        httpClient.post(ApiRoutes.Auth.REFRESH) { setBody(RefreshTokenDto(refreshToken)) }.body()

    override suspend fun signUp(email: String, password: String): SessionDto =
        httpClient.post(ApiRoutes.Auth.SIGN_UP) { setBody(CredentialsDto(email, password)) }.body()
}
