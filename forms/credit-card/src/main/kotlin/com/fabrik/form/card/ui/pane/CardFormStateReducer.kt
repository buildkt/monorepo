package com.fabrik.form.card.ui.pane

import com.fabrik.mvi.Reducer
import com.fabrik.mvi.toReducerResult

val CardFormStateReducer = Reducer<CardFormState, CardFormIntent> { state, intent ->
    when (intent) {
        is CardFormIntent.CardNumberChanged -> state
            .copy(cardNumber = state.cardNumber.copy(value = intent.newNumber, error = null))
            .toReducerResult(sideEffect = ValidateCardNumber())

        is CardFormIntent.DetectedCardType -> state
            .copy(cardType = intent.cardType)
            .toReducerResult()

        is CardFormIntent.CardNumberValidated -> state
            .copy(cardNumber = state.cardNumber.copy(error = intent.error))
            .toReducerResult(sideEffect = DetectCardType)

        is CardFormIntent.ExpiryDateChanged -> state
            .copy(cardExpiry = state.cardExpiry.copy(value = intent.newExpiry, error = null))
            .toReducerResult()

        is CardFormIntent.ExpiryDateValidated -> state
            .copy(cardExpiry = state.cardExpiry.copy(error = intent.error))
            .toReducerResult(sideEffect = ValidateExpiryChanged())

        is CardFormIntent.CardSecurityCodeChanged -> state
            .copy(cardSecurityCode = state.cardSecurityCode.copy(value = intent.newCode, error = null))
            .toReducerResult(sideEffect = ValidateSecurityCode())

        is CardFormIntent.CardSecurityCodeValidated -> state
            .copy(cardSecurityCode = state.cardSecurityCode.copy(error = intent.error))
            .toReducerResult()

        is CardFormIntent.ResetForm -> CardFormState()
            .toReducerResult()
    }
}