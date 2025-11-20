package com.fabrik.feature.card.cvv

import com.fabrik.feature.card.domain.SecurityCodeValidator
import com.fabrik.mvi.intentSideEffect

fun ValidateCvv(validator: SecurityCodeValidator = SecurityCodeValidator()) = intentSideEffect<CvvUiState, CvvIntent> { state, _ ->
    val error = validator.validate(code =  state.input.value, expectedLength = 16) // TODO

    CvvIntent.CvvValidated(error)
}
