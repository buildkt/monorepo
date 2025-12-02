package com.buildkt.feature.card.number

import com.buildkt.feature.card.domain.CardNumberValidator
import com.buildkt.mvi.sideEffect

fun ValidateCardNumber(validator: CardNumberValidator = CardNumberValidator()) = sideEffect<CardNumberUiState, CardNumberIntent> { state, _ ->
    val error = validator.validate(number = state.input.value)

    CardNumberIntent.CardNumberValidated(error)
}
