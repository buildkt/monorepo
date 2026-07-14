package com.buildkt.electronics.feature.detail

import com.buildkt.electronics.domain.ProductCategory
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class DetailReducerTest {

    private val reducer = DetailReducer

    private val product = ProductDetailUiModel(
        id = "1",
        name = "Phone",
        description = "Smart",
        price = 99.0,
        formattedPrice = "$99",
        imageUrl = "",
        category = ProductCategory.PHONE,
        categoryDisplayName = "Phones",
        sellerName = "Seller",
        isFavorite = false,
    )

    @Test
    fun `PaneLaunched sets isLoading to true`() {
        val initial = DetailUiState(isLoading = false)

        val next = reducer.reduce(initial, DetailIntent.PaneLaunched("1"))

        assertTrue(next.isLoading)
    }

    @Test
    fun `LoadResult Success clears loading and sets product`() {
        val initial = DetailUiState(isLoading = true, error = "old")

        val next = reducer.reduce(initial, DetailIntent.LoadResult.Success(product))

        assertFalse(next.isLoading)
        assertEquals(product, next.product)
        assertNull(next.error)
    }

    @Test
    fun `LoadResult Failure clears loading and sets error`() {
        val initial = DetailUiState(isLoading = true)

        val next = reducer.reduce(initial, DetailIntent.LoadResult.Failure("Not found"))

        assertFalse(next.isLoading)
        assertEquals("Not found", next.error)
    }

    @Test
    fun `FavoriteToggleResult updates favorite on product`() {
        val initial = DetailUiState(product = product)

        val next = reducer.reduce(initial, DetailIntent.FavoriteToggleResult(isFavorite = true))

        assertEquals(true, next.product?.isFavorite)
    }

    @Test
    fun `FavoriteToggleResult leaves product null when no product`() {
        val initial = DetailUiState(product = null)

        val next = reducer.reduce(initial, DetailIntent.FavoriteToggleResult(isFavorite = true))

        assertNull(next.product)
    }

    @Test
    fun `navigation intents do not change state`() {
        val initial = DetailUiState(product = product)

        assertEquals(initial, reducer.reduce(initial, DetailIntent.BackClicked))
        assertEquals(initial, reducer.reduce(initial, DetailIntent.FavoriteToggled))
        assertEquals(initial, reducer.reduce(initial, DetailIntent.BuyClicked))
        assertEquals(initial, reducer.reduce(initial, DetailIntent.ContactSellerClicked))
    }
}
