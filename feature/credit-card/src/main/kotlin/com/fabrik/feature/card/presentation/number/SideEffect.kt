package com.fabrik.feature.card.number

import com.fabrik.feature.card.domain.CardNumberValidator
import com.fabrik.mvi.intentSideEffect

fun ValidateCardNumber(validator: CardNumberValidator = CardNumberValidator()) = intentSideEffect<CardNumberUiState, CardNumberIntent> { state, _ ->
    val error = validator.validate(number = state.input.value)

    CardNumberIntent.CardNumberValidated(error)
}
