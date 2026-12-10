package com.buildkt.pricetrack.server

import com.buildkt.pricetrack.api.ApiRoutes.Auth
import com.buildkt.pricetrack.api.ApiRoutes.Products
import com.buildkt.pricetrack.api.CredentialsDto
import com.buildkt.pricetrack.api.ErrorCodes
import com.buildkt.pricetrack.api.RefreshTokenDto
import com.buildkt.pricetrack.api.SessionDto
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.http.HttpStatusCode
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.time.Duration.Companion.minutes

class AuthRoutesTest : ServerTest() {

    @Test
    fun `sign up returns a session whose token opens the API`() = api {
        val session = signUp("ada@example.com")

        assertEquals("ada@example.com", session.user.email)
        assertEquals(clock.instant().plusSeconds(30 * 60).epochSecond, session.expiresAt)
        assertEquals(HttpStatusCode.OK, client.get(Products.ALL) { auth(session) }.status)
    }

    @Test
    fun `the API needs a valid, unexpired token`() = api {
        val session = signUp()

        client.get(Products.ALL).assertError(HttpStatusCode.Unauthorized, ErrorCodes.UNAUTHORIZED)
        client.get(Products.ALL) { auth(session.copy(accessToken = "forged")) }
            .assertError(HttpStatusCode.Unauthorized, ErrorCodes.UNAUTHORIZED)

        clock.advance(31.minutes)
        client.get(Products.ALL) { auth(session) }.assertError(HttpStatusCode.Unauthorized, ErrorCodes.UNAUTHORIZED)
    }

    @Test
    fun `log in, refresh and log out`() = api {
        signUp("ada@example.com", "correct horse battery")

        val login = client.post(Auth.LOG_IN) { json(CredentialsDto("ADA@example.com", "correct horse battery")) }
        assertEquals(HttpStatusCode.OK, login.status)
        val session = login.body<SessionDto>()

        val refreshed = client.post(Auth.REFRESH) { json(RefreshTokenDto(session.refreshToken)) }.body<SessionDto>()
        assertNotEquals(session.refreshToken, refreshed.refreshToken)

        assertEquals(
            HttpStatusCode.NoContent,
            client.post(Auth.LOG_OUT) { json(RefreshTokenDto(refreshed.refreshToken)) }.status,
        )
        client.post(Auth.REFRESH) { json(RefreshTokenDto(refreshed.refreshToken)) }
            .assertError(HttpStatusCode.Unauthorized, ErrorCodes.INVALID_REFRESH_TOKEN)
    }

    @Test
    fun `auth errors carry their codes`() = api {
        signUp("ada@example.com")

        client.post(Auth.SIGN_UP) { json(CredentialsDto("ada@example.com", "correct horse battery")) }
            .assertError(HttpStatusCode.Conflict, ErrorCodes.EMAIL_TAKEN)
        client.post(Auth.SIGN_UP) { json(CredentialsDto("not-an-email", "correct horse battery")) }
            .assertError(HttpStatusCode.BadRequest, ErrorCodes.INVALID_EMAIL)
        client.post(Auth.SIGN_UP) { json(CredentialsDto("bob@example.com", "short")) }
            .assertError(HttpStatusCode.BadRequest, ErrorCodes.WEAK_PASSWORD)
        client.post(Auth.LOG_IN) { json(CredentialsDto("ada@example.com", "wrong password")) }
            .assertError(HttpStatusCode.Unauthorized, ErrorCodes.INVALID_CREDENTIALS)
        client.post(Auth.LOG_IN) { json(mapOf("email" to "ada@example.com")) }
            .assertError(HttpStatusCode.BadRequest, ErrorCodes.BAD_REQUEST)
    }

    @Test
    fun `auth routes are rate limited per client`() = api(config(authRateLimitPerMinute = 2)) {
        repeat(2) {
            client.post(Auth.LOG_IN) { json(CredentialsDto("ada@example.com", "wrong password")) }
                .assertError(HttpStatusCode.Unauthorized, ErrorCodes.INVALID_CREDENTIALS)
        }

        client.post(Auth.LOG_IN) { json(CredentialsDto("ada@example.com", "wrong password")) }
            .assertError(HttpStatusCode.TooManyRequests, ErrorCodes.RATE_LIMITED)
    }
}
