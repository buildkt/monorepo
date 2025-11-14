package com.fabrik.feature.card.number

import com.fabrik.feature.card.CardNumberError
import com.fabrik.feature.card.InputFieldValue

data class CardNumberUiState(
    val input: InputFieldValue<CardNumberError> = InputFieldValue(),
)
