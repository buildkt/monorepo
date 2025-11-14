package com.fabrik.feature.card.expiry


import com.fabrik.feature.card.ExpiryDateValidator
import com.fabrik.mvi.SideEffect

val NoOpSideEffect = SideEffect<ExpiryUiState, ExpiryIntent> { null }

fun ValidateExpiry(expiryDateValidator: ExpiryDateValidator = ExpiryDateValidator()) = SideEffect<ExpiryUiState, ExpiryIntent> { state ->
    val error = expiryDateValidator.validate(expiry = state.input.value)

    ExpiryIntent.ExpiryValidated(error)
}
