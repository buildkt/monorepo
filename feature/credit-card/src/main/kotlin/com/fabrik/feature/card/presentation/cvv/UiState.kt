package com.fabrik.feature.card.cvv

import com.fabrik.feature.card.domain.CvvError
import com.fabrik.feature.card.presentation.InputFieldValue

data class CvvUiState(
    val input: InputFieldValue<CvvError> = InputFieldValue(),
)
