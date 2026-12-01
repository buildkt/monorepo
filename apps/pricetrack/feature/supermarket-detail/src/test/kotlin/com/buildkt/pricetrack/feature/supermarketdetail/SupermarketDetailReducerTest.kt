package com.buildkt.pricetrack.feature.supermarketdetail

import com.buildkt.pricetrack.domain.AppError
import com.buildkt.pricetrack.domain.Supermarket
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class SupermarketDetailReducerTest {

    @Test
    fun `LoadSupermarket intent sets loading state`() {
        val initialState = SupermarketDetailUiState()
        val intent = SupermarketDetailIntent.LoadSupermarket(supermarketId = "123")

        val newState = SupermarketDetailReducer.reduce(initialState, intent)

        assertTrue(newState.isLoading)
        assertEquals("123", newState.supermarketId)
        assertNull(newState.loadError)
    }

    @Test
    fun `LoadSupermarketResult Success updates state with supermarket`() {
        val initialState = SupermarketDetailUiState(isLoading = true)
        val supermarket = Supermarket(id = "123", name = "Test", logoUri = "", mapsLink = "")
        val intent = SupermarketDetailIntent.LoadSupermarketResult.Success(supermarket)

        val newState = SupermarketDetailReducer.reduce(initialState, intent)

        assertFalse(newState.isLoading)
        assertEquals(supermarket, newState.supermarket)
    }

    @Test
    fun `LoadSupermarketResult Failure updates state with error`() {
        val initialState = SupermarketDetailUiState(isLoading = true)
        val error = AppError.Unknown(Exception())
        val intent = SupermarketDetailIntent.LoadSupermarketResult.Failure(error)

        val newState = SupermarketDetailReducer.reduce(initialState, intent)

        assertFalse(newState.isLoading)
        assertEquals(error, newState.loadError)
    }

    @Test
    fun `DeleteSupermarketResult Failure updates state with error`() {
        val initialState = SupermarketDetailUiState()
        val error = AppError.Unknown(Exception())
        val intent = SupermarketDetailIntent.DeleteSupermarketResult.Failure(error)

        val newState = SupermarketDetailReducer.reduce(initialState, intent)

        assertEquals(error, newState.loadError)
    }

    @Test
    fun `Other intents keep state unchanged`() {
        val initialState = SupermarketDetailUiState()
        assertEquals(initialState, SupermarketDetailReducer.reduce(initialState, SupermarketDetailIntent.NavigateBack))
        assertEquals(
            initialState,
            SupermarketDetailReducer.reduce(initialState, SupermarketDetailIntent.EditSupermarket)
        )
        assertEquals(
            initialState,
            SupermarketDetailReducer.reduce(initialState, SupermarketDetailIntent.DeleteSupermarket)
        )
        assertEquals(initialState, SupermarketDetailReducer.reduce(initialState, SupermarketDetailIntent.OpenMap))
        assertEquals(
            initialState,
            SupermarketDetailReducer.reduce(
                initialState,
                SupermarketDetailIntent.DeleteSupermarketResult.Success("123")
            )
        )
    }
}
