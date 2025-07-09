package com.fabrik.form.review.integration

import androidx.lifecycle.viewModelScope
import com.fabrik.form.review.ReviewEvent
import com.fabrik.form.review.ReviewItemUiState
import com.fabrik.form.review.ReviewRatingUiState
import com.fabrik.form.review.ReviewUiState
import com.fabrik.form.review.ReviewValidator
import com.fabrik.udf.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ReviewViewModel @Inject constructor(
    private val reviewValidator: ReviewValidator,
    private val submitReviewUseCase: SubmitReviewUseCase,
) : ViewModel<ReviewUiState<String>, ReviewEvent>(initialState = ReviewUiState(item = EmptyItemUiState)) {

    override fun onEvent(event: ReviewEvent) {
        when (event) {
            is ReviewEvent.RatingSelected -> onRatingSelected(event.rating)
            is ReviewEvent.DescriptionChanged -> onDescriptionChanged(event.description)
            ReviewEvent.SubmitReview -> submitReview()
        }
    }

    private fun onRatingSelected(rating: Int) {
        val newReview = state.value.review?.copy(rating = rating) ?: ReviewRatingUiState(rating = rating)
        setState(
            newState = state.value.copy(
                errors = reviewValidator.validate(review = newReview),
                review = newReview
            )
        )
    }

    private fun onDescriptionChanged(description: String) {
        val newReview = state.value.review?.copy(description = description) ?: ReviewRatingUiState(description = description)
        setState(
            newState = state.value.copy(
                errors = reviewValidator.validate(review = newReview),
                review = newReview
            )
        )
    }

    private fun submitReview() {
        viewModelScope.launch(Dispatchers.IO) {
            val newReview = state.value.review?.copy(synchronizing = true) ?: ReviewRatingUiState(synchronizing = true)
            setState(newState = state.value.copy(review = newReview))
            submitReviewUseCase()
            setState(newState = state.value.copy(review = newReview.copy(synchronizing = false))) // TODO error handling
        }
    }
}

private val EmptyItemUiState = ReviewItemUiState(
    itemId = "3489",
    itemName = "Cortego City Damesfiets Plus 28 Inch - 7 Versnellingen",
    shortDescription = "Vanaf het moment dat je op de Cortego City damesfiets in mat-zwart stapt, voel je het verschil. Het verstelbare stuur en zadel zorgen voor een ergonomische zithouding.",
    imageUrl = "https://www.fietsenplaats.nl/cdn/shop/files/Cortego-damesfiets-zwart-plus-1.jpg"
)
