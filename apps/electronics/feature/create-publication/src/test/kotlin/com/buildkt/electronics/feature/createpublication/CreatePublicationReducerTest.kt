package com.buildkt.electronics.feature.createpublication

import com.buildkt.electronics.domain.ProductCategory
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class CreatePublicationReducerTest {

    private val reducer = CreatePublicationReducer

    @Test
    fun `NameChanged updates name and clears nameError`() {
        val initial = CreatePublicationUiState(name = "", nameError = "bad")

        val next = reducer.reduce(initial, CreatePublicationIntent.NameChanged("Item"))

        assertEquals("Item", next.name)
        assertNull(next.nameError)
    }

    @Test
    fun `NameValidationResult sets nameError`() {
        val initial = CreatePublicationUiState()

        val next = reducer.reduce(initial, CreatePublicationIntent.NameValidationResult("Required"))

        assertEquals("Required", next.nameError)
    }

    @Test
    fun `DescriptionChanged updates description and clears descriptionError`() {
        val initial = CreatePublicationUiState(description = "", descriptionError = "bad")

        val next = reducer.reduce(initial, CreatePublicationIntent.DescriptionChanged("Desc"))

        assertEquals("Desc", next.description)
        assertNull(next.descriptionError)
    }

    @Test
    fun `DescriptionValidationResult sets descriptionError`() {
        val initial = CreatePublicationUiState()

        val next = reducer.reduce(initial, CreatePublicationIntent.DescriptionValidationResult("Too short"))

        assertEquals("Too short", next.descriptionError)
    }

    @Test
    fun `PriceChanged updates price and clears priceError`() {
        val initial = CreatePublicationUiState(price = "", priceError = "bad")

        val next = reducer.reduce(initial, CreatePublicationIntent.PriceChanged("19.99"))

        assertEquals("19.99", next.price)
        assertNull(next.priceError)
    }

    @Test
    fun `PriceValidationResult sets priceError`() {
        val initial = CreatePublicationUiState()

        val next = reducer.reduce(initial, CreatePublicationIntent.PriceValidationResult("Invalid"))

        assertEquals("Invalid", next.priceError)
    }

    @Test
    fun `CategorySelected updates category and clears categoryError`() {
        val initial = CreatePublicationUiState(categoryError = "Pick one")

        val next = reducer.reduce(initial, CreatePublicationIntent.CategorySelected(ProductCategory.LAPTOP))

        assertEquals(ProductCategory.LAPTOP, next.selectedCategory)
        assertNull(next.categoryError)
    }

    @Test
    fun `ImageUrlChanged updates imageUrl`() {
        val initial = CreatePublicationUiState()

        val next = reducer.reduce(initial, CreatePublicationIntent.ImageUrlChanged("https://img"))

        assertEquals("https://img", next.imageUrl)
    }

    @Test
    fun `PublishClicked sets isLoading`() {
        val initial = CreatePublicationUiState(isLoading = false)

        val next = reducer.reduce(initial, CreatePublicationIntent.PublishClicked)

        assertTrue(next.isLoading)
    }

    @Test
    fun `PublishResult Success clears loading and sets isPublished`() {
        val initial = CreatePublicationUiState(isLoading = true)

        val next = reducer.reduce(initial, CreatePublicationIntent.PublishResult.Success)

        assertFalse(next.isLoading)
        assertTrue(next.isPublished)
    }

    @Test
    fun `PublishResult Failure clears loading and sets error`() {
        val initial = CreatePublicationUiState(isLoading = true)

        val next = reducer.reduce(initial, CreatePublicationIntent.PublishResult.Failure("Failed"))

        assertFalse(next.isLoading)
        assertEquals("Failed", next.error)
    }

    @Test
    fun `no-op intents preserve state`() {
        val initial = CreatePublicationUiState(name = "X")

        assertEquals(initial, reducer.reduce(initial, CreatePublicationIntent.PaneLaunched))
        assertEquals(initial, reducer.reduce(initial, CreatePublicationIntent.BackClicked))
        assertEquals(initial, reducer.reduce(initial, CreatePublicationIntent.ListingTabClicked))
        assertEquals(initial, reducer.reduce(initial, CreatePublicationIntent.ProfileTabClicked))
        assertEquals(initial, reducer.reduce(initial, CreatePublicationIntent.RequiresAuth))
    }
}
