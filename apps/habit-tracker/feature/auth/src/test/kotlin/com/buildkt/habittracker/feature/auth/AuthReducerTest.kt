package com.buildkt.habittracker.feature.auth

import com.buildkt.habittracker.domain.AppError
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class AuthReducerTest {

    private val reducer = AuthReducer

    @Test
    fun `EmailChanged updates email and clears error`() {
        val initial = AuthUiState(email = "", error = AppError.Data.Local(AppError.Data.LocalType.DISK_FULL))

        val next = reducer.reduce(initial, AuthIntent.EmailChanged("test@example.com"))

        assertEquals("test@example.com", next.email)
        assertNull(next.error)
    }

    @Test
    fun `PasswordChanged updates password and clears error`() {
        val initial = AuthUiState(password = "", error = AppError.Data.Local(AppError.Data.LocalType.DISK_FULL))

        val next = reducer.reduce(initial, AuthIntent.PasswordChanged("secret"))

        assertEquals("secret", next.password)
        assertNull(next.error)
    }

    @Test
    fun `ToggleMode switches mode and clears error`() {
        val initial = AuthUiState(isLoginMode = true, error = AppError.Data.Local(AppError.Data.LocalType.DISK_FULL))

        val next = reducer.reduce(initial, AuthIntent.ToggleMode)

        assertFalse(next.isLoginMode)
        assertNull(next.error)
    }

    @Test
    fun `Submit sets loading and clears error`() {
        val initial = AuthUiState(isLoading = false, error = AppError.Data.Local(AppError.Data.LocalType.DISK_FULL))

        val next = reducer.reduce(initial, AuthIntent.Submit)

        assertTrue(next.isLoading)
        assertNull(next.error)
    }

    @Test
    fun `AuthResult Success clears loading`() {
        val initial = AuthUiState(isLoading = true)

        val next = reducer.reduce(initial, AuthIntent.AuthResult.Success)

        assertFalse(next.isLoading)
    }

    @Test
    fun `AuthResult Failure clears loading and sets error`() {
        val initial = AuthUiState(isLoading = true)
        val error = AppError.Data.Network(AppError.Data.NetworkType.UNAUTHORIZED)

        val next = reducer.reduce(initial, AuthIntent.AuthResult.Failure(error))

        assertFalse(next.isLoading)
        assertEquals(error, next.error)
    }
}
