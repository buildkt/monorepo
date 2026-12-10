package com.buildkt.pricetrack.feature.supermarketlist

import com.buildkt.pricetrack.domain.AppError
import com.buildkt.pricetrack.domain.Supermarket
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class SupermarketListReducerTest {

    @Test
    fun `LoadSupermarketList sets loading state, selection mode, and clears loadError`() {
        val initialState = SupermarketListUiState(loadError = AppError.Unknown(Exception()))
        val newState = SupermarketListReducer.reduce(
            initialState,
            SupermarketListIntent.LoadSupermarketList(isSelectionMode = true)
        )

        assertTrue(newState.isLoading)
        assertTrue(newState.isSelectionMode)
        assertNull(newState.loadError)
    }

    @Test
    fun `LoadSupermarketsResult Success updates supermarkets list`() {
        val initialState = SupermarketListUiState(isLoading = true)
        val supermarkets = listOf(
            Supermarket(id = "s1", name = "Market 1", logoUri = "", mapsLink = "")
        )
        val newState = SupermarketListReducer.reduce(
            initialState,
            SupermarketListIntent.LoadSupermarketsResult.Success(supermarkets)
        )

        assertFalse(newState.isLoading)
        assertEquals(supermarkets, newState.supermarkets)
        assertNull(newState.loadError)
    }

    @Test
    fun `LoadSupermarketsResult Failure updates loadError`() {
        val initialState = SupermarketListUiState(isLoading = true)
        val error = AppError.Unknown(Exception())
        val newState = SupermarketListReducer.reduce(
            initialState,
            SupermarketListIntent.LoadSupermarketsResult.Failure(error)
        )

        assertFalse(newState.isLoading)
        assertEquals(error, newState.loadError)
    }

    @Test
    fun `Other intents keep state unchanged`() {
        val initialState = SupermarketListUiState()
        assertEquals(initialState, SupermarketListReducer.reduce(initialState, SupermarketListIntent.NavigateBack))
        assertEquals(
            initialState,
            SupermarketListReducer.reduce(initialState, SupermarketListIntent.AddSupermarketClicked)
        )
        assertEquals(
            initialState,
            SupermarketListReducer.reduce(initialState, SupermarketListIntent.SupermarketClicked("s1"))
        )
    }
}
