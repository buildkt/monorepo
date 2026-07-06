package com.buildkt.feature.card.presentation.cvv

import com.buildkt.feature.card.domain.CvvError
sealed interface CvvIntent {
    data class CvvChanged(val cvv: String) : CvvIntent
    data class CvvValidated(val error: CvvError?) : CvvIntent
    object CvvExitWithoutSave : CvvIntent
    object CvvCompleted : CvvIntent
}
