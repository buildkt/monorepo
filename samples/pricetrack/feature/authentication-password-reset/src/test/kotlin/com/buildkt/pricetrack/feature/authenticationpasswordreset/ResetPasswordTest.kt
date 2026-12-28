package com.buildkt.pricetrack.feature.authenticationpasswordreset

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

class ResetPasswordTest {

    @Test
    fun `saves the new password with the link's token, then forgets it`() = runTest {
        val repository = FakeAuthRepository()
        assertFalse(ResetPasswordUiState(password = "short").canSave)
        val state = ResetPasswordUiState(password = "new-password")
        assertTrue(state.canSave)

        val result = ResetPasswordSideEffects(repository)
            .savePassword(state, ResetPasswordIntent.SavePassword("token"))

        assertTrue(result is SideEffectResult.NewIntent)
        assertEquals(listOf("token new-password"), repository.calls)
        val saved = ResetPasswordReducer.reduce(state.copy(isLoading = true), result.intent)
        assertTrue(saved.isSaved)
        assertEquals("", saved.password)
    }

    @Test
    fun `an expired link asks for a new one`() = runTest {
        val state = ResetPasswordUiState(password = "new-password")

        val result = ResetPasswordSideEffects(FakeAuthRepository(AppError.Auth(AppError.AuthType.LINK_EXPIRED)))
            .savePassword(state, ResetPasswordIntent.SavePassword("token"))

        assertTrue(result is SideEffectResult.NewIntent)
        val failed = ResetPasswordReducer.reduce(state.copy(isLoading = true), result.intent)
        assertTrue(failed.isLinkExpired)
        assertFalse(failed.isSaved || failed.isLoading)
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
    override suspend fun requestPasswordReset(email: String) = error("Not implemented")
    override suspend fun resetPassword(token: String, newPassword: String) = record("$token $newPassword")
    override suspend fun signInWithGoogle(idToken: String, nonce: String): Session = error("Not implemented")
    override suspend fun setBiometricEnabled(enabled: Boolean) {}
}
