package com.buildkt.feature.product.presentation.detail

import com.buildkt.feature.product.domain.Product
import java.math.BigDecimal
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ProductDetailReducerTest {

    private val product = Product(
        id = 1L,
        name = "P",
        description = "D",
        price = BigDecimal.ONE,
        imageUrl = "",
    )

    @Test
    fun `PaneLaunched sets isLoading`() {
        val initial = ProductDetailUiState(isLoading = false)

        val next = productDetailReducer.reduce(initial, ProductDetailIntent.PaneLaunched(1L))

        assertTrue(next.isLoading)
    }

    @Test
    fun `LoadSuccess clears loading and sets product`() {
        val initial = ProductDetailUiState(isLoading = true)

        val next = productDetailReducer.reduce(initial, ProductDetailIntent.LoadSuccess(product))

        assertFalse(next.isLoading)
        assertEquals(product, next.product)
    }

    @Test
    fun `LoadFailure clears loading`() {
        val initial = ProductDetailUiState(isLoading = true, product = product)

        val next = productDetailReducer.reduce(initial, ProductDetailIntent.LoadFailure("e"))

        assertFalse(next.isLoading)
    }

    @Test
    fun `DeleteClicked sets isLoading`() {
        val initial = ProductDetailUiState(isLoading = false)

        val next = productDetailReducer.reduce(initial, ProductDetailIntent.DeleteClicked(1L))

        assertTrue(next.isLoading)
    }

    @Test
    fun `DeleteSuccess clears loading`() {
        val initial = ProductDetailUiState(isLoading = true)

        val next = productDetailReducer.reduce(initial, ProductDetailIntent.DeleteSuccess)

        assertFalse(next.isLoading)
    }

    @Test
    fun `DeleteFailure clears loading`() {
        val initial = ProductDetailUiState(isLoading = true)

        val next = productDetailReducer.reduce(initial, ProductDetailIntent.DeleteFailure("x"))

        assertFalse(next.isLoading)
    }

    @Test
    fun `BackClicked and EditClicked do not change state`() {
        val initial = ProductDetailUiState(product = product, isLoading = false)

        assertEquals(initial, productDetailReducer.reduce(initial, ProductDetailIntent.BackClicked))
        assertEquals(initial, productDetailReducer.reduce(initial, ProductDetailIntent.EditClicked(1L)))
    }
}
