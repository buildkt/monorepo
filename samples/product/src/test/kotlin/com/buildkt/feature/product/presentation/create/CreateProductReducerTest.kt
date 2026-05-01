package com.buildkt.feature.product.presentation.create

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class CreateProductReducerTest {

    @Test
    fun `NameChanged updates name`() {
        val next = createProductReducer.reduce(CreateProductUiState(), CreateProductIntent.NameChanged("A"))

        assertEquals("A", next.name)
    }

    @Test
    fun `DescriptionChanged updates description`() {
        val next = createProductReducer.reduce(
            CreateProductUiState(),
            CreateProductIntent.DescriptionChanged("D"),
        )

        assertEquals("D", next.description)
    }

    @Test
    fun `PriceChanged updates price`() {
        val next = createProductReducer.reduce(CreateProductUiState(), CreateProductIntent.PriceChanged("10"))

        assertEquals("10", next.price)
    }

    @Test
    fun `NameValidationError sets nameError`() {
        val next = createProductReducer.reduce(
            CreateProductUiState(),
            CreateProductIntent.NameValidationError("bad"),
        )

        assertEquals("bad", next.nameError)
    }

    @Test
    fun `SaveClicked sets isSaving`() {
        val next = createProductReducer.reduce(CreateProductUiState(), CreateProductIntent.SaveClicked)

        assertTrue(next.isSaving)
    }

    @Test
    fun `SaveResult Success clears isSaving`() {
        val initial = CreateProductUiState(isSaving = true)

        val next = createProductReducer.reduce(initial, CreateProductIntent.SaveResult.Success)

        assertFalse(next.isSaving)
    }

    @Test
    fun `SaveResult Failure clears isSaving`() {
        val initial = CreateProductUiState(isSaving = true)

        val next = createProductReducer.reduce(initial, CreateProductIntent.SaveResult.Failure("err"))

        assertFalse(next.isSaving)
    }

    @Test
    fun `BackClicked does not change state`() {
        val initial = CreateProductUiState(name = "x")

        assertEquals(initial, createProductReducer.reduce(initial, CreateProductIntent.BackClicked))
    }
}
