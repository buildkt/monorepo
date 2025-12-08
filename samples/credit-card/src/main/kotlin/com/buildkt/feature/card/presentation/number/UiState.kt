package com.buildkt.feature.card.presentation.number

import com.buildkt.feature.card.domain.CardNumberError
import com.buildkt.feature.card.presentation.InputFieldValue

data class CardNumberUiState(
    val input: InputFieldValue<CardNumberError> = InputFieldValue(),
)
