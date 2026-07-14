package com.buildkt.electronics.feature.checkout

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class CheckoutReducerTest {

    private val reducer = CheckoutReducer

    @Test
    fun `LoadCheckoutInfo sets isLoading to true`() {
        val initial = CheckoutUiState(isLoading = false)

        val next = reducer.reduce(initial, CheckoutIntent.LoadCheckoutInfo("p1"))

        assertTrue(next.isLoading)
    }

    @Test
    fun `CheckoutInfoLoaded replaces state with provided uiState`() {
        val initial = CheckoutUiState(isLoading = true, productName = "old")
        val loaded = CheckoutUiState(
            isLoading = false,
            productName = "Phone",
            productImageUrl = "url",
            productPrice = "$99",
            deliveryAddress = "1 Main",
            phoneNumber = "555",
            deliveryTime = "Tomorrow",
            subtotal = "$90",
            serviceFee = "$5",
            total = "$95",
            paymentMethod = "Card",
        )

        val next = reducer.reduce(initial, CheckoutIntent.CheckoutInfoLoaded(loaded))

        assertEquals(loaded, next)
    }

    @Test
    fun `CheckoutInfoLoadFailed clears loading and sets error`() {
        val initial = CheckoutUiState(isLoading = true)

        val next = reducer.reduce(initial, CheckoutIntent.CheckoutInfoLoadFailed)

        assertFalse(next.isLoading)
        assertEquals("Failed to load checkout information", next.error)
    }

    @Test
    fun `PlaceOrderClicked sets isLoading to true`() {
        val initial = CheckoutUiState(isLoading = false)

        val next = reducer.reduce(initial, CheckoutIntent.PlaceOrderClicked)

        assertTrue(next.isLoading)
    }

    @Test
    fun `PlaceOrderResult Success clears loading and marks order placed`() {
        val initial = CheckoutUiState(isLoading = true)

        val next = reducer.reduce(initial, CheckoutIntent.PlaceOrderResult.Success)

        assertFalse(next.isLoading)
        assertTrue(next.isOrderPlaced)
    }

    @Test
    fun `PlaceOrderResult Failure clears loading and sets error`() {
        val initial = CheckoutUiState(isLoading = true)

        val next = reducer.reduce(initial, CheckoutIntent.PlaceOrderResult.Failure("Card declined"))

        assertFalse(next.isLoading)
        assertEquals("Card declined", next.error)
    }

    @Test
    fun `navigation intents do not change state`() {
        val initial = CheckoutUiState(productName = "X")

        assertEquals(initial, reducer.reduce(initial, CheckoutIntent.BackClicked))
        assertEquals(initial, reducer.reduce(initial, CheckoutIntent.AddressClicked))
        assertEquals(initial, reducer.reduce(initial, CheckoutIntent.PhoneNumberClicked))
        assertEquals(initial, reducer.reduce(initial, CheckoutIntent.DeliveryTimeClicked))
        assertEquals(initial, reducer.reduce(initial, CheckoutIntent.PaymentMethodClicked))
    }
}
