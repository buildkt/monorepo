package com.buildkt.feature.address.presentation.create

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class CreateAddressReducerTest {

    private val reducer = CreateAddressReducer

    @Test
    fun `StreetChanged updates street`() {
        val next = reducer.reduce(CreateAddressUiState(), CreateAddressIntent.StreetChanged("1 Oak"))

        assertEquals("1 Oak", next.street)
    }

    @Test
    fun `CityChanged updates city`() {
        val next = reducer.reduce(CreateAddressUiState(), CreateAddressIntent.CityChanged("NYC"))

        assertEquals("NYC", next.city)
    }

    @Test
    fun `ZipChanged updates zip`() {
        val next = reducer.reduce(CreateAddressUiState(), CreateAddressIntent.ZipChanged("10001"))

        assertEquals("10001", next.zip)
    }

    @Test
    fun `CountryChanged updates country`() {
        val next = reducer.reduce(CreateAddressUiState(), CreateAddressIntent.CountryChanged("US"))

        assertEquals("US", next.country)
    }

    @Test
    fun `StreetValidationError sets streetError`() {
        val next = reducer.reduce(CreateAddressUiState(), CreateAddressIntent.StreetValidationError("Required"))

        assertEquals("Required", next.streetError)
    }

    @Test
    fun `CityValidationError sets cityError`() {
        val next = reducer.reduce(CreateAddressUiState(), CreateAddressIntent.CityValidationError("Bad"))

        assertEquals("Bad", next.cityError)
    }

    @Test
    fun `ZipValidationError sets zipError`() {
        val next = reducer.reduce(CreateAddressUiState(), CreateAddressIntent.ZipValidationError("Bad"))

        assertEquals("Bad", next.zipError)
    }

    @Test
    fun `CountryValidationError sets countryError`() {
        val next = reducer.reduce(CreateAddressUiState(), CreateAddressIntent.CountryValidationError("Bad"))

        assertEquals("Bad", next.countryError)
    }

    @Test
    fun `SaveAddress sets loading and clears save error`() {
        val initial = CreateAddressUiState(isLoading = false, saveErrorMessage = "old")

        val next = reducer.reduce(initial, CreateAddressIntent.SaveAddress)

        assertTrue(next.isLoading)
        assertNull(next.saveErrorMessage)
    }

    @Test
    fun `SaveAddressResult Success clears loading`() {
        val initial = CreateAddressUiState(isLoading = true)

        val next = reducer.reduce(initial, CreateAddressIntent.SaveAddressResult.Success)

        assertFalse(next.isLoading)
    }

    @Test
    fun `SaveAddressResult Failure clears loading and sets message`() {
        val initial = CreateAddressUiState(isLoading = true)

        val next = reducer.reduce(initial, CreateAddressIntent.SaveAddressResult.Failure("db error"))

        assertFalse(next.isLoading)
        assertEquals("db error", next.saveErrorMessage)
    }

    @Test
    fun `BackClicked does not change state`() {
        val initial = CreateAddressUiState(street = "x")

        assertEquals(initial, reducer.reduce(initial, CreateAddressIntent.BackClicked))
    }
}
