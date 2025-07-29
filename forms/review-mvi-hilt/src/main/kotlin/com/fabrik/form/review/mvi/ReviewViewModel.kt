package com.fabrik.form.review.mvi

import com.fabrik.form.review.ReviewEvent
import com.fabrik.form.review.ReviewItemUiState
import com.fabrik.form.review.ReviewUiState
import com.fabrik.mvi.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class ReviewViewModel @Inject constructor(
    reviewReducer: ReviewReducer,
) : ViewModel<ReviewUiState<String>, ReviewEvent>(
    initialState = ReviewUiState(item = EmptyItemUiState),
    reducer = reviewReducer,
    middlewares = setOf(
        submitReviewMiddleware()
    )
)

private val EmptyItemUiState = ReviewItemUiState(
    itemId = "3489",
    itemName = "Cortego City Damesfiets Plus 28 Inch - 7 Versnellingen",
    shortDescription = "Vanaf het moment dat je op de Cortego City damesfiets in mat-zwart stapt, voel je het verschil. Het verstelbare stuur en zadel zorgen voor een ergonomische zithouding.",
    imageUrl = "https://www.fietsenplaats.nl/cdn/shop/files/Cortego-damesfiets-zwart-plus-1.jpg"
)
