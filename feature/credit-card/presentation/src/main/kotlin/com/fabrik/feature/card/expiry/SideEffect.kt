package com.fabrik.feature.card.expiry


import com.fabrik.feature.card.ExpiryDateValidator
import com.fabrik.mvi.OneShotSideEffect
import com.fabrik.mvi.SideEffect

fun ValidateExpiry(expiryDateValidator: ExpiryDateValidator = ExpiryDateValidator()) = OneShotSideEffect<ExpiryUiState, ExpiryIntent> { state, _ ->
    val error = expiryDateValidator.validate(expiry = state.input.value)

    ExpiryIntent.ExpiryValidated(error)
}
