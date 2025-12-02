package com.buildkt.feature.card.cvv

import com.buildkt.feature.card.domain.CvvError
import com.buildkt.mvi.WithSideEffect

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
