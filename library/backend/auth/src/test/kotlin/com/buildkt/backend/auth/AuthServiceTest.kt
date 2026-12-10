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
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.minutes
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.runTest

class AuthServiceTest {

    private val clock = TestClock()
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
        )
    }

    @Test
    fun `sign up, then log in with any letter case`() = runTest {
        val signedUp = service.signUp(" Ada@Example.com ", PASSWORD)
        val loggedIn = service.logIn("ADA@example.com", PASSWORD)

        assertEquals("ada@example.com", signedUp.user.email)
        assertEquals(signedUp.user, loggedIn.user)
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
        val session = service.signUp("ada@example.com", PASSWORD)

        val refreshed = service.refresh(session.refreshToken)

        assertNotEquals(session.refreshToken, refreshed.refreshToken)
        assertEquals(session.user, refreshed.user)
        service.refresh(refreshed.refreshToken)
    }

    @Test
    fun `reusing a rotated refresh token signs that login out`() = runTest {
        val session = service.signUp("ada@example.com", PASSWORD)
        val refreshed = service.refresh(session.refreshToken)

        assertInvalidRefresh { service.refresh(session.refreshToken) }
        assertInvalidRefresh { service.refresh(refreshed.refreshToken) }
    }

    @Test
    fun `reuse only signs out the login it belongs to`() = runTest {
        val phone = service.signUp("ada@example.com", PASSWORD)
        val tablet = service.logIn("ada@example.com", PASSWORD)
        service.refresh(phone.refreshToken)

        assertInvalidRefresh { service.refresh(phone.refreshToken) }

        service.refresh(tablet.refreshToken)
    }

    @Test
    fun `an expired refresh token is rejected`() = runTest {
        val session = service.signUp("ada@example.com", PASSWORD)

        clock.advance(31.days)

        assertInvalidRefresh { service.refresh(session.refreshToken) }
    }

    @Test
    fun `log out ends the login, and unknown tokens are ignored`() = runTest {
        val session = service.signUp("ada@example.com", PASSWORD)

        service.logOut(session.refreshToken)
        service.logOut("not a token")

        assertInvalidRefresh { service.refresh(session.refreshToken) }
    }

    @Test
    fun `access tokens expire`() = runTest {
        val tokens = TokenService(TOKEN_SETTINGS, clock)
        val session = service.signUp("ada@example.com", PASSWORD)

        assertEquals(session.user.id.toString(), tokens.verifier.verify(session.accessToken.value).subject)
        clock.advance(31.minutes)
        assertFailsWith<TokenExpiredException> { tokens.verifier.verify(session.accessToken.value) }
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
