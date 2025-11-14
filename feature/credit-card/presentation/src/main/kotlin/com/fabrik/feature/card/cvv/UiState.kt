package com.fabrik.feature.card.cvv

import com.fabrik.feature.card.CvvError
import com.fabrik.feature.card.InputFieldValue

data class CvvUiState(
    val input: InputFieldValue<CvvError> = InputFieldValue(),
)
