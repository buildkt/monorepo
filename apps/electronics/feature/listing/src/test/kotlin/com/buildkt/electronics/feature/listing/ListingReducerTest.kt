package com.buildkt.electronics.feature.listing

import com.buildkt.electronics.domain.ProductCategory
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ListingReducerTest {

    private val reducer = ListingReducer

    private fun product(
        id: String = "1",
        name: String = "Gadget",
        category: ProductCategory = ProductCategory.PHONE,
        isFavorite: Boolean = false,
    ) = ProductUiModel(
        id = id,
        name = name,
        description = "A gadget",
        price = 10.0,
        formattedPrice = "$10",
        imageUrl = "",
        category = category,
        isFavorite = isFavorite,
        createdAtMillis = 100L,
    )

    @Test
    fun `PaneLaunched sets isLoading to true`() {
        val initial = ListingUiState(isLoading = false)

        val next = reducer.reduce(initial, ListingIntent.PaneLaunched)

        assertTrue(next.isLoading)
    }

    @Test
    fun `SearchQueryChanged updates searchQuery`() {
        val initial = ListingUiState()

        val next = reducer.reduce(initial, ListingIntent.SearchQueryChanged("phone"))

        assertEquals("phone", next.searchQuery)
    }

    @Test
    fun `SearchActivated sets isSearchActive`() {
        val initial = ListingUiState(isSearchActive = false)

        val next = reducer.reduce(initial, ListingIntent.SearchActivated)

        assertTrue(next.isSearchActive)
    }

    @Test
    fun `SearchDeactivated clears search and deactivates`() {
        val initial = ListingUiState(isSearchActive = true, searchQuery = "x")

        val next = reducer.reduce(initial, ListingIntent.SearchDeactivated)

        assertFalse(next.isSearchActive)
        assertEquals("", next.searchQuery)
    }

    @Test
    fun `CategorySelected updates selectedCategory`() {
        val initial = ListingUiState()

        val next = reducer.reduce(initial, ListingIntent.CategorySelected(ProductCategory.TV))

        assertEquals(ProductCategory.TV, next.selectedCategory)
    }

    @Test
    fun `SortOptionSelected updates sortOption`() {
        val initial = ListingUiState()

        val next = reducer.reduce(initial, ListingIntent.SortOptionSelected(SortOption.PRICE_LOW_TO_HIGH))

        assertEquals(SortOption.PRICE_LOW_TO_HIGH, next.sortOption)
    }

    @Test
    fun `LoadResult Success clears loading and sets products`() {
        val initial = ListingUiState(isLoading = true, error = "old")
        val items = listOf(product(), product(id = "2"))

        val next = reducer.reduce(initial, ListingIntent.LoadResult.Success(items))

        assertFalse(next.isLoading)
        assertEquals(2, next.products.size)
        assertNull(next.error)
    }

    @Test
    fun `LoadResult Failure clears loading and sets error`() {
        val initial = ListingUiState(isLoading = true)

        val next = reducer.reduce(initial, ListingIntent.LoadResult.Failure("timeout"))

        assertFalse(next.isLoading)
        assertEquals("timeout", next.error)
    }

    @Test
    fun `FavoriteToggleResult updates matching product`() {
        val p1 = product(id = "a", isFavorite = false)
        val p2 = product(id = "b", isFavorite = false)
        val initial = ListingUiState(products = listOf(p1, p2))

        val next = reducer.reduce(initial, ListingIntent.FavoriteToggleResult("a", isFavorite = true))

        assertTrue(next.products.first { it.id == "a" }.isFavorite)
        assertFalse(next.products.first { it.id == "b" }.isFavorite)
    }

    @Test
    fun `side-effect-only intents do not change state`() {
        val initial = ListingUiState(products = listOf(product()))

        assertEquals(initial, reducer.reduce(initial, ListingIntent.FavoriteToggled("1")))
        assertEquals(initial, reducer.reduce(initial, ListingIntent.ProductClicked("1")))
        assertEquals(initial, reducer.reduce(initial, ListingIntent.BuyClicked("1")))
        assertEquals(initial, reducer.reduce(initial, ListingIntent.CreatePublicationTabClicked))
        assertEquals(initial, reducer.reduce(initial, ListingIntent.ProfileTabClicked))
    }
}
