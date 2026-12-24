package com.buildkt.pricetrack.api

import kotlinx.serialization.Serializable

@Serializable
data class CredentialsDto(val email: String, val password: String)

@Serializable
data class RefreshTokenDto(val refreshToken: String)

@Serializable
data class UserDto(val id: String, val email: String, val emailVerified: Boolean)

/** A request that only names an account: resend the verification email, or send a password reset. */
@Serializable
data class EmailDto(val email: String)

/** The token from a link in an email. */
@Serializable
data class EmailTokenDto(val token: String)

@Serializable
data class PasswordResetDto(val token: String, val newPassword: String)

/**
 * A Google ID token. Google must have been asked for it with the lower-case hex SHA-256 of [nonce]; the nonce itself
 * only goes here.
 */
@Serializable
data class GoogleSignInDto(val idToken: String, val nonce: String)

/**
 * A signed-in session. Send [accessToken] as `Authorization: Bearer <accessToken>` until [expiresAt] (epoch
 * seconds), then exchange [refreshToken] at [ApiRoutes.Auth.REFRESH] for a new session; each refresh token works once.
 */
@Serializable
data class SessionDto(val accessToken: String, val refreshToken: String, val expiresAt: Long, val user: UserDto)
