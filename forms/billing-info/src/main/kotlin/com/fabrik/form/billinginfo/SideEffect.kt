package com.fabrik.form.billinginfo

import com.fabrik.form.billinginfo.BillingInfoIntent.AddressChanged
import com.fabrik.form.billinginfo.BillingInfoIntent.CityChanged
import com.fabrik.form.billinginfo.BillingInfoIntent.FirstNameChanged
import com.fabrik.form.billinginfo.BillingInfoIntent.LastNameChanged
import com.fabrik.form.billinginfo.BillingInfoIntent.SaveFailed
import com.fabrik.form.billinginfo.BillingInfoIntent.Saved
import com.fabrik.form.billinginfo.BillingInfoIntent.Submit
import com.fabrik.form.billinginfo.BillingInfoIntent.ZipChanged
import com.fabrik.mvi.SideEffect

val ValidateBillingInfo = SideEffect<BillingInfoUiState, BillingInfoIntent> { state ->
    val errors = mutableListOf<BillingInfoIntent>()
    if (state.firstName.isBlank()) errors += FirstNameChanged(state.firstName)
    if (state.lastName.isBlank()) errors += LastNameChanged(state.lastName)
    if (state.address.isBlank()) errors += AddressChanged(state.address)
    if (state.city.isBlank()) errors += CityChanged(state.city)
    if (state.zip.isBlank()) errors += ZipChanged(state.zip)

    errors.firstOrNull() ?: Submit
}

val SubmitBillingInfo = SideEffect<BillingInfoUiState, BillingInfoIntent> { state ->
    kotlinx.coroutines.delay(1000) // Simulate delay

    if (state.firstName == "Error") SaveFailed("Something went wrong") else Saved
}
