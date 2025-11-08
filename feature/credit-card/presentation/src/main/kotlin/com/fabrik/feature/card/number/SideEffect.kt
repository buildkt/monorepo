package com.fabrik.feature.card.number

import com.fabrik.feature.card.CardNumberValidator
import com.fabrik.feature.card.expiry.ExpiryIntent
import com.fabrik.mvi.SideEffect

val NoOpSideEffect = SideEffect<CardNumberUiState, CardNumberIntent> { null }

fun ValidateCardNumber(validator: CardNumberValidator = CardNumberValidator()) = SideEffect<CardNumberUiState, CardNumberIntent> { state ->
    val error = validator.validate(number = state.input.value)

    CardNumberIntent.CardNumberValidated(error)
}
