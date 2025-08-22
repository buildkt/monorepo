package com.fabrik.form.billinginfo

import com.fabrik.mvi.Reducer

val billingInfoReducer = Reducer<BillingInfoUiState, BillingInfoIntent, BillingInfoSideEffect> { state, intent, throwSideEffect ->
    when (intent) {
        is BillingInfoIntent.FirstNameChanged -> state.copy(firstName = intent.value, firstNameError = null)
        is BillingInfoIntent.LastNameChanged -> state.copy(lastName = intent.value, lastNameError = null)
        is BillingInfoIntent.AddressChanged -> state.copy(address = intent.value, addressError = null)
        is BillingInfoIntent.CityChanged -> state.copy(city = intent.value, cityError = null)
        is BillingInfoIntent.ZipChanged -> state.copy(zip = intent.value, zipError = null)
        BillingInfoIntent.Submit -> state.copy(isLoading = true, error = null)
        BillingInfoIntent.Saved -> BillingInfoUiState()
        is BillingInfoIntent.SaveFailed -> state.copy(isLoading = false, error = intent.error)
    }
}