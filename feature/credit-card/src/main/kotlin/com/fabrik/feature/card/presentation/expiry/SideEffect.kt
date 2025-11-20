package com.fabrik.feature.card.expiry


import com.fabrik.feature.card.domain.ExpiryDateValidator
import com.fabrik.mvi.OneShotSideEffect

fun ValidateExpiry(expiryDateValidator: ExpiryDateValidator = ExpiryDateValidator()) = OneShotSideEffect<ExpiryUiState, ExpiryIntent> { state, _ ->
    val error = expiryDateValidator.validate(expiry = state.input.value)

    ExpiryIntent.ExpiryValidated(error)
}
