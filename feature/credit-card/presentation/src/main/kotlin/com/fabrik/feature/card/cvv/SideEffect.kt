package com.fabrik.feature.card.cvv

import com.fabrik.feature.card.SecurityCodeValidator
import com.fabrik.mvi.SideEffect

val NoOpSideEffect = SideEffect<CvvUiState, CvvIntent> { null }

fun ValidateCvv(validator: SecurityCodeValidator = SecurityCodeValidator()) = SideEffect<CvvUiState, CvvIntent> { state ->
    val error = validator.validate(code =  state.input.value, expectedLength = 16) // TODO

    CvvIntent.CvvValidated(error)
}
