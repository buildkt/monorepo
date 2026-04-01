package com.buildkt.feature.card.presentation.cvv

import com.buildkt.feature.card.domain.CvvError
import com.buildkt.mvi.TriggersSideEffect

sealed interface CvvIntent {
    @TriggersSideEffect
    data class CvvChanged(val cvv: String) : CvvIntent

    @TriggersSideEffect
    data class CvvValidated(val error: CvvError?) : CvvIntent

    @TriggersSideEffect
    object CvvExitWithoutSave : CvvIntent

    @TriggersSideEffect
    object CvvCompleted : CvvIntent
}
