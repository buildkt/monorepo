package com.buildkt.pricetrack.feature.authenticationpasswordforgot

import com.buildkt.mvi.SideEffectResult
import com.buildkt.pricetrack.domain.AppError
import com.buildkt.pricetrack.domain.AppErrorException
import com.buildkt.pricetrack.domain.Session
import com.buildkt.pricetrack.domain.repository.AuthRepository
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest

class ForgotPasswordTest {

    @Test
    fun `asks for a link once the email is valid`() = runTest {
        val repository = FakeAuthRepository()
        assertFalse(ForgotPasswordUiState(email = "ada").canRequest)
        val state = ForgotPasswordUiState(email = " ada@example.com ")
        assertTrue(state.canRequest)

        val result = ForgotPasswordSideEffects(repository).requestReset(state, ForgotPasswordIntent.RequestReset)

        assertTrue(result is SideEffectResult.NewIntent)
        assertEquals(listOf("ada@example.com"), repository.calls)
        val done = ForgotPasswordReducer.reduce(state.copy(isLoading = true), result.intent)
        assertTrue(done.isRequested)
        assertFalse(done.isLoading)
    }

    @Test
    fun `a failure keeps the form and shows the error`() = runTest {
        val error = AppError.Data.Network(AppError.Data.NetworkType.NO_INTERNET)
        val state = ForgotPasswordUiState(email = "ada@example.com")

        val result = ForgotPasswordSideEffects(FakeAuthRepository(error))
            .requestReset(state, ForgotPasswordIntent.RequestReset)

        assertTrue(result is SideEffectResult.NewIntent)
        val failed = ForgotPasswordReducer.reduce(state.copy(isLoading = true), result.intent)
        assertEquals(error, failed.error)
        assertFalse(failed.isRequested || failed.isLoading)
    }
}
private class FakeAuthRepository(private val error: AppError? = null) : AuthRepository {
    override val session: Flow<Session?> = flowOf(null)
    override val isSessionExpired: Flow<Boolean> = flowOf(false)
    override val isBiometricEnabled: Flow<Boolean> = flowOf(false)
    val calls = mutableListOf<String>()

    private fun record(call: String) {
        calls += call
        error?.let { throw AppErrorException(it) }
    }

    override suspend fun login(email: String, password: String): Session = error("Not implemented")
    override suspend fun logout() {}
    override suspend fun signUp(email: String, password: String) = error("Not implemented")
    override suspend fun verifyEmail(token: String): Session = error("Not implemented")
    override suspend fun resendVerification(email: String) = error("Not implemented")
    override suspend fun requestPasswordReset(email: String) = record(email)
    override suspend fun resetPassword(token: String, newPassword: String) = error("Not implemented")
    override suspend fun signInWithGoogle(idToken: String, nonce: String): Session = error("Not implemented")
    override suspend fun setBiometricEnabled(enabled: Boolean) {}
}
