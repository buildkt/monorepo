package com.buildkt.electronics.feature.auth

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class AuthReducerTest {

    private val reducer = AuthReducer

    @Test
    fun `PaneLaunched does not change state`() {
        val initial = AuthUiState(email = "a@b.com")

        val next = reducer.reduce(initial, AuthIntent.PaneLaunched)

        assertEquals(initial, next)
    }

    @Test
    fun `ToggleMode switches to signup and clears fields`() {
        val initial = AuthUiState(
            isLoginMode = true,
            name = "N",
            email = "e",
            password = "p",
            confirmPassword = "c",
            nameError = "e1",
            emailError = "e2",
            passwordError = "e3",
            confirmPasswordError = "e4",
            error = "global",
        )

        val next = reducer.reduce(initial, AuthIntent.ToggleMode)

        assertFalse(next.isLoginMode)
        assertEquals("", next.name)
        assertEquals("", next.email)
        assertEquals("", next.password)
        assertEquals("", next.confirmPassword)
        assertNull(next.nameError)
        assertNull(next.emailError)
        assertNull(next.passwordError)
        assertNull(next.confirmPasswordError)
        assertNull(next.error)
    }

    @Test
    fun `NameChanged updates name and clears errors`() {
        val initial = AuthUiState(name = "", nameError = "bad", error = "x")

        val next = reducer.reduce(initial, AuthIntent.NameChanged("Alice"))

        assertEquals("Alice", next.name)
        assertNull(next.nameError)
        assertNull(next.error)
    }

    @Test
    fun `NameValidationResult sets nameError`() {
        val initial = AuthUiState()

        val next = reducer.reduce(initial, AuthIntent.NameValidationResult("Required"))

        assertEquals("Required", next.nameError)
    }

    @Test
    fun `EmailChanged updates email and clears errors`() {
        val initial = AuthUiState(email = "", emailError = "bad", error = "x")

        val next = reducer.reduce(initial, AuthIntent.EmailChanged("a@b.com"))

        assertEquals("a@b.com", next.email)
        assertNull(next.emailError)
        assertNull(next.error)
    }

    @Test
    fun `EmailValidationResult sets emailError`() {
        val initial = AuthUiState()

        val next = reducer.reduce(initial, AuthIntent.EmailValidationResult("Invalid"))

        assertEquals("Invalid", next.emailError)
    }

    @Test
    fun `PasswordChanged updates password and clears errors`() {
        val initial = AuthUiState(password = "", passwordError = "bad", error = "x")

        val next = reducer.reduce(initial, AuthIntent.PasswordChanged("secret"))

        assertEquals("secret", next.password)
        assertNull(next.passwordError)
        assertNull(next.error)
    }

    @Test
    fun `PasswordValidationResult sets passwordError`() {
        val initial = AuthUiState()

        val next = reducer.reduce(initial, AuthIntent.PasswordValidationResult("Weak"))

        assertEquals("Weak", next.passwordError)
    }

    @Test
    fun `ConfirmPasswordChanged updates confirmPassword and clears errors`() {
        val initial = AuthUiState(confirmPassword = "", confirmPasswordError = "bad", error = "x")

        val next = reducer.reduce(initial, AuthIntent.ConfirmPasswordChanged("secret"))

        assertEquals("secret", next.confirmPassword)
        assertNull(next.confirmPasswordError)
        assertNull(next.error)
    }

    @Test
    fun `ConfirmPasswordValidationResult sets confirmPasswordError`() {
        val initial = AuthUiState()

        val next = reducer.reduce(initial, AuthIntent.ConfirmPasswordValidationResult("Mismatch"))

        assertEquals("Mismatch", next.confirmPasswordError)
    }

    @Test
    fun `SubmitClicked sets loading and clears error`() {
        val initial = AuthUiState(isLoading = false, error = "old")

        val next = reducer.reduce(initial, AuthIntent.SubmitClicked)

        assertTrue(next.isLoading)
        assertNull(next.error)
    }

    @Test
    fun `AuthResult Success clears loading and sets authenticated`() {
        val initial = AuthUiState(isLoading = true)

        val next = reducer.reduce(initial, AuthIntent.AuthResult.Success)

        assertFalse(next.isLoading)
        assertTrue(next.isAuthenticated)
    }

    @Test
    fun `AuthResult Failure clears loading and sets error`() {
        val initial = AuthUiState(isLoading = true)

        val next = reducer.reduce(initial, AuthIntent.AuthResult.Failure("Denied"))

        assertFalse(next.isLoading)
        assertEquals("Denied", next.error)
    }

    @Test
    fun `navigation intents do not change state`() {
        val initial = AuthUiState()

        assertEquals(initial, reducer.reduce(initial, AuthIntent.BackClicked))
        assertEquals(initial, reducer.reduce(initial, AuthIntent.SkipClicked))
    }
}
