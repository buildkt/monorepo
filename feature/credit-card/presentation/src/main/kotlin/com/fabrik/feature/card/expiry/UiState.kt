package com.fabrik.feature.card.expiry

import com.fabrik.feature.card.ExpiryCodeError
import com.fabrik.feature.card.InputFieldValue

data class ExpiryUiState(
    val input: InputFieldValue<ExpiryCodeError> = InputFieldValue(),
)
