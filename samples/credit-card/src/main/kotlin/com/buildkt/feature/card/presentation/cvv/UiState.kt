package com.buildkt.feature.card.presentation.cvv

import com.buildkt.feature.card.domain.CvvError
import com.buildkt.feature.card.presentation.InputFieldValue

data class CvvUiState(
    val input: InputFieldValue<CvvError> = InputFieldValue(),
)
