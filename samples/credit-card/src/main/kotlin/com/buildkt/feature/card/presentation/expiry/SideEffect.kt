package com.buildkt.feature.card.presentation.expiry

import com.buildkt.feature.card.domain.ExpiryDateValidator
import com.buildkt.mvi.sideEffect

fun validateExpiry(
    expiryDateValidator: ExpiryDateValidator = ExpiryDateValidator(),
) = sideEffect<ExpiryUiState, ExpiryIntent> { state, _ ->
    val error = expiryDateValidator.validate(expiry = state.input.value)

    ExpiryIntent.ExpiryValidated(error)
}
