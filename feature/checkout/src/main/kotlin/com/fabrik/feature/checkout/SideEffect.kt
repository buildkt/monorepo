package com.fabrik.feature.checkout

import com.fabrik.mvi.sideEffect
import com.fabrik.mvi.SideEffect
import com.fabrik.mvi.SideEffects
import com.fabrik.mvi.android.NavigationEvent
import com.fabrik.mvi.android.navigationSideEffect
import com.fabrik.mvi.noOpSideEffect
import kotlinx.coroutines.delay

fun loadCheckoutData(restaurantId: String): SideEffect<CheckoutUiState, CheckoutIntent> = sideEffect { _, _ ->
    // Simulate a network call
    delay(timeMillis = 1000)

    // In a real app, you would fetch this data from a repository
    val dummyData = CheckoutUiState(
        isLoading = false,
        restaurantName = "KFC",
        restaurantLogoUrl = "https://example.com/kfc_logo.png",
        restaurantItemCount = 2,
        deliveryAddress = "Ilpendamstraat 10",
        phoneNumber = "+31 6 20951908",
        deliveryTime = "2:30 PM - 2:53 PM",
        subtotal = "€36.96",
        marketplaceFee = "€1.49",
        total = "€38.45",
        paymentMethod = "iDEAL",
        paymentMethodLogoUrl = "https://example.com/ideal_logo.png"
    )
    CheckoutIntent.CheckoutInfoLoaded(dummyData)
}
