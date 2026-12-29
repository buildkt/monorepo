package com.buildkt.pricetrack.feature.accountmenu

import com.buildkt.mvi.SideEffectResult
import com.buildkt.pricetrack.domain.Session
import com.buildkt.pricetrack.domain.repository.AuthRepository
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest

class AccountMenuSideEffectsTest {

    @Test
    fun `loadBiometricSettings emits BiometricEnabledChanged`() = runTest {
        val fakeRepo = FakeAuthRepository(isBiometricEnabled = flowOf(true))
        val sideEffects = AccountMenuSideEffects(fakeRepo)

        val result = sideEffects.loadBiometricSettings.invoke(
            AccountMenuUiState(),
            AccountMenuIntent.LoadBiometricSettings,
        )

        assertTrue(result is SideEffectResult.NewIntents)
        val emittedIntent = result.intents.first()
        assertTrue(emittedIntent is AccountMenuIntent.BiometricEnabledChanged)
        assertTrue(emittedIntent.enabled)
    }

    @Test
    fun `logoutClicked invokes logout and returns NoOp`() = runTest {
        val fakeRepo = FakeAuthRepository()
        val sideEffects = AccountMenuSideEffects(fakeRepo)

        val result = sideEffects.logoutClicked.invoke(
            AccountMenuUiState(),
            AccountMenuIntent.LogoutClicked,
        )

        assertTrue(result is SideEffectResult.NoOp)
        assertTrue(fakeRepo.logoutCalled)
    }

    @Test
    fun `setBiometricEnabled invokes setBiometricEnabled and returns NoOp`() = runTest {
        val fakeRepo = FakeAuthRepository()
        val sideEffects = AccountMenuSideEffects(fakeRepo)

        val result = sideEffects.setBiometricEnabled.invoke(
            AccountMenuUiState(),
            AccountMenuIntent.SetBiometricEnabled(enabled = true),
        )

        assertTrue(result is SideEffectResult.NoOp)
        assertEquals(true, fakeRepo.lastBiometricEnabledSet)
    }
}

private class FakeAuthRepository(
    override val session: Flow<Session?> = flowOf(null),
    override val isSessionExpired: Flow<Boolean> = flowOf(false),
    override val isBiometricEnabled: Flow<Boolean> = flowOf(false),
) : AuthRepository {
    var logoutCalled = false
    var lastBiometricEnabledSet: Boolean? = null

    override suspend fun login(email: String, password: String): Session = error("Not implemented")
    override suspend fun logout() {
        logoutCalled = true
    }

    override suspend fun signUp(email: String, password: String) = error("Not implemented")
    override suspend fun verifyEmail(token: String): Session = error("Not implemented")
    override suspend fun resendVerification(email: String) = error("Not implemented")
    override suspend fun requestPasswordReset(email: String) = error("Not implemented")
    override suspend fun resetPassword(token: String, newPassword: String) = error("Not implemented")
    override suspend fun signInWithGoogle(idToken: String, nonce: String): Session = error("Not implemented")
    override suspend fun setBiometricEnabled(enabled: Boolean) {
        lastBiometricEnabledSet = enabled
    }
}
