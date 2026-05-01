package com.buildkt.feature.address.presentation.edit

import com.buildkt.feature.address.domain.Address
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class EditAddressReducerTest {

    private val reducer = EditAddressReducer

    private val address = Address(id = 5L, street = "S", city = "C", zip = "Z", country = "US")

    @Test
    fun `LoadAddress sets loading and addressId`() {
        val initial = EditAddressUiState(isLoading = false)

        val next = reducer.reduce(initial, EditAddressIntent.LoadAddress(5L))

        assertTrue(next.isLoading)
        assertEquals(5L, next.addressId)
    }

    @Test
    fun `LoadAddressResult Success clears loading and fills fields`() {
        val initial = EditAddressUiState(isLoading = true)

        val next = reducer.reduce(initial, EditAddressIntent.LoadAddressResult.Success(address))

        assertFalse(next.isLoading)
        assertEquals("S", next.street)
        assertEquals("C", next.city)
        assertEquals("Z", next.zip)
        assertEquals("US", next.country)
    }

    @Test
    fun `LoadAddressResult Failure clears loading and sets saveErrorMessage`() {
        val initial = EditAddressUiState(isLoading = true)

        val next = reducer.reduce(initial, EditAddressIntent.LoadAddressResult.Failure("missing"))

        assertFalse(next.isLoading)
        assertEquals("missing", next.saveErrorMessage)
    }

    @Test
    fun `EditAddress sets loading and clears save error`() {
        val initial = EditAddressUiState(isLoading = false, saveErrorMessage = "old")

        val next = reducer.reduce(initial, EditAddressIntent.EditAddress)

        assertTrue(next.isLoading)
        assertNull(next.saveErrorMessage)
    }

    @Test
    fun `EditAddressResult Success clears loading`() {
        val initial = EditAddressUiState(isLoading = true)

        val next = reducer.reduce(initial, EditAddressIntent.EditAddressResult.Success)

        assertFalse(next.isLoading)
    }

    @Test
    fun `EditAddressResult Failure clears loading and sets message`() {
        val initial = EditAddressUiState(isLoading = true)

        val next = reducer.reduce(initial, EditAddressIntent.EditAddressResult.Failure("fail"))

        assertFalse(next.isLoading)
        assertEquals("fail", next.saveErrorMessage)
    }

    @Test
    fun `StreetChanged updates street`() {
        val next = reducer.reduce(EditAddressUiState(), EditAddressIntent.StreetChanged("new"))

        assertEquals("new", next.street)
    }

    @Test
    fun `BackClicked does not change state`() {
        val initial = EditAddressUiState(street = "x")

        assertEquals(initial, reducer.reduce(initial, EditAddressIntent.BackClicked))
    }
}
