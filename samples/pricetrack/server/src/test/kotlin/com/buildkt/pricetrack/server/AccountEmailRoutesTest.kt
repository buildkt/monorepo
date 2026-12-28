package com.buildkt.pricetrack.server

import com.buildkt.backend.auth.GoogleIdentity
import com.buildkt.pricetrack.api.ApiRoutes.Auth
import com.buildkt.pricetrack.api.ApiRoutes.Links
import com.buildkt.pricetrack.api.CredentialsDto
import com.buildkt.pricetrack.api.EmailDto
import com.buildkt.pricetrack.api.EmailTokenDto
import com.buildkt.pricetrack.api.ErrorCodes
import com.buildkt.pricetrack.api.GoogleSignInDto
import com.buildkt.pricetrack.api.PasswordResetDto
import com.buildkt.pricetrack.api.SessionDto
import com.buildkt.pricetrack.api.UserDto
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpStatusCode
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class AccountEmailRoutesTest : ServerTest() {

    private val credentials = CredentialsDto("ada@example.com", "correct horse battery")

    @Test
    fun `signing up needs the emailed link before logging in`() = api {
        val user = client.post(Auth.SIGN_UP) { json(credentials) }.body<UserDto>()
        assertFalse(user.emailVerified)
        client.post(Auth.LOG_IN) { json(credentials) }
            .assertError(HttpStatusCode.Forbidden, ErrorCodes.EMAIL_NOT_VERIFIED)
        assertTrue("https://pricetrack.test/verify?token=" in emails.single().text)

        val session = client.post(Auth.VERIFY_EMAIL) { json(EmailTokenDto(emailedToken(credentials.email))) }
            .body<SessionDto>()

        assertTrue(session.user.emailVerified)
        assertEquals(HttpStatusCode.OK, client.post(Auth.LOG_IN) { json(credentials) }.status)
    }

    @Test
    fun `asking for an email answers the same whether or not the account exists`() = api {
        signUp(credentials.email)
        val sent = emails.size

        val known = client.post(Auth.FORGOT_PASSWORD) { json(EmailDto(credentials.email)) }
        val unknown = client.post(Auth.FORGOT_PASSWORD) { json(EmailDto("nobody@example.com")) }

        assertEquals(HttpStatusCode.Accepted, known.status)
        assertEquals(known.status to known.bodyAsText(), unknown.status to unknown.bodyAsText())
        assertEquals(sent + 1, emails.size)
        assertEquals(
            HttpStatusCode.Accepted,
            client.post(Auth.RESEND_VERIFICATION) { json(EmailDto("nobody@example.com")) }.status,
        )
    }

    @Test
    fun `a reset link sets a new password once`() = api {
        signUp(credentials.email)
        client.post(Auth.FORGOT_PASSWORD) { json(EmailDto(credentials.email)) }
        val reset = PasswordResetDto(emailedToken(credentials.email), "a brand new password")

        assertEquals(HttpStatusCode.NoContent, client.post(Auth.RESET_PASSWORD) { json(reset) }.status)

        client.post(Auth.RESET_PASSWORD) { json(reset) }
            .assertError(HttpStatusCode.BadRequest, ErrorCodes.INVALID_EMAIL_TOKEN)
        client.post(Auth.LOG_IN) { json(credentials) }
            .assertError(HttpStatusCode.Unauthorized, ErrorCodes.INVALID_CREDENTIALS)
    }

    @Test
    fun `Google signs in with a valid token only`() = api {
        client.post(Auth.GOOGLE) { json(GoogleSignInDto("token", "nonce")) }
            .assertError(HttpStatusCode.Unauthorized, ErrorCodes.INVALID_GOOGLE_TOKEN)

        googleIdentity = GoogleIdentity("g-1", "ada@example.com", emailVerified = true)
        val session = client.post(Auth.GOOGLE) { json(GoogleSignInDto("token", "nonce")) }.body<SessionDto>()

        assertEquals("ada@example.com", session.user.email)
    }

    @Test
    fun `link pages explain without using the token, and escape nothing unsafe`() = api {
        client.post(Auth.SIGN_UP) { json(credentials) }
        val token = emailedToken(credentials.email)

        val page = client.get("${Links.VERIFY_EMAIL}?token=$token").bodyAsText()
        assertTrue("pricetrack-debug://verify?token=$token" in page)
        val unsafe = client.get("${Links.RESET_PASSWORD}?token=%22%3E%3Cscript%3E").bodyAsText()
        assertFalse("<script>" in unsafe)

        assertEquals(HttpStatusCode.OK, client.post(Auth.VERIFY_EMAIL) { json(EmailTokenDto(token)) }.status)
    }

    @Test
    fun `asset links name the app and its certificates`() = api {
        val body = client.get("/.well-known/assetlinks.json").bodyAsText()

        assertTrue("\"package_name\":\"com.buildkt.pricetrack\"" in body, body)
        assertTrue("\"sha256_cert_fingerprints\":[\"AA:BB\"]" in body, body)
    }
}
