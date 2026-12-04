package com.buildkt.pricetrack.feature.accountdetail

import com.buildkt.pricetrack.domain.AppError
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class AccountDetailReducerTest {

    @Test
    fun `LoadAccountDetail sets loading state and clears error`() {
        val initialState = AccountDetailUiState(loadError = AppError.Unknown(Exception()))
        val newState = AccountDetailReducer.reduce(initialState, AccountDetailIntent.LoadAccountDetail)

        assertTrue(newState.isLoading)
        assertNull(newState.loadError)
    }

    @Test
    fun `LoadAccountDetailResult Success updates state with user detail`() {
        val initialState = AccountDetailUiState(isLoading = true)
        val intent = AccountDetailIntent.LoadAccountDetailResult.Success(
            userId = "user_123",
            email = "test@example.com"
        )
        val newState = AccountDetailReducer.reduce(initialState, intent)

        assertFalse(newState.isLoading)
        assertEquals("user_123", newState.userId)
        assertEquals("test@example.com", newState.email)
        assertNull(newState.loadError)
    }

    @Test
    fun `LoadAccountDetailResult Failure updates state with error`() {
        val initialState = AccountDetailUiState(isLoading = true)
        val error = AppError.Unknown(Exception("Failed"))
        val intent = AccountDetailIntent.LoadAccountDetailResult.Failure(error)

        val newState = AccountDetailReducer.reduce(initialState, intent)

        assertFalse(newState.isLoading)
        assertEquals(error, newState.loadError)
    }

    @Test
    fun `NavigateBack intent keeps state unchanged`() {
        val initialState = AccountDetailUiState()
        val newState = AccountDetailReducer.reduce(initialState, AccountDetailIntent.NavigateBack)

        assertEquals(initialState, newState)
    }
}
