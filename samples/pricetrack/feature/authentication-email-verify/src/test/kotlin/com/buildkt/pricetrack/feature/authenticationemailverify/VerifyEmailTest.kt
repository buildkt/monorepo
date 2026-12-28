package com.buildkt.pricetrack.feature.authenticationemailverify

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

class VerifyEmailTest {

    @Test
    fun `uses the link once, even when the screen is recreated`() = runTest {
        val repository = FakeAuthRepository()
        val sideEffects = VerifyEmailSideEffects(repository)
        val intent = VerifyEmailIntent.Verify("token")
        val state = VerifyEmailUiState()

        val result = sideEffects.verify(state, intent)
        val again = sideEffects.verify(VerifyEmailReducer.reduce(state, intent), intent)

        assertTrue(result is SideEffectResult.NewIntent)
        assertEquals(VerifyEmailIntent.VerifyResult.Success, result.intent)
        assertTrue(again is SideEffectResult.NoOp)
        assertEquals(listOf("token"), repository.calls)
    }

    @Test
    fun `an expired link can't be retried, a lost connection can`() = runTest {
        val expired = failWith(AppError.Auth(AppError.AuthType.LINK_EXPIRED))
        assertTrue(expired.isLinkExpired)

        val offline = failWith(AppError.Data.Network(AppError.Data.NetworkType.NO_INTERNET))
        assertFalse(offline.isLinkExpired)
        assertEquals(null, VerifyEmailReducer.reduce(offline, VerifyEmailIntent.Retry("token")).error)
    }

    private suspend fun failWith(error: AppError): VerifyEmailUiState {
        val state = VerifyEmailUiState(isStarted = true)
        val result = VerifyEmailSideEffects(FakeAuthRepository(error)).retry(state, VerifyEmailIntent.Retry("token"))
        assertTrue(result is SideEffectResult.NewIntent)
        return VerifyEmailReducer.reduce(state, result.intent)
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
    override suspend fun verifyEmail(token: String): Session {
        record(token)
        return Session("access", "refresh", "user1")
    }

    override suspend fun resendVerification(email: String) = error("Not implemented")
    override suspend fun requestPasswordReset(email: String) = error("Not implemented")
    override suspend fun resetPassword(token: String, newPassword: String) = error("Not implemented")
    override suspend fun signInWithGoogle(idToken: String, nonce: String): Session = error("Not implemented")
    override suspend fun setBiometricEnabled(enabled: Boolean) {}
}
