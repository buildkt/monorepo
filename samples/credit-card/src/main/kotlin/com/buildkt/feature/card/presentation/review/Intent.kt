package com.buildkt.feature.card.review

import com.buildkt.mvi.WithSideEffect

sealed interface CardReviewIntent {
    @WithSideEffect
    object ExitWithoutSaving : CardReviewIntent
    @WithSideEffect
    object Exit : CardReviewIntent
}
