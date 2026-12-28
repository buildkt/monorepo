package com.buildkt.backend.auth

import com.auth0.jwt.exceptions.TokenExpiredException
import com.buildkt.backend.core.ApiException
import com.buildkt.backend.persistence.DatabaseSettings
import com.buildkt.backend.persistence.Transactor
import com.buildkt.backend.persistence.pooledDataSource
import com.buildkt.backend.testing.TestClock
import com.buildkt.backend.testing.TestPostgres
import io.ktor.http.HttpStatusCode
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.runTest

class AuthServiceTest {

    private val clock = TestClock()
    private val emails = RecordingAuthEmails()
    private var googleIdentity: GoogleIdentity? = null
    private lateinit var service: AuthService

    @BeforeTest
    fun setUp() {
        val database = TestPostgres.newDatabase()
        val dataSource = pooledDataSource(DatabaseSettings(database.jdbcUrl, database.username, database.password, 2))
        AuthMigrations.migrate(dataSource)
        service = AuthService(
            transactor = Transactor(dataSource, Dispatchers.Unconfined),
            hasher = PasswordHasher(),
            tokens = TokenService(TOKEN_SETTINGS, clock),
            clock = clock,
            hashingDispatcher = Dispatchers.Unconfined,
            emails = emails,
            emailScope = CoroutineScope(Dispatchers.Unconfined),
            google = { _, _ -> googleIdentity },
        )
    }

    @Test
    fun `sign up, then log in with any letter case`() = runTest {
        val signedUp = service.signUp(" Ada@Example.com ", PASSWORD)
        service.verifyEmail(emails.verification("ada@example.com"))
        val loggedIn = service.logIn("ADA@example.com", PASSWORD)

        assertEquals("ada@example.com", signedUp.email)
        assertEquals(signedUp.copy(emailVerified = true), loggedIn.user)
        assertEquals(clock.instant().plusSeconds(30 * 60), loggedIn.accessToken.expiresAt)
    }

    @Test
    fun `an email can only sign up once`() = runTest {
        service.signUp("ada@example.com", PASSWORD)

        val error = assertFailsWith<ApiException> { service.signUp("ADA@example.com", PASSWORD) }

        assertEquals(HttpStatusCode.Conflict, error.status)
        assertEquals(AuthErrorCodes.EMAIL_TAKEN, error.code)
    }

    @Test
    fun `sign up rejects invalid emails and short passwords`() = runTest {
        assertEquals(
            AuthErrorCodes.INVALID_EMAIL,
            assertFailsWith<ApiException> {
                service.signUp("ada", PASSWORD)
            }.code
        )
        assertEquals(
            AuthErrorCodes.WEAK_PASSWORD,
            assertFailsWith<ApiException> { service.signUp("ada@example.com", "short") }.code,
        )
    }

    @Test
    fun `a wrong password and an unknown email fail the same way`() = runTest {
        service.signUp("ada@example.com", PASSWORD)

        val wrongPassword = assertFailsWith<ApiException> { service.logIn("ada@example.com", "wrong password") }
        val unknownEmail = assertFailsWith<ApiException> { service.logIn("bob@example.com", PASSWORD) }

        assertEquals(HttpStatusCode.Unauthorized, wrongPassword.status)
        assertEquals(AuthErrorCodes.INVALID_CREDENTIALS, wrongPassword.code)
        assertEquals(wrongPassword.code to wrongPassword.message, unknownEmail.code to unknownEmail.message)
    }

    @Test
    fun `a refresh rotates the refresh token`() = runTest {
        val session = signUpVerified()

        val refreshed = service.refresh(session.refreshToken)

        assertNotEquals(session.refreshToken, refreshed.refreshToken)
        assertEquals(session.user, refreshed.user)
        service.refresh(refreshed.refreshToken)
    }

    @Test
    fun `reusing a rotated refresh token signs that login out`() = runTest {
        val session = signUpVerified()
        val refreshed = service.refresh(session.refreshToken)

        assertInvalidRefresh { service.refresh(session.refreshToken) }
        assertInvalidRefresh { service.refresh(refreshed.refreshToken) }
    }

    @Test
    fun `reuse only signs out the login it belongs to`() = runTest {
        val phone = signUpVerified()
        val tablet = service.logIn("ada@example.com", PASSWORD)
        service.refresh(phone.refreshToken)

        assertInvalidRefresh { service.refresh(phone.refreshToken) }

        service.refresh(tablet.refreshToken)
    }

    @Test
    fun `an expired refresh token is rejected`() = runTest {
        val session = signUpVerified()

        clock.advance(31.days)

        assertInvalidRefresh { service.refresh(session.refreshToken) }
    }

    @Test
    fun `log out ends the login, and unknown tokens are ignored`() = runTest {
        val session = signUpVerified()

        service.logOut(session.refreshToken)
        service.logOut("not a token")

        assertInvalidRefresh { service.refresh(session.refreshToken) }
    }

    @Test
    fun `access tokens expire`() = runTest {
        val tokens = TokenService(TOKEN_SETTINGS, clock)
        val session = signUpVerified()

        assertEquals(session.user.id.toString(), tokens.verifier.verify(session.accessToken.value).subject)
        clock.advance(31.minutes)
        assertFailsWith<TokenExpiredException> { tokens.verifier.verify(session.accessToken.value) }
    }

    @Test
    fun `an unconfirmed email can't log in, and only the right password says so`() = runTest {
        service.signUp("ada@example.com", PASSWORD)

        assertCode(AuthErrorCodes.EMAIL_NOT_VERIFIED) { service.logIn("ada@example.com", PASSWORD) }
        assertCode(AuthErrorCodes.INVALID_CREDENTIALS) { service.logIn("ada@example.com", "wrong password") }
    }

    @Test
    fun `a verification link works once and expires`() = runTest {
        service.signUp("ada@example.com", PASSWORD)
        val first = emails.verification("ada@example.com")
        clock.advance(25.hours)
        assertCode(AuthErrorCodes.INVALID_EMAIL_TOKEN) { service.verifyEmail(first) }

        service.resendVerification("ada@example.com")
        val second = emails.verification("ada@example.com")
        assertTrue(service.verifyEmail(second).user.emailVerified)
        assertCode(AuthErrorCodes.INVALID_EMAIL_TOKEN) { service.verifyEmail(second) }
    }

    @Test
    fun `emails go only to accounts that need them, at most one a minute`() = runTest {
        service.signUp("ada@example.com", PASSWORD)
        service.resendVerification("ada@example.com")
        service.resendVerification("nobody@example.com")
        service.requestPasswordReset("nobody@example.com")
        assertEquals(1, emails.sent.size)

        service.requestPasswordReset("ada@example.com")
        service.requestPasswordReset("ada@example.com")
        assertEquals(2, emails.sent.size)

        service.verifyEmail(emails.verification("ada@example.com"))
        clock.advance(2.minutes)
        service.resendVerification("ada@example.com")
        assertEquals(2, emails.sent.size)
    }

    @Test
    fun `a password reset confirms the email and signs out everywhere`() = runTest {
        val session = signUpVerified()
        service.requestPasswordReset("ada@example.com")
        val token = emails.reset("ada@example.com")

        assertCode(AuthErrorCodes.WEAK_PASSWORD) { service.resetPassword(token, "short") }
        service.resetPassword(token, "a brand new password")

        assertInvalidRefresh { service.refresh(session.refreshToken) }
        assertCode(AuthErrorCodes.INVALID_CREDENTIALS) { service.logIn("ada@example.com", PASSWORD) }
        service.logIn("ada@example.com", "a brand new password")
        assertCode(AuthErrorCodes.INVALID_EMAIL_TOKEN) { service.resetPassword(token, PASSWORD) }
    }

    @Test
    fun `a token only works for its own purpose`() = runTest {
        service.signUp("ada@example.com", PASSWORD)
        service.requestPasswordReset("ada@example.com")

        assertCode(AuthErrorCodes.INVALID_EMAIL_TOKEN) { service.verifyEmail(emails.reset("ada@example.com")) }
        assertCode(AuthErrorCodes.INVALID_EMAIL_TOKEN) {
            service.resetPassword(emails.verification("ada@example.com"), PASSWORD)
        }
    }

    @Test
    fun `Google creates an account once and finds it again after an email change`() = runTest {
        googleIdentity = GoogleIdentity("g-1", "Ada@example.com", emailVerified = true)
        val first = service.signInWithGoogle("token", "nonce")
        googleIdentity = GoogleIdentity("g-1", "ada@new.example.com", emailVerified = true)

        assertEquals(first.user, service.signInWithGoogle("token", "nonce").user)
        assertCode(AuthErrorCodes.INVALID_CREDENTIALS) { service.logIn("ada@example.com", PASSWORD) }
    }

    @Test
    fun `Google links to a confirmed account and keeps its password`() = runTest {
        val session = signUpVerified()
        googleIdentity = GoogleIdentity("g-1", "ada@example.com", emailVerified = true)

        assertEquals(session.user, service.signInWithGoogle("token", "nonce").user)
        service.logIn("ada@example.com", PASSWORD)
    }

    @Test
    fun `Google takes an unconfirmed account back from whoever created it`() = runTest {
        service.signUp("ada@example.com", "the attacker's password")
        googleIdentity = GoogleIdentity("g-1", "ada@example.com", emailVerified = true)
        service.signInWithGoogle("token", "nonce")

        assertCode(AuthErrorCodes.INVALID_CREDENTIALS) {
            service.logIn("ada@example.com", "the attacker's password")
        }
        assertCode(AuthErrorCodes.INVALID_EMAIL_TOKEN) { service.verifyEmail(emails.verification("ada@example.com")) }
    }

    @Test
    fun `invalid Google tokens and unverified Google emails are rejected`() = runTest {
        assertCode(AuthErrorCodes.INVALID_GOOGLE_TOKEN) { service.signInWithGoogle("token", "nonce") }
        googleIdentity = GoogleIdentity("g-1", "ada@example.com", emailVerified = false)
        assertCode(AuthErrorCodes.INVALID_GOOGLE_TOKEN) { service.signInWithGoogle("token", "nonce") }
    }

    private suspend fun signUpVerified(): AuthSession {
        service.signUp("ada@example.com", PASSWORD)
        return service.verifyEmail(emails.verification("ada@example.com"))
    }

    private suspend fun assertCode(code: String, block: suspend () -> Unit) {
        assertEquals(code, assertFailsWith<ApiException> { block() }.code)
    }

    private suspend fun assertInvalidRefresh(block: suspend () -> Unit) {
        val error = assertFailsWith<ApiException> { block() }
        assertEquals(AuthErrorCodes.INVALID_REFRESH_TOKEN, error.code)
    }

    companion object {
        const val PASSWORD = "correct horse battery"
        val TOKEN_SETTINGS = TokenSettings(
            issuer = "test",
            audience = "test-clients",
            secret = "a-test-secret-that-is-at-least-32-bytes-long",
        )
    }
}
