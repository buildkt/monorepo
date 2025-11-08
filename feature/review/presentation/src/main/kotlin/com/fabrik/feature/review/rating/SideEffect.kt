package com.fabrik.feature.review.rating

import com.fabrik.mvi.SideEffect

val NoOpSideEffect = SideEffect<ReviewRatingUiState, ReviewRatingIntent> { null }