package com.fabrik.feature.card.cvv

import com.fabrik.feature.card.domain.SecurityCodeValidator
import com.fabrik.mvi.OneShotSideEffect

fun ValidateCvv(validator: SecurityCodeValidator = SecurityCodeValidator()) = OneShotSideEffect<CvvUiState, CvvIntent> { state, _ ->
    val error = validator.validate(code =  state.input.value, expectedLength = 16) // TODO

    CvvIntent.CvvValidated(error)
}
