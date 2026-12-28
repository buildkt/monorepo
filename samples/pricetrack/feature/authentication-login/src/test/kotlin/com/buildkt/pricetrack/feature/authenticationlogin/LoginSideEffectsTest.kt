package com.buildkt.pricetrack.feature.authenticationlogin

import android.app.Activity
import androidx.biometric.BiometricManager
import androidx.credentials.CredentialManager
import androidx.credentials.exceptions.GetCredentialCancellationException
import com.buildkt.activityprovider.ActivityProvider
import com.buildkt.googlesignin.GoogleIdToken
import com.buildkt.googlesignin.GoogleSignIn
import com.buildkt.mvi.SideEffectResult
import com.buildkt.pricetrack.domain.AppError
import com.buildkt.pricetrack.domain.AppErrorException
import com.buildkt.pricetrack.domain.Session
import com.buildkt.pricetrack.domain.repository.AuthRepository
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest

class LoginSideEffectsTest {

    private val fakeRepo = FakeAuthRepository()
    private val fakeActivityProvider = FakeActivityProvider()
    private val fakeCredentialManager = createFakeCredentialManager()
    private val biometricManager = createFakeBiometricManager()
    private val fakeGoogleSignIn = FakeGoogleSignIn()

    private val sideEffects = LoginSideEffects(
        biometricManager = biometricManager,
        credentialManager = fakeCredentialManager,
        authRepository = fakeRepo,
        activityProvider = fakeActivityProvider,
        googleSignIn = fakeGoogleSignIn,
    )

    @Test
    fun `googleLogin sends Google's token and its nonce to the repository`() = runTest {
        val result = sideEffects.googleLogin.invoke(LoginUiState(), LoginIntent.GoogleLogin)

        assertTrue(result is SideEffectResult.NewIntent)
        assertEquals(LoginIntent.LoginResult.Success, result.intent)
        assertEquals("nonce", fakeRepo.googleNonce)
    }

    @Test
    fun `cancelling Google's chooser is a cancelled login`() = runTest {
        fakeGoogleSignIn.error = GetCredentialCancellationException()

        val result = sideEffects.googleLogin.invoke(LoginUiState(), LoginIntent.GoogleLogin)

        assertTrue(result is SideEffectResult.NewIntent)
        val error = (result.intent as LoginIntent.LoginResult.Failure).error
        assertEquals(AppError.AuthType.CANCELLED, (error as AppError.Auth).type)
    }

    @Test
    fun `checkSessionExpired tells only a user whose session the server ended`() = runTest {
        val signedOut = sideEffects.checkSessionExpired.invoke(LoginUiState(), LoginIntent.CheckSessionExpired)
        assertTrue(signedOut is SideEffectResult.NoOp)

        fakeRepo.isSessionExpired.value = true
        val expired = sideEffects.checkSessionExpired.invoke(LoginUiState(), LoginIntent.CheckSessionExpired)
        assertTrue(expired is SideEffectResult.NewIntent)
        assertEquals(LoginIntent.SessionExpired, expired.intent)
    }

    @Test
    fun `resendVerification uses the typed email`() = runTest {
        val result = sideEffects.resendVerification.invoke(
            LoginUiState(email = "user@example.com"),
            LoginIntent.ResendVerification,
        )

        assertTrue(result is SideEffectResult.NewIntent)
        assertEquals(LoginIntent.ResendVerificationResult.Success, result.intent)
        assertEquals("user@example.com", fakeRepo.resentTo)
    }

    @Test
    fun `emailChanged validates blank email`() = runTest {
        val result = sideEffects.emailChanged.invoke(
            LoginUiState(),
            LoginIntent.EmailChanged("   "),
        )

        assertTrue(result is SideEffectResult.NewIntent)
        val intent = result.intent
        assertTrue(intent is LoginIntent.EmailValidationError)
        assertEquals(EmailValidationErrorType.REQUIRED, intent.error)
    }

    @Test
    fun `emailChanged validates invalid email format`() = runTest {
        val result = sideEffects.emailChanged.invoke(
            LoginUiState(),
            LoginIntent.EmailChanged("not-an-email"),
        )

        assertTrue(result is SideEffectResult.NewIntent)
        val intent = result.intent
        assertTrue(intent is LoginIntent.EmailValidationError)
        assertEquals(EmailValidationErrorType.INVALID_FORMAT, intent.error)
    }

    @Test
    fun `emailChanged returns NoOp for valid email`() = runTest {
        val result = sideEffects.emailChanged.invoke(
            LoginUiState(),
            LoginIntent.EmailChanged("valid@example.com"),
        )

        assertTrue(result is SideEffectResult.NoOp)
    }

    @Test
    fun `passwordChanged validates blank password`() = runTest {
        val result = sideEffects.passwordChanged.invoke(
            LoginUiState(),
            LoginIntent.PasswordChanged(""),
        )

        assertTrue(result is SideEffectResult.NewIntent)
        val intent = result.intent
        assertTrue(intent is LoginIntent.PasswordValidationError)
        assertEquals(PasswordValidationErrorType.REQUIRED, intent.error)
    }

    @Test
    fun `passwordChanged validates short password`() = runTest {
        val result = sideEffects.passwordChanged.invoke(
            LoginUiState(),
            LoginIntent.PasswordChanged("123"),
        )

        assertTrue(result is SideEffectResult.NewIntent)
        val intent = result.intent
        assertTrue(intent is LoginIntent.PasswordValidationError)
        assertEquals(PasswordValidationErrorType.AT_LEAST_8_CHARS, intent.error)
    }

    @Test
    fun `passwordChanged returns NoOp for valid password`() = runTest {
        val result = sideEffects.passwordChanged.invoke(
            LoginUiState(),
            LoginIntent.PasswordChanged("password123"),
        )

        assertTrue(result is SideEffectResult.NoOp)
    }

    @Test
    fun `login calls repository login and handles credential creation`() = runTest {
        val state = LoginUiState(email = "user@example.com", password = "password123")
        val result = sideEffects.login.invoke(state, LoginIntent.Login)

        assertTrue(result is SideEffectResult.NewIntent)
        val intent = result.intent
        assertTrue(intent is LoginIntent.LoginResult)
        assertEquals("user@example.com", fakeRepo.loginEmail)
        assertEquals("password123", fakeRepo.loginPassword)
    }

    @Test
    fun `login returns Failure on AppErrorException`() = runTest {
        val error = AppError.Auth(AppError.AuthType.NO_CREDENTIALS)
        fakeRepo.loginError = AppErrorException(error)

        val state = LoginUiState(email = "user@example.com", password = "password123")
        val result = sideEffects.login.invoke(state, LoginIntent.Login)

        assertTrue(result is SideEffectResult.NewIntent)
        val intent = result.intent
        assertTrue(intent is LoginIntent.LoginResult.Failure)
        assertEquals(error, intent.error)
    }
}

private fun <T> allocateInstance(clazz: Class<T>): T {
    val unsafeClass = Class.forName("sun.misc.Unsafe")
    val field = unsafeClass.getDeclaredField("theUnsafe")
    field.isAccessible = true
    val unsafe = field.get(null)
    val allocateMethod = unsafeClass.getMethod("allocateInstance", Class::class.java)
    @Suppress("UNCHECKED_CAST")
    return allocateMethod.invoke(unsafe, clazz) as T
}

private class FakeGoogleSignIn : GoogleSignIn {
    var error: Exception? = null
    override val isAvailable = true

    override suspend fun requestIdToken(): GoogleIdToken {
        error?.let { throw it }
        return GoogleIdToken(idToken = "id-token", nonce = "nonce")
    }
}

private class FakeActivityProvider : ActivityProvider() {
    override val currentActivity: Activity = allocateInstance(Activity::class.java)
}

private fun createFakeCredentialManager(): CredentialManager = java.lang.reflect.Proxy.newProxyInstance(
    CredentialManager::class.java.classLoader,
    arrayOf(CredentialManager::class.java),
) { _, _, _ -> null } as CredentialManager

private fun createFakeBiometricManager(): BiometricManager = allocateInstance(BiometricManager::class.java)

private class FakeAuthRepository : AuthRepository {
    override val session: Flow<Session?> = flowOf(null)
    override val isSessionExpired = MutableStateFlow(false)
    override val isBiometricEnabled: Flow<Boolean> = flowOf(false)

    var loginEmail: String? = null
    var loginPassword: String? = null
    var loginError: Exception? = null
    var resentTo: String? = null
    var googleNonce: String? = null

    override suspend fun login(email: String, password: String): Session {
        loginError?.let { throw it }
        loginEmail = email
        loginPassword = password
        return Session("access", "refresh", "user1")
    }

    override suspend fun logout() {}
    override suspend fun signUp(email: String, password: String) = error("Not implemented")
    override suspend fun verifyEmail(token: String): Session = error("Not implemented")
    override suspend fun resendVerification(email: String) {
        resentTo = email
    }

    override suspend fun requestPasswordReset(email: String) = error("Not implemented")
    override suspend fun resetPassword(token: String, newPassword: String) = error("Not implemented")
    override suspend fun signInWithGoogle(idToken: String, nonce: String): Session {
        googleNonce = nonce
        return Session("access", "refresh", "user1")
    }

    override suspend fun setBiometricEnabled(enabled: Boolean) {}
}
