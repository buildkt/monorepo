package com.buildkt.feature.card.presentation.number

import com.buildkt.feature.card.domain.CardNumberValidator
import com.buildkt.mvi.sideEffect

fun validateCardNumber(
    validator: CardNumberValidator = CardNumberValidator(),
) = sideEffect<CardNumberUiState, CardNumberIntent> { state, _ ->
    val error = validator.validate(number = state.input.value)

    CardNumberIntent.CardNumberValidated(error)
}
