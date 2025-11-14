package com.fabrik.feature.billinginfo

import com.fabrik.mvi.SideEffect

val NoOpSideEffect = SideEffect<BuyerInfoUiState, BuyerInfoIntent> { null }

val ValidateName = SideEffect<BuyerInfoUiState, BuyerInfoIntent> { state ->
    val firstName = state.firstName

    if (firstName.length <= 2) BuyerInfoIntent.FirstNameValidationError(error = "Invalid name")
    else null
}

val ValidateLasName = SideEffect<BuyerInfoUiState, BuyerInfoIntent> { state ->
    val lastName = state.lastName

    if (lastName.length <= 2) BuyerInfoIntent.LastNameValidationError(error = "Invalid last name")
    else null
}
