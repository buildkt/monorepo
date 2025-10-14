package com.fabrik.form.billinginfo

import com.fabrik.mvi.Reducer
import com.fabrik.mvi.SideEffect
import kotlin.error

class BillingInfoReducer: Reducer<BillingInfoUiState, BillingInfoIntent>() {

    override fun BillingInfoUiState.reduce(intent: BillingInfoIntent) = when (intent) {
        is BillingInfoIntent.FirstNameChanged -> copy(
            firstName = intent.value,
            firstNameError = null
        )
        is BillingInfoIntent.LastNameChanged -> copy(
            lastName = intent.value,
            lastNameError = null
        )
        is BillingInfoIntent.AddressChanged -> copy(
            address = intent.value,
            addressError = null
        )
        is BillingInfoIntent.CityChanged -> copy(
            city = intent.value,
            cityError = null
        )
        is BillingInfoIntent.ZipChanged -> copy(
            zip = intent.value,
            zipError = null
        )
        BillingInfoIntent.Submit -> copy(
            isLoading = true,
            error = null
        )
        BillingInfoIntent.Saved -> BillingInfoUiState()
        is BillingInfoIntent.SaveFailed -> copy(
            isLoading = false,
            error = intent.error
        )
    }

    override fun sideEffect(state: BillingInfoUiState, intent: BillingInfoIntent) = when (intent) {
        is BillingInfoIntent.FirstNameChanged -> ValidateBillingInfo
        is BillingInfoIntent.LastNameChanged -> ValidateBillingInfo
        is BillingInfoIntent.AddressChanged -> ValidateBillingInfo
        is BillingInfoIntent.CityChanged -> ValidateBillingInfo
        is BillingInfoIntent.ZipChanged -> ValidateBillingInfo
        BillingInfoIntent.Submit -> SubmitBillingInfo
        else -> null
    }
}