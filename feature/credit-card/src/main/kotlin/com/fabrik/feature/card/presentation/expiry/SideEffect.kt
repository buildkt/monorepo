package com.fabrik.feature.card.expiry


import com.fabrik.feature.card.domain.ExpiryDateValidator
import com.fabrik.mvi.intentSideEffect

fun ValidateExpiry(expiryDateValidator: ExpiryDateValidator = ExpiryDateValidator()) = intentSideEffect<ExpiryUiState, ExpiryIntent> { state, _ ->
    val error = expiryDateValidator.validate(expiry = state.input.value)

    ExpiryIntent.ExpiryValidated(error)
}
