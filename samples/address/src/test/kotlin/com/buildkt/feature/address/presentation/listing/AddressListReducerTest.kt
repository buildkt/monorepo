package com.buildkt.feature.address.presentation.listing

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.coroutines.flow.flowOf

class AddressListReducerTest {

    private val reducer = AddressListReducer

    @Test
    fun `PaneLaunched sets isLoading to true`() {
        val initial = AddressListUiState(isLoading = false)

        val next = reducer.reduce(initial, AddressListIntent.PaneLaunched)

        assertTrue(next.isLoading)
    }

    @Test
    fun `LoadAddressesResult Success clears loading and assigns addresses flow`() {
        val initial = AddressListUiState(isLoading = true, error = "old")
        val flow = flowOf(emptyList<AddressListUiState.AddressItem>())

        val next = reducer.reduce(initial, AddressListIntent.LoadAddressesResult.Success(flow))

        assertFalse(next.isLoading)
        assertEquals(flow, next.addresses)
        assertEquals("old", next.error)
    }

    @Test
    fun `LoadAddressesResult Failure clears loading and sets error`() {
        val initial = AddressListUiState(isLoading = true)

        val next = reducer.reduce(initial, AddressListIntent.LoadAddressesResult.Failure("boom"))

        assertFalse(next.isLoading)
        assertEquals("boom", next.error)
    }

    @Test
    fun `navigation intents do not change state`() {
        val initial = AddressListUiState()

        assertEquals(initial, reducer.reduce(initial, AddressListIntent.BackClicked))
        assertEquals(initial, reducer.reduce(initial, AddressListIntent.AddNewAddress))
        assertEquals(initial, reducer.reduce(initial, AddressListIntent.AddressSelected(1L)))
        assertEquals(initial, reducer.reduce(initial, AddressListIntent.EditAddress(2L)))
    }
}
