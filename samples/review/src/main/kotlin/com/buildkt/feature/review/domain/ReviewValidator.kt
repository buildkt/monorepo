package com.buildkt.feature.review.domain

open class ReviewValidator {

    open fun validate(rating: Int, description: String): ReviewError = ReviewError(
        rating = validate(rating),
        description = validate(description),
    )

    open fun validate(rating: Int): RatingError? = when (rating) {
        !in 1..5 -> RatingError
        else -> null
    }

    open fun validate(description: String): DescriptionError? = when {
        description.length < 10 -> DescriptionError.DescriptionTooShort
        description.length > 1000 -> DescriptionError.DescriptionTooLong
        else -> null
    }
}
