package com.fabrik.feature.card.expiry

import com.fabrik.feature.card.domain.ExpiryCodeError
import com.fabrik.feature.card.presentation.InputFieldValue

data class ExpiryUiState(
    val input: InputFieldValue<ExpiryCodeError> = InputFieldValue(),
)
