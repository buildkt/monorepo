package com.fabrik.feature.card.number

import com.fabrik.feature.card.domain.CardNumberError
import com.fabrik.feature.card.presentation.InputFieldValue

data class CardNumberUiState(
    val input: InputFieldValue<CardNumberError> = InputFieldValue(),
)
