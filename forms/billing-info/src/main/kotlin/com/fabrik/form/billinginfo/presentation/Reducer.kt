package com.fabrik.form.billinginfo.presentation

import com.fabrik.form.billinginfo.BillingInfoAddressRoute
import com.fabrik.form.billinginfo.presentation.BillingInfoIntent.CompleteAddressForm
import com.fabrik.form.billinginfo.presentation.BillingInfoIntent.FirstNameChanged
import com.fabrik.form.billinginfo.presentation.BillingInfoIntent.FirstNameValidationError
import com.fabrik.form.billinginfo.presentation.BillingInfoIntent.LastNameChanged
import com.fabrik.form.billinginfo.presentation.BillingInfoIntent.LastNameValidationError
import com.fabrik.form.billinginfo.presentation.BillingInfoIntent.SaveFailed
import com.fabrik.form.billinginfo.presentation.BillingInfoIntent.Saved
import com.fabrik.form.billinginfo.presentation.BillingInfoIntent.Submit
import com.fabrik.mvi.NavigationSideEffect
import com.fabrik.mvi.Reducer

class BillingInfoReducer: Reducer<BillingInfoUiState, BillingInfoIntent>() {

    override fun BillingInfoUiState.reduce(intent: BillingInfoIntent) = when (intent) {
        is FirstNameChanged -> copy(
            firstName = intent.value,
            firstNameError = null
        )
        is FirstNameValidationError -> copy(
            firstNameError = intent.error
        )
        is LastNameChanged -> copy(
            lastName = intent.value,
            lastNameError = null
        )
        is LastNameValidationError -> copy(
            lastNameError = intent.error
        )
        is CompleteAddressForm -> copy(
            isLoading = false,
            error = null
        )
        is Submit -> copy(
            isLoading = true,
            error = null
        )
        is Saved -> BillingInfoUiState(
        )
        is SaveFailed -> copy(
            isLoading = false,
            error = intent.error
        )
    }

    override fun sideEffect(state: BillingInfoUiState, intent: BillingInfoIntent) = when (intent) {
        is FirstNameChanged -> ValidateName
        is LastNameChanged -> ValidateLasName
        is CompleteAddressForm -> NavigationSideEffect(route = BillingInfoAddressRoute)
        Submit -> SubmitBillingInfo
        else -> null
    }
}