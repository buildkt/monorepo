package com.buildkt.feature.card.presentation.cvv

import com.buildkt.feature.card.domain.SecurityCodeValidator
import com.buildkt.mvi.sideEffect

fun validateCvv(validator: SecurityCodeValidator = SecurityCodeValidator()) = sideEffect<CvvUiState, CvvIntent> {
        state,
        _
    ->
    val error = validator.validate(code = state.input.value, expectedLength = 16) // TODO

    CvvIntent.CvvValidated(error)
}
