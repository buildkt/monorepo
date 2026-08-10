package com.buildkt.pricetrack.data.remote.auth.dto

import com.buildkt.pricetrack.domain.Session
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AuthResponseDto(
    @SerialName("access_token") val accessToken: String,
    @SerialName("refresh_token") val refreshToken: String,
    @SerialName("expires_in") val expiresIn: Long,
    @SerialName("expires_at") val expiresAt: Long? = null,
    @SerialName("token_type") val tokenType: String = "bearer",
    @SerialName("user") val user: UserDto? = null
) {
    companion object{

        fun AuthResponseDto.toSession(): Session = Session(
            accessToken = accessToken,
            refreshToken = refreshToken,
            userId = user!!.id,
            email =  user.email,
            expiresAt = expiresAt,
        )

    }
}

@Serializable
data class UserDto(
    @SerialName("id") val id: String,
    val email: String? = null
)
