package com.buildkt.pricetrack.feature.authenticationcreate

import com.buildkt.mvi.SideEffectResult
import com.buildkt.pricetrack.domain.AppError
import com.buildkt.pricetrack.domain.AppErrorException
import com.buildkt.pricetrack.domain.Session
import com.buildkt.pricetrack.domain.repository.AuthRepository
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest

class CreateAccountSideEffectsTest {

    @Test
    fun `createAccount returns Success on valid sign up`() = runTest {
        val fakeRepo = FakeAuthRepository()
        val sideEffects = CreateAccountSideEffects(fakeRepo)

        val state = CreateAccountUiState(email = "test@example.com", password = "password123")
        val result = sideEffects.createAccount.invoke(state, CreateAccountIntent.CreateAccount)

        assertTrue(result is SideEffectResult.NewIntent)
        assertTrue(result.intent is CreateAccountIntent.CreateAccountResult.Success)
        assertEquals("test@example.com", fakeRepo.signUpEmail)
        assertEquals("password123", fakeRepo.signUpPassword)
    }

    @Test
    fun `createAccount returns Failure on AppErrorException`() = runTest {
        val error = AppError.Auth(AppError.AuthType.CANCELLED)
        val fakeRepo = FakeAuthRepository(signUpError = AppErrorException(error))
        val sideEffects = CreateAccountSideEffects(fakeRepo)

        val state = CreateAccountUiState(email = "test@example.com", password = "password123")
        val result = sideEffects.createAccount.invoke(state, CreateAccountIntent.CreateAccount)

        assertTrue(result is SideEffectResult.NewIntent)
        val intent = result.intent
        assertTrue(intent is CreateAccountIntent.CreateAccountResult.Failure)
        assertEquals(error, intent.error)
    }

    @Test
    fun `resendVerification sends the link to the new account's email`() = runTest {
        val fakeRepo = FakeAuthRepository()

        val result = CreateAccountSideEffects(fakeRepo).resendVerification.invoke(
            CreateAccountUiState(email = "test@example.com"),
            CreateAccountIntent.ResendVerification,
        )

        assertTrue(result is SideEffectResult.NewIntent)
        assertEquals(CreateAccountIntent.ResendVerificationResult.Success, result.intent)
        assertEquals("test@example.com", fakeRepo.resentTo)
    }

    @Test
    fun `emailChanged validates blank email`() = runTest {
        val sideEffects = CreateAccountSideEffects(FakeAuthRepository())
        val result = sideEffects.emailChanged.invoke(
            CreateAccountUiState(),
            CreateAccountIntent.EmailChanged("   "),
        )

        assertTrue(result is SideEffectResult.NewIntent)
        val intent = result.intent
        assertTrue(intent is CreateAccountIntent.EmailValidationError)
        assertEquals(EmailValidationErrorType.REQUIRED, intent.error)
    }

    @Test
    fun `emailChanged validates invalid email format`() = runTest {
        val sideEffects = CreateAccountSideEffects(FakeAuthRepository())
        val result = sideEffects.emailChanged.invoke(
            CreateAccountUiState(),
            CreateAccountIntent.EmailChanged("not-an-email"),
        )

        assertTrue(result is SideEffectResult.NewIntent)
        val intent = result.intent
        assertTrue(intent is CreateAccountIntent.EmailValidationError)
        assertEquals(EmailValidationErrorType.INVALID_FORMAT, intent.error)
    }

    @Test
    fun `emailChanged returns NoOp for valid email`() = runTest {
        val sideEffects = CreateAccountSideEffects(FakeAuthRepository())
        val result = sideEffects.emailChanged.invoke(
            CreateAccountUiState(),
            CreateAccountIntent.EmailChanged("valid@example.com"),
        )

        assertTrue(result is SideEffectResult.NoOp)
    }

    @Test
    fun `passwordChanged validates blank password`() = runTest {
        val sideEffects = CreateAccountSideEffects(FakeAuthRepository())
        val result = sideEffects.passwordChanged.invoke(
            CreateAccountUiState(),
            CreateAccountIntent.PasswordChanged(""),
        )

        assertTrue(result is SideEffectResult.NewIntent)
        val intent = result.intent
        assertTrue(intent is CreateAccountIntent.PasswordValidationError)
        assertEquals(PasswordValidationErrorType.REQUIRED, intent.error)
    }

    @Test
    fun `passwordChanged validates short password`() = runTest {
        val sideEffects = CreateAccountSideEffects(FakeAuthRepository())
        val result = sideEffects.passwordChanged.invoke(
            CreateAccountUiState(),
            CreateAccountIntent.PasswordChanged("short"),
        )

        assertTrue(result is SideEffectResult.NewIntent)
        val intent = result.intent
        assertTrue(intent is CreateAccountIntent.PasswordValidationError)
        assertEquals(PasswordValidationErrorType.AT_LEAST_8_CHARS, intent.error)
    }

    @Test
    fun `passwordChanged returns NoOp for valid password`() = runTest {
        val sideEffects = CreateAccountSideEffects(FakeAuthRepository())
        val result = sideEffects.passwordChanged.invoke(
            CreateAccountUiState(),
            CreateAccountIntent.PasswordChanged("password123"),
        )

        assertTrue(result is SideEffectResult.NoOp)
    }
}

private class FakeAuthRepository(private val signUpError: Exception? = null) : AuthRepository {
    override val session: Flow<Session?> = flowOf(null)
    override val isSessionExpired: Flow<Boolean> = flowOf(false)
    override val isBiometricEnabled: Flow<Boolean> = flowOf(false)

    var signUpEmail: String? = null
    var signUpPassword: String? = null
    var resentTo: String? = null

    override suspend fun login(email: String, password: String): Session = error("Not implemented")
    override suspend fun logout() {}
    override suspend fun signUp(email: String, password: String) {
        signUpError?.let { throw it }
        signUpEmail = email
        signUpPassword = password
    }

    override suspend fun verifyEmail(token: String): Session = error("Not implemented")
    override suspend fun resendVerification(email: String) {
        resentTo = email
    }

    override suspend fun requestPasswordReset(email: String) = error("Not implemented")
    override suspend fun resetPassword(token: String, newPassword: String) = error("Not implemented")
    override suspend fun signInWithGoogle(idToken: String, nonce: String): Session = error("Not implemented")

    override suspend fun setBiometricEnabled(enabled: Boolean) {}
}
