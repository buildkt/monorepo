package com.buildkt.pricetrack.feature.productdetail

import com.buildkt.pricetrack.domain.AppError
import com.buildkt.pricetrack.domain.PriceWithSupermarket
import com.buildkt.pricetrack.domain.Product
import com.buildkt.pricetrack.domain.ProductPrice
import com.buildkt.pricetrack.domain.Supermarket
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ProductDetailReducerTest {

    @Test
    fun `LoadProduct sets loading state and clears error`() {
        val initialState = ProductDetailUiState(error = AppError.Unknown(Exception()))
        val newState = ProductDetailReducer.reduce(initialState, ProductDetailIntent.LoadProduct("p1"))

        assertTrue(newState.isLoading)
        assertNull(newState.error)
    }

    @Test
    fun `DeleteProduct sets loading state and clears error`() {
        val initialState = ProductDetailUiState(error = AppError.Unknown(Exception()))
        val newState = ProductDetailReducer.reduce(initialState, ProductDetailIntent.DeleteProduct)

        assertTrue(newState.isLoading)
        assertNull(newState.error)
    }

    @Test
    fun `LoadProductResult Success populates state and calculates prices and chart series`() {
        val initialState = ProductDetailUiState(isLoading = true)
        val product = Product(id = "p1", name = "Milk", helperText = "1L", imageUrl = "milk.png")
        val supermarket1 = Supermarket(id = "s1", name = "Market A", logoUri = "", mapsLink = "")
        val supermarket2 = Supermarket(id = "s2", name = "Market B", logoUri = "", mapsLink = "")

        val price1 = PriceWithSupermarket(
            price = ProductPrice(
                id = "pr1",
                productId = "p1",
                supermarketId = "s1",
                amountCents = 150,
                recordedAtMillis = 1000L
            ),
            supermarket = supermarket1
        )
        val price2 = PriceWithSupermarket(
            price = ProductPrice(
                id = "pr2",
                productId = "p1",
                supermarketId = "s1",
                amountCents = 180,
                recordedAtMillis = 2000L
            ),
            supermarket = supermarket1
        )
        val price3 = PriceWithSupermarket(
            price = ProductPrice(
                id = "pr3",
                productId = "p1",
                supermarketId = "s2",
                amountCents = 200,
                recordedAtMillis = 1500L
            ),
            supermarket = supermarket2
        )

        val intent = ProductDetailIntent.LoadProductResult.Success(
            product = product,
            prices = listOf(price1, price2, price3)
        )

        val newState = ProductDetailReducer.reduce(initialState, intent)

        assertFalse(newState.isLoading)
        assertEquals("p1", newState.productId)
        assertEquals("Milk", newState.productName)
        assertEquals("1L", newState.productHelperText)
        assertEquals("milk.png", newState.imageUrl)
        assertEquals(2, newState.prices.size) // Latest price for s1 and s2
        assertEquals(3, newState.allRecordings.size) // Sorted descending by recordedAtMillis
        assertEquals(1000L, newState.chartMinTimestamp)
        assertEquals(1, newState.chartSeries.size) // Only s1 has >1 price point
        assertEquals("s1", newState.chartSeries.first().supermarketId)
        assertNull(newState.error)
    }

    @Test
    fun `LoadProductResult Failure updates error`() {
        val initialState = ProductDetailUiState(isLoading = true)
        val error = AppError.Unknown(Exception())
        val newState = ProductDetailReducer.reduce(
            initialState,
            ProductDetailIntent.LoadProductResult.Failure(error)
        )

        assertFalse(newState.isLoading)
        assertEquals(error, newState.error)
    }

    @Test
    fun `SelectSupermarket sets selected supermarket details`() {
        val initialState = ProductDetailUiState()
        val newState = ProductDetailReducer.reduce(
            initialState,
            ProductDetailIntent.SelectSupermarket("Supermarket A", "logo.png")
        )

        assertEquals("Supermarket A", newState.selectedSupermarketName)
        assertEquals("logo.png", newState.supermarketLogoUrl)
    }

    @Test
    fun `DismissSupermarketSheet clears selectedSupermarketName`() {
        val initialState = ProductDetailUiState(selectedSupermarketName = "Supermarket A")
        val newState = ProductDetailReducer.reduce(initialState, ProductDetailIntent.DismissSupermarketSheet)

        assertNull(newState.selectedSupermarketName)
    }

    @Test
    fun `NavigateBack keeps state unchanged`() {
        val initialState = ProductDetailUiState()
        val newState = ProductDetailReducer.reduce(initialState, ProductDetailIntent.NavigateBack)

        assertEquals(initialState, newState)
    }
}
