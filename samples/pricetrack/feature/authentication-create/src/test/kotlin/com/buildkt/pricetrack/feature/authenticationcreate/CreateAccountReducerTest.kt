package com.buildkt.pricetrack.feature.authenticationcreate

import com.buildkt.pricetrack.domain.AppError
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class CreateAccountReducerTest {

    @Test
    fun `EmailChanged updates email and clears errors`() {
        val initialState = CreateAccountUiState(
            email = "old@example.com",
            emailError = EmailValidationErrorType.INVALID_FORMAT,
            error = AppError.Unknown(Exception())
        )
        val newState = CreateAccountReducer.reduce(
            initialState,
            CreateAccountIntent.EmailChanged("new@example.com")
        )

        assertEquals("new@example.com", newState.email)
        assertNull(newState.emailError)
        assertNull(newState.error)
    }

    @Test
    fun `EmailValidationError updates emailError`() {
        val initialState = CreateAccountUiState()
        val newState = CreateAccountReducer.reduce(
            initialState,
            CreateAccountIntent.EmailValidationError(EmailValidationErrorType.REQUIRED)
        )

        assertEquals(EmailValidationErrorType.REQUIRED, newState.emailError)
    }

    @Test
    fun `CreateAccount sets loading state and clears error`() {
        val initialState = CreateAccountUiState(error = AppError.Unknown(Exception()))
        val newState = CreateAccountReducer.reduce(initialState, CreateAccountIntent.CreateAccount)

        assertTrue(newState.isLoading)
        assertNull(newState.error)
    }

    @Test
    fun `CreateAccountResult Failure updates error and clears loading`() {
        val initialState = CreateAccountUiState(isLoading = true)
        val error = AppError.Unknown(Exception("Failed"))
        val newState = CreateAccountReducer.reduce(
            initialState,
            CreateAccountIntent.CreateAccountResult.Failure(error)
        )

        assertFalse(newState.isLoading)
        assertEquals(error, newState.error)
    }

    @Test
    fun `CreateAccountResult Success waits for the email to be confirmed and forgets the password`() {
        val initialState = CreateAccountUiState(isLoading = true, password = "password123")
        val newState = CreateAccountReducer.reduce(
            initialState,
            CreateAccountIntent.CreateAccountResult.Success
        )

        assertFalse(newState.isLoading)
        assertTrue(newState.isAwaitingVerification)
        assertEquals("", newState.password)
    }

    @Test
    fun `NavigateBack sets loading state`() {
        val initialState = CreateAccountUiState(isLoading = false)
        val newState = CreateAccountReducer.reduce(initialState, CreateAccountIntent.NavigateBack)

        assertTrue(newState.isLoading)
    }

    @Test
    fun `NavigateToLogin keeps state unchanged`() {
        val initialState = CreateAccountUiState()
        val newState = CreateAccountReducer.reduce(initialState, CreateAccountIntent.NavigateToLogin)

        assertEquals(initialState, newState)
    }

    @Test
    fun `PasswordChanged updates password and clears errors`() {
        val initialState = CreateAccountUiState(
            password = "old",
            passwordError = PasswordValidationErrorType.AT_LEAST_8_CHARS,
            error = AppError.Unknown(Exception())
        )
        val newState = CreateAccountReducer.reduce(
            initialState,
            CreateAccountIntent.PasswordChanged("newPassword123")
        )

        assertEquals("newPassword123", newState.password)
        assertNull(newState.passwordError)
        assertNull(newState.error)
    }

    @Test
    fun `PasswordValidationError updates passwordError`() {
        val initialState = CreateAccountUiState()
        val newState = CreateAccountReducer.reduce(
            initialState,
            CreateAccountIntent.PasswordValidationError(PasswordValidationErrorType.REQUIRED)
        )

        assertEquals(PasswordValidationErrorType.REQUIRED, newState.passwordError)
    }

    @Test
    fun `TogglePasswordVisibility toggles isPasswordVisible`() {
        val initialState = CreateAccountUiState(isPasswordVisible = false)
        val newState = CreateAccountReducer.reduce(initialState, CreateAccountIntent.TogglePasswordVisibility)

        assertTrue(newState.isPasswordVisible)

        val toggledBackState = CreateAccountReducer.reduce(newState, CreateAccountIntent.TogglePasswordVisibility)
        assertFalse(toggledBackState.isPasswordVisible)
    }
}
