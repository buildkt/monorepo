package com.buildkt.pricetrack.feature.accountmenu

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class AccountMenuReducerTest {

    @Test
    fun `BiometricEnabledChanged updates isBiometricEnabled`() {
        val initialState = AccountMenuUiState(isBiometricEnabled = false)
        val newState = AccountMenuReducer.reduce(
            initialState,
            AccountMenuIntent.BiometricEnabledChanged(enabled = true),
        )

        assertTrue(newState.isBiometricEnabled)
    }

    @Test
    fun `LoadBiometricSettings keeps state unchanged`() {
        val initialState = AccountMenuUiState()
        val newState = AccountMenuReducer.reduce(initialState, AccountMenuIntent.LoadBiometricSettings)

        assertEquals(initialState, newState)
    }

    @Test
    fun `LogoutClicked keeps state unchanged`() {
        val initialState = AccountMenuUiState()
        val newState = AccountMenuReducer.reduce(initialState, AccountMenuIntent.LogoutClicked)

        assertEquals(initialState, newState)
    }

    @Test
    fun `SetBiometricEnabled keeps state unchanged`() {
        val initialState = AccountMenuUiState()
        val newState = AccountMenuReducer.reduce(
            initialState,
            AccountMenuIntent.SetBiometricEnabled(enabled = true),
        )

        assertEquals(initialState, newState)
    }

    @Test
    fun `ViewProfileClicked keeps state unchanged`() {
        val initialState = AccountMenuUiState()
        val newState = AccountMenuReducer.reduce(initialState, AccountMenuIntent.ViewProfileClicked)

        assertEquals(initialState, newState)
    }
}
