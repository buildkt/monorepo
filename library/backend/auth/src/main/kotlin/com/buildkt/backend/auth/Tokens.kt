package com.buildkt.backend.auth

import com.auth0.jwt.JWT
import com.auth0.jwt.JWTVerifier
import com.auth0.jwt.algorithms.Algorithm
import java.security.MessageDigest
import java.security.SecureRandom
import java.time.Clock
import java.time.Instant
import java.util.Base64
import java.util.UUID
import kotlin.time.Duration
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.minutes

/**
 * Settings of the tokens the server issues.
 *
 * - [secret]: the HMAC-SHA256 key that signs access tokens, at least 32 bytes, from the environment only.
 * - [accessTokenTtl]: short, since an access token can't be revoked before it expires.
 * - [refreshTokenTtl]: how long a session lasts without use; every refresh issues a new refresh token.
 */
data class TokenSettings(
    val issuer: String,
    val audience: String,
    val secret: String,
    val accessTokenTtl: Duration = 30.minutes,
    val refreshTokenTtl: Duration = 30.days,
) {
    init {
        require(secret.toByteArray().size >= MIN_SECRET_BYTES) { "The token secret must be at least 32 bytes" }
    }

    override fun toString() = "TokenSettings(issuer=$issuer, audience=$audience, secret=***, " +
        "accessTokenTtl=$accessTokenTtl, refreshTokenTtl=$refreshTokenTtl)"

    private companion object {
        const val MIN_SECRET_BYTES = 32
    }
}

/** A signed access token and when it expires. */
data class AccessToken(val value: String, val expiresAt: Instant)

/**
 * Issues and verifies access tokens (JWT, HS256) and creates refresh tokens.
 *
 * An access token carries the user id as `sub` and the email as a claim. Refresh tokens are opaque random strings;
 * only their [hash] is stored, so a database leak doesn't leak usable sessions.
 */
class TokenService(private val settings: TokenSettings, private val clock: Clock) {

    private val algorithm = Algorithm.HMAC256(settings.secret)
    private val random = SecureRandom()

    /** Checks signature, issuer, audience and expiry, the latter against the same [clock] that issues tokens. */
    val verifier: JWTVerifier = (
        JWT.require(algorithm)
            .withIssuer(settings.issuer)
            .withAudience(settings.audience)
            .withClaimPresence(EMAIL_CLAIM) as JWTVerifier.BaseVerification
        ).build(clock)

    val refreshTokenTtl: Duration get() = settings.refreshTokenTtl

    fun issueAccessToken(userId: UUID, email: String): AccessToken {
        val now = clock.instant()
        val expiresAt = now.plusMillis(settings.accessTokenTtl.inWholeMilliseconds)
        val token = JWT.create()
            .withIssuer(settings.issuer)
            .withAudience(settings.audience)
            .withSubject(userId.toString())
            .withClaim(EMAIL_CLAIM, email)
            .withIssuedAt(now)
            .withExpiresAt(expiresAt)
            .withJWTId(UUID.randomUUID().toString())
            .sign(algorithm)
        return AccessToken(token, expiresAt)
    }

    /** A new refresh token: 32 random bytes, base64url. */
    fun newRefreshToken(): String {
        val bytes = ByteArray(REFRESH_TOKEN_BYTES).also(random::nextBytes)
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes)
    }

    /** The SHA-256 of a refresh token, which is what the database stores and looks up. */
    fun hash(refreshToken: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(refreshToken.toByteArray())
        return Base64.getUrlEncoder().withoutPadding().encodeToString(digest)
    }

    companion object {
        const val EMAIL_CLAIM = "email"
        private const val REFRESH_TOKEN_BYTES = 32
    }
}
