package com.buildkt.feature.featurea

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class CreateFeatureReducerTest {

    private val reducer = CreateFeatureReducer

    @Test
    fun `Field1Changed updates field and clears field1Error`() {
        val initialState = CreateFeatureUiState(field1 = "", field1Error = "Required")

        val newState = reducer.reduce(initialState, CreateFeatureIntent.Field1Changed("hello"))

        assertEquals("hello", newState.field1)
        assertNull(newState.field1Error)
    }

    @Test
    fun `Field1ValidationResult sets field1Error`() {
        val initialState = CreateFeatureUiState(field1 = "x")

        val newState = reducer.reduce(
            initialState,
            CreateFeatureIntent.Field1ValidationResult("Too short"),
        )

        assertEquals("Too short", newState.field1Error)
    }

    @Test
    fun `SaveDomain sets isSaving and clears error`() {
        val initialState = CreateFeatureUiState(isSaving = false, error = "old")

        val newState = reducer.reduce(initialState, CreateFeatureIntent.SaveDomain)

        assertTrue(newState.isSaving)
        assertNull(newState.error)
    }

    @Test
    fun `SaveDomainResult Success clears isSaving`() {
        val initialState = CreateFeatureUiState(isSaving = true)

        val newState = reducer.reduce(initialState, CreateFeatureIntent.SaveDomainResult.Success)

        assertFalse(newState.isSaving)
    }

    @Test
    fun `SaveDomainResult Failure clears isSaving and sets error`() {
        val initialState = CreateFeatureUiState(isSaving = true)

        val newState = reducer.reduce(
            initialState,
            CreateFeatureIntent.SaveDomainResult.Failure("Network error"),
        )

        assertFalse(newState.isSaving)
        assertEquals("Network error", newState.error)
    }

    @Test
    fun `BackClicked does not change state`() {
        val initialState = CreateFeatureUiState(field1 = "a")

        val newState = reducer.reduce(initialState, CreateFeatureIntent.BackClicked)

        assertEquals(initialState, newState)
    }
}
