package com.fabrik.feature.card.cvv

import com.fabrik.feature.card.domain.CvvError
import com.fabrik.mvi.WithSideEffect

sealed interface CvvIntent {
    @WithSideEffect
    data class CvvChanged(val cvv: String) : CvvIntent
    @WithSideEffect
    data class CvvValidated(val error: CvvError?): CvvIntent
    @WithSideEffect
    object CvvExitWithoutSave : CvvIntent
    @WithSideEffect
    object CvvCompleted : CvvIntent
}
