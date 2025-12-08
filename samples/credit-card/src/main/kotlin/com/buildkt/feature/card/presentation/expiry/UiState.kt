package com.buildkt.feature.card.presentation.expiry

import com.buildkt.feature.card.domain.ExpiryCodeError
import com.buildkt.feature.card.presentation.InputFieldValue

data class ExpiryUiState(
    val input: InputFieldValue<ExpiryCodeError> = InputFieldValue(),
)
