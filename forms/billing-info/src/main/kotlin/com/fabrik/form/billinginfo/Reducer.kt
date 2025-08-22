package com.fabrik.form.billinginfo

import com.fabrik.mvi.Reducer
import com.fabrik.mvi.toReducerResult

val BillingInfoReducer = Reducer<BillingInfoUiState, BillingInfoIntent> { state, intent ->
    when (intent) {
        is BillingInfoIntent.FirstNameChanged -> state.copy(
            firstName = intent.value,
            firstNameError = null
        ).toReducerResult(sideEffect = ValidateBillingInfo)

        is BillingInfoIntent.LastNameChanged -> state.copy(
            lastName = intent.value,
            lastNameError = null
        ).toReducerResult(sideEffect = ValidateBillingInfo)

        is BillingInfoIntent.AddressChanged -> state.copy(
            address = intent.value,
            addressError = null
        ).toReducerResult(sideEffect = ValidateBillingInfo)

        is BillingInfoIntent.CityChanged -> state.copy(
            city = intent.value,
            cityError = null
        ).toReducerResult(sideEffect = ValidateBillingInfo)

        is BillingInfoIntent.ZipChanged -> state.copy(
            zip = intent.value,
            zipError = null
        ).toReducerResult(sideEffect = ValidateBillingInfo)

        BillingInfoIntent.Submit -> state.copy(
            isLoading = true,
            error = null
        ).toReducerResult(sideEffect = SubmitBillingInfo)

        BillingInfoIntent.Saved -> BillingInfoUiState().toReducerResult()

        is BillingInfoIntent.SaveFailed -> state.copy(
            isLoading = false,
            error = intent.error
        ).toReducerResult()
    }
}