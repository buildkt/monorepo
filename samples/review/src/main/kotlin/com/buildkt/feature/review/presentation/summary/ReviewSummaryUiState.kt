package com.buildkt.feature.review.presentation.summary

import com.buildkt.feature.review.domain.ReviewError
import com.buildkt.feature.review.presentation.item.ReviewItemUiState
import com.buildkt.feature.review.presentation.rating.ReviewRatingUiState

data class ReviewSummaryUiState(
    val item: ReviewItemUiState? = null,
    val review: ReviewRatingUiState = ReviewRatingUiState(),
    val errors: ReviewError? = null,
)

val MockReviewItemUiState = ReviewItemUiState(
    itemId = "",
    itemName = "Brand new California blue t-shirt",
    shortDescription = "Lorem ipsum dolor sit amet, consectetur adipiscing elit, " +
        "sed do eiusmod tempor incididunt ut labore et dolore magna aliqua.",
    imageUrl = "https://www.fietsenplaats.nl/cdn/shop/files/Cortego-damesfiets-zwart-plus-1.jpg",
)

val MockReviewRatingUiState = ReviewRatingUiState(
    rating = 3,
    description = "Here goes a small review of the product that we have just bought: " +
        "The product works as expected, and the customer service is very helpful.",
)

val EmptyItemUiState = ReviewItemUiState(
    itemId = "3489",
    itemName = "Cortego City Damesfiets Plus 28 Inch - 7 Versnellingen",
    shortDescription = "Vanaf het moment dat je op de Cortego City damesfiets in mat-zwart stapt, " +
        "voel je het verschil. Het verstelbare stuur en zadel zorgen voor een ergonomische zithouding.",
    imageUrl = "https://www.fietsenplaats.nl/cdn/shop/files/Cortego-damesfiets-zwart-plus-1.jpg",
)
