package com.buildkt.pricetrack.domain.repository

import com.buildkt.pricetrack.domain.Session
import kotlinx.coroutines.flow.Flow

interface AuthRepository {

    val session: Flow<Session?>

    /** The server ended the last session, so the user has to log in again. What they edited is still on the device. */
    val isSessionExpired: Flow<Boolean>

    val isBiometricEnabled: Flow<Boolean>

    suspend fun login(email: String, password: String): Session

    suspend fun logout()

    /** Creates the account. Logging in works once the user opens the link emailed to them ([verifyEmail]). */
    suspend fun signUp(email: String, password: String)

    /** Confirms the email with the [token] of the emailed link, and signs in. */
    suspend fun verifyEmail(token: String): Session

    /** Emails the confirmation link again. Succeeds whether or not the account exists. */
    suspend fun resendVerification(email: String)

    /** Emails a password reset link. Succeeds whether or not the account exists. */
    suspend fun requestPasswordReset(email: String)

    /** Sets a new password with the [token] of the emailed link, and signs out everywhere. */
    suspend fun resetPassword(token: String, newPassword: String)

    /** Signs in with a Google ID token requested with the SHA-256 of [nonce]. */
    suspend fun signInWithGoogle(idToken: String, nonce: String): Session

    suspend fun setBiometricEnabled(enabled: Boolean)
}
