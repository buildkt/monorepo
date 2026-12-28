package com.buildkt.pricetrack.feature.authenticationlogin

import com.buildkt.pricetrack.domain.AppError
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class LoginReducerTest {

    @Test
    fun `BiometricLogin sets loading state, clears error, and enables biometric availability`() {
        val initialState = LoginUiState(error = AppError.Unknown(Exception()), isBiometricAvailable = false)
        val newState = LoginReducer.reduce(initialState, LoginIntent.BiometricLogin)

        assertTrue(newState.isLoading)
        assertNull(newState.error)
        assertTrue(newState.isBiometricAvailable)
    }

    @Test
    fun `BiometricLoginNoAvailable updates biometric availability and loading`() {
        val initialState = LoginUiState(isLoading = true, isBiometricAvailable = true)
        val newState = LoginReducer.reduce(initialState, LoginIntent.BiometricLoginNoAvailable)

        assertFalse(newState.isLoading)
        assertFalse(newState.isBiometricAvailable)
    }

    @Test
    fun `SessionExpired shows why the user is here, also after a failed login`() {
        val expired = LoginReducer.reduce(LoginUiState(), LoginIntent.SessionExpired)
        val failed = LoginReducer.reduce(expired, LoginIntent.LoginResult.Failure(AppError.Unknown(Exception())))

        assertTrue(expired.isSessionExpired)
        assertTrue(failed.isSessionExpired)
    }

    @Test
    fun `CheckBiometricAvailability sets loading state`() {
        val initialState = LoginUiState(isLoading = false)
        val newState = LoginReducer.reduce(initialState, LoginIntent.CheckBiometricAvailability)

        assertTrue(newState.isLoading)
    }

    @Test
    fun `EmailChanged updates email and clears errors`() {
        val initialState = LoginUiState(
            email = "old@example.com",
            emailError = EmailValidationErrorType.INVALID_FORMAT,
            error = AppError.Unknown(Exception())
        )
        val newState = LoginReducer.reduce(initialState, LoginIntent.EmailChanged("new@example.com"))

        assertEquals("new@example.com", newState.email)
        assertNull(newState.emailError)
        assertNull(newState.error)
    }

    @Test
    fun `EmailValidationError updates emailError`() {
        val initialState = LoginUiState()
        val newState = LoginReducer.reduce(
            initialState,
            LoginIntent.EmailValidationError(EmailValidationErrorType.REQUIRED)
        )

        assertEquals(EmailValidationErrorType.REQUIRED, newState.emailError)
    }

    @Test
    fun `Login sets loading state and clears error`() {
        val initialState = LoginUiState(error = AppError.Unknown(Exception()))
        val newState = LoginReducer.reduce(initialState, LoginIntent.Login)

        assertTrue(newState.isLoading)
        assertNull(newState.error)
    }

    @Test
    fun `LoginResult Failure updates error and clears loading`() {
        val initialState = LoginUiState(isLoading = true)
        val error = AppError.Unknown(Exception("Login failed"))
        val newState = LoginReducer.reduce(initialState, LoginIntent.LoginResult.Failure(error))

        assertFalse(newState.isLoading)
        assertEquals(error, newState.error)
    }

    @Test
    fun `LoginResult Success keeps state unchanged`() {
        val initialState = LoginUiState()
        val newState = LoginReducer.reduce(initialState, LoginIntent.LoginResult.Success)

        assertEquals(initialState, newState)
    }

    @Test
    fun `an unconfirmed email offers the link again, until it was sent`() {
        val failed = LoginReducer.reduce(
            LoginUiState(isLoading = true),
            LoginIntent.LoginResult.Failure(AppError.Auth(AppError.AuthType.EMAIL_NOT_VERIFIED)),
        )
        assertTrue(failed.canResendVerification)

        val resent = LoginReducer.reduce(
            LoginReducer.reduce(failed, LoginIntent.ResendVerification),
            LoginIntent.ResendVerificationResult.Success,
        )
        assertFalse(resent.canResendVerification)
        assertFalse(resent.isLoading)
        assertTrue(resent.isVerificationResent)
    }

    @Test
    fun `NavigateToCreateAccount keeps state unchanged`() {
        val initialState = LoginUiState()
        val newState = LoginReducer.reduce(initialState, LoginIntent.NavigateToCreateAccount)

        assertEquals(initialState, newState)
    }

    @Test
    fun `PasswordChanged updates password and clears errors`() {
        val initialState = LoginUiState(
            password = "old",
            passwordError = PasswordValidationErrorType.AT_LEAST_8_CHARS,
            error = AppError.Unknown(Exception())
        )
        val newState = LoginReducer.reduce(initialState, LoginIntent.PasswordChanged("newPassword123"))

        assertEquals("newPassword123", newState.password)
        assertNull(newState.passwordError)
        assertNull(newState.error)
    }

    @Test
    fun `PasswordValidationError updates passwordError`() {
        val initialState = LoginUiState()
        val newState = LoginReducer.reduce(
            initialState,
            LoginIntent.PasswordValidationError(PasswordValidationErrorType.REQUIRED)
        )

        assertEquals(PasswordValidationErrorType.REQUIRED, newState.passwordError)
    }

    @Test
    fun `TogglePasswordVisibility toggles isPasswordVisible`() {
        val initialState = LoginUiState(isPasswordVisible = false)
        val newState = LoginReducer.reduce(initialState, LoginIntent.TogglePasswordVisibility)

        assertTrue(newState.isPasswordVisible)

        val toggledBackState = LoginReducer.reduce(newState, LoginIntent.TogglePasswordVisibility)
        assertFalse(toggledBackState.isPasswordVisible)
    }
}
