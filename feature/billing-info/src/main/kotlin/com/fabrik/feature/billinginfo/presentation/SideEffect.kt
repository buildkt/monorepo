package com.fabrik.feature.billinginfo.presentation

import com.fabrik.mvi.intentSideEffect

val ValidateName = intentSideEffect<BuyerInfoUiState, BuyerInfoIntent> { state, _ ->
    val firstName = state.firstName

    if (firstName.length <= 2) BuyerInfoIntent.FirstNameValidationError(error = "Invalid name")
    else null
}

val ValidateLasName = intentSideEffect<BuyerInfoUiState, BuyerInfoIntent> { state, _ ->
    val lastName = state.lastName

    if (lastName.length <= 2) BuyerInfoIntent.LastNameValidationError(error = "Invalid last name")
    else null
}
