package com.buildkt.pricetrack.feature.accountdetail

import com.buildkt.mvi.SideEffectResult
import com.buildkt.pricetrack.domain.AppError
import com.buildkt.pricetrack.domain.AppErrorException
import com.buildkt.pricetrack.domain.Session
import com.buildkt.pricetrack.domain.repository.AuthRepository
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest

class AccountDetailSideEffectsTest {

    @Test
    fun `loadAccountDetail returns Success when session exists`() = runTest {
        val fakeSession =
            Session(accessToken = "token", refreshToken = "refresh", userId = "user1", email = "test@example.com")
        val fakeRepo = FakeAuthRepository(session = flowOf(fakeSession))
        val sideEffects = AccountDetailSideEffects(fakeRepo)

        val result = sideEffects.loadAccountDetail.invoke(
            AccountDetailUiState(),
            AccountDetailIntent.LoadAccountDetail,
        )

        assertTrue(result is SideEffectResult.NewIntent)
        val intent = result.intent
        assertTrue(intent is AccountDetailIntent.LoadAccountDetailResult.Success)
        assertEquals("user1", intent.userId)
        assertEquals("test@example.com", intent.email)
    }

    @Test
    fun `loadAccountDetail returns Failure when session is null`() = runTest {
        val fakeRepo = FakeAuthRepository(session = flowOf(null))
        val sideEffects = AccountDetailSideEffects(fakeRepo)

        val result = sideEffects.loadAccountDetail.invoke(
            AccountDetailUiState(),
            AccountDetailIntent.LoadAccountDetail,
        )

        assertTrue(result is SideEffectResult.NewIntent)
        val intent = result.intent
        assertTrue(intent is AccountDetailIntent.LoadAccountDetailResult.Failure)
        assertTrue(intent.error is AppError.Unknown)
    }

    @Test
    fun `loadAccountDetail returns Failure when repository throws AppErrorException`() = runTest {
        val error = AppError.Auth(AppError.AuthType.NO_CREDENTIALS)
        val fakeRepo = FakeAuthRepository(session = flow<Session?> { throw AppErrorException(error) })
        val sideEffects = AccountDetailSideEffects(fakeRepo)

        val result = sideEffects.loadAccountDetail.invoke(
            AccountDetailUiState(),
            AccountDetailIntent.LoadAccountDetail,
        )

        assertTrue(result is SideEffectResult.NewIntent)
        val intent = result.intent
        assertTrue(intent is AccountDetailIntent.LoadAccountDetailResult.Failure)
        assertEquals(error, intent.error)
    }
}

private class FakeAuthRepository(override val session: Flow<Session?> = flowOf(null)) : AuthRepository {
    override val isSessionExpired: Flow<Boolean> = flowOf(false)
    override val isBiometricEnabled: Flow<Boolean> = flowOf(false)
    override suspend fun login(email: String, password: String): Session = error("Not implemented")
    override suspend fun logout() {}
    override suspend fun signUp(email: String, password: String) = error("Not implemented")
    override suspend fun verifyEmail(token: String): Session = error("Not implemented")
    override suspend fun resendVerification(email: String) = error("Not implemented")
    override suspend fun requestPasswordReset(email: String) = error("Not implemented")
    override suspend fun resetPassword(token: String, newPassword: String) = error("Not implemented")
    override suspend fun signInWithGoogle(idToken: String, nonce: String): Session = error("Not implemented")
    override suspend fun setBiometricEnabled(enabled: Boolean) {}
}
