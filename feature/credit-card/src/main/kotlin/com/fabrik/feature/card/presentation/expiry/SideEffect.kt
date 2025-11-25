package com.fabrik.feature.card.expiry


import com.fabrik.feature.card.domain.ExpiryDateValidator
import com.fabrik.mvi.sideEffect

fun ValidateExpiry(expiryDateValidator: ExpiryDateValidator = ExpiryDateValidator()) = sideEffect<ExpiryUiState, ExpiryIntent> { state, _ ->
    val error = expiryDateValidator.validate(expiry = state.input.value)

    ExpiryIntent.ExpiryValidated(error)
}
