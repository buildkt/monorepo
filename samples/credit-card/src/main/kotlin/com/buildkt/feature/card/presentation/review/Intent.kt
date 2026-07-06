package com.buildkt.feature.card.presentation.review

sealed interface CardReviewIntent {
    object ExitWithoutSaving : CardReviewIntent
    object Exit : CardReviewIntent
}
