package com.buildkt.pricetrack.api

import kotlinx.serialization.Serializable

@Serializable
data class CredentialsDto(val email: String, val password: String)

@Serializable
data class RefreshTokenDto(val refreshToken: String)

@Serializable
data class UserDto(val id: String, val email: String)

/**
 * A signed-in session. Send [accessToken] as `Authorization: Bearer <accessToken>` until [expiresAt] (epoch
 * seconds), then exchange [refreshToken] at [ApiRoutes.Auth.REFRESH] for a new session; each refresh token works once.
 */
@Serializable
data class SessionDto(val accessToken: String, val refreshToken: String, val expiresAt: Long, val user: UserDto,)
