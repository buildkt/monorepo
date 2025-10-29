package com.fabrik.form.billinginfo.presentation

import com.fabrik.form.billinginfo.presentation.BillingInfoIntent.FirstNameValidationError
import com.fabrik.form.billinginfo.presentation.BillingInfoIntent.LastNameValidationError
import com.fabrik.form.billinginfo.presentation.BillingInfoIntent.SaveFailed
import com.fabrik.mvi.SideEffect
import kotlinx.coroutines.delay

val ValidateName = SideEffect<BillingInfoUiState, BillingInfoIntent> { state ->
    val firstName = state.firstName

    if (firstName.length <= 2) FirstNameValidationError(error = "Invalid name")
    else null
}

val ValidateLasName = SideEffect<BillingInfoUiState, BillingInfoIntent> { state ->
    val lastName = state.lastName

    if (lastName.length <= 2) LastNameValidationError(error = "Invalid last name")
    else null
}

val SubmitBillingInfo = SideEffect<BillingInfoUiState, BillingInfoIntent> { state ->
    delay(1000) // Simulate delay

    if (state.firstName == "Error") SaveFailed(error = "Something went wrong")
    else BillingInfoIntent.Saved
}
