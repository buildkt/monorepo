package com.fabrik.form.card.ui.pane

import com.fabrik.mvi.Reducer

val CardFormStateReducer = Reducer<CardFormState, CardFormIntent, CardSideEffect> { state, intent, onSideEffect ->
    when (intent) {
        is CardFormIntent.CardNumberChanged -> state.copy(
            cardNumber = state.cardNumber.copy(value = intent.newNumber, error = null)
        )
        is CardFormIntent.DetectCardType -> state
        is CardFormIntent.DetectedCardType -> state.copy(
            cardType = intent.cardType
        )
        is CardFormIntent.ValidateCardNumber -> state
        is CardFormIntent.CardNumberValidated -> state.copy(
            cardNumber = state.cardNumber.copy(error = intent.error)
        )
        is CardFormIntent.ExpiryDateChanged -> state.copy(
            cardExpiry = state.cardExpiry.copy(value = intent.newExpiry, error = null)
        )
        is CardFormIntent.ValidateExpiryDate -> state
        is CardFormIntent.ExpiryDateValidated -> state.copy(
            cardExpiry = state.cardExpiry.copy(error = intent.error)
        )
        is CardFormIntent.CardSecurityCodeChanged -> state.copy(
            cardSecurityCode = state.cardSecurityCode.copy(value = intent.newCode, error = null)
        )
        is CardFormIntent.ValidateCardSecurityCode -> state
        is CardFormIntent.CardSecurityCodeValidated -> state.copy(
            cardSecurityCode = state.cardSecurityCode.copy(error = intent.error)
        )
        is CardFormIntent.ResetForm -> CardFormState()
    }
}
