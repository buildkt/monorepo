package com.buildkt.feature.product.presentation.edit

import com.buildkt.feature.product.domain.Product
import java.math.BigDecimal
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class EditProductReducerTest {

    private val product = Product(
        id = 1L,
        name = "Old",
        description = "Desc",
        price = BigDecimal("9.99"),
        imageUrl = "u",
    )

    @Test
    fun `PaneLaunched sets isLoading`() {
        val initial = EditProductUiState(isLoading = false)

        val next = editProductReducer.reduce(initial, EditProductIntent.PaneLaunched(1L))

        assertTrue(next.isLoading)
    }

    @Test
    fun `LoadResult Success clears loading and copies product fields`() {
        val initial = EditProductUiState(isLoading = true)

        val next = editProductReducer.reduce(initial, EditProductIntent.LoadResult.Success(product))

        assertFalse(next.isLoading)
        assertEquals(product, next.originalProduct)
        assertEquals("Old", next.name)
        assertEquals("Desc", next.description)
        assertEquals("9.99", next.price)
    }

    @Test
    fun `LoadResult Failure clears loading`() {
        val initial = EditProductUiState(isLoading = true)

        val next = editProductReducer.reduce(initial, EditProductIntent.LoadResult.Failure("x"))

        assertFalse(next.isLoading)
    }

    @Test
    fun `SaveClicked sets isSaving`() {
        val next = editProductReducer.reduce(EditProductUiState(), EditProductIntent.SaveClicked)

        assertTrue(next.isSaving)
    }

    @Test
    fun `SaveResult Success clears isSaving`() {
        val initial = EditProductUiState(isSaving = true)

        val next = editProductReducer.reduce(initial, EditProductIntent.SaveResult.Success)

        assertFalse(next.isSaving)
    }

    @Test
    fun `NameValidationError sets nameError`() {
        val next = editProductReducer.reduce(
            EditProductUiState(),
            EditProductIntent.NameValidationError("e"),
        )

        assertEquals("e", next.nameError)
    }

    @Test
    fun `BackClicked does not change state`() {
        val initial = EditProductUiState(name = "n")

        assertEquals(initial, editProductReducer.reduce(initial, EditProductIntent.BackClicked))
    }
}
