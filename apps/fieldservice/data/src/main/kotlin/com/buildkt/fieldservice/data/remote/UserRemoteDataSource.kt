package com.buildkt.fieldservice.data.remote

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import kotlinx.serialization.Serializable
import javax.inject.Inject

@Serializable
data class LoginResponse(
    val access_token: String,
    val refresh_token: String,
    val user: UserData
)

@Serializable
data class UserData(
    val id: String,
    val email: String?
)

interface UserRemoteDataSource {
    suspend fun getProfile(id: String): ProfileDto?
    suspend fun login(email: String, password: String): LoginResponse
}

class KtorUserRemoteDataSource @Inject constructor(
    private val httpClient: HttpClient
) : UserRemoteDataSource {

    override suspend fun getProfile(id: String): ProfileDto? {
        val results: List<ProfileDto> = httpClient.get("rest/v1/profiles") {
            url { parameters.append("id", "eq.$id") }
        }.body()
        return results.firstOrNull()
    }

    override suspend fun login(email: String, password: String): LoginResponse = httpClient
        .post("auth/v1/token") {
            url { parameters.append("grant_type", "password") }
            contentType(ContentType.Application.Json)
            setBody(mapOf("email" to email, "password" to password))
        }
        .body()
}
