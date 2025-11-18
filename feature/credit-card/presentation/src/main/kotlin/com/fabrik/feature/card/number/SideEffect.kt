package com.fabrik.feature.card.number

import com.fabrik.feature.card.CardNumberValidator
import com.fabrik.feature.card.expiry.ExpiryIntent
import com.fabrik.mvi.OneShotSideEffect
import com.fabrik.mvi.SideEffect

fun ValidateCardNumber(validator: CardNumberValidator = CardNumberValidator()) = OneShotSideEffect<CardNumberUiState, CardNumberIntent> { state, _ ->
    val error = validator.validate(number = state.input.value)

    CardNumberIntent.CardNumberValidated(error)
}
