package com.buildkt.feature.review.presentation.rating

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.error
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.graphics.not
import com.buildkt.feature.review.domain.DescriptionError
import com.buildkt.feature.review.domain.ReviewError
import com.buildkt.feature.review.presentation.component.StarButton
import com.buildkt.feature.review.presentation.summary.MockReviewRatingUiState
import com.buildkt.material3.ExtendedMaterialTheme
import com.buildkt.material3.components.Button
import com.buildkt.material3.components.ScreenScaffold
import com.buildkt.material3.components.TextField
import com.buildkt.material3.tokens.spacers
import com.buildkt.mvi.MviScreen

@Composable
@MviScreen(
    uiState = ReviewRatingUiState::class,
    intent = ReviewRatingIntent::class
)
fun ReviewRatingPane(
    state: ReviewRatingUiState,
    onIntent: (intent: ReviewRatingIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    ScreenScaffold(
        modifier = modifier,
        title = "How would you rate it?",
        //isLoading = state.isSubmitting,
        onBackClicked = { onIntent(ReviewRatingIntent.BackClicked) },
        bottomBar = {
            Button(
                onClick = { onIntent(ReviewRatingIntent.VerifyReview) },
//                enabled = state.isSubmitting.not(),
              //  isLoading = state.isSubmitting,
                text = "Submit Review",
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(all = MaterialTheme.spacers.medium),
            )
        },
    ) {
        ReviewRatingContent(
            modifier =
                Modifier
                    .padding(all = MaterialTheme.spacers.medium)
                    .verticalScroll(rememberScrollState()),
            state = state,
            onRatingSelected = { onIntent(ReviewRatingIntent.RatingSelected(rating = it)) },
            onDescriptionChanged = { onIntent(ReviewRatingIntent.DescriptionChanged(description = it)) },
        )
    }
}

@Composable
private fun ReviewRatingContent(
    state: ReviewRatingUiState,
    onRatingSelected: (rating: Int) -> Unit,
    onDescriptionChanged: (description: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Star Rating Section
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center
        ) {
            for (i in 1..state.maxRating) {
                StarButton(
                    selected = state.rating >= i,
                    onClick = { onRatingSelected(i) },
                    modifier = Modifier.padding(horizontal = MaterialTheme.spacers.small)
                )
            }
        }
//        if (state.error?.rating != null) {
//            Text(
//                text = "Please select a rating",
//                style = MaterialTheme.typography.bodySmall,
//                color = MaterialTheme.colorScheme.error,
//                modifier = Modifier.padding(top = MaterialTheme.spacers.small)
//            )
//        }

        Spacer(modifier = Modifier.height(height = MaterialTheme.spacers.large))

        // Description Text Field Section
//        val descriptionErrorText =
//            when (state.error?.description) {
//                DescriptionError.DescriptionTooLong -> "Your description is too long."
//                DescriptionError.DescriptionTooShort -> "Please provide more details in your description."
//                null -> null
//            }

        TextField(
            value = state.description,
            onValueChange = onDescriptionChanged,
            label = "Describe your experience",
            supportingText = "What did you like or dislike?",
           // errorText = descriptionErrorText,
            minLines = 4,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Preview(showBackground = true)
@Composable
internal fun ReviewRatingPanePreview() {
    ExtendedMaterialTheme {
        ReviewRatingPane(
            state = MockReviewRatingUiState,
            onIntent = { }
        )
    }
}

@Preview(showBackground = true)
@Composable
internal fun ReviewRatingPaneWithErrorPreview() {
    ExtendedMaterialTheme {
        ReviewRatingPane(
            state =
                MockReviewRatingUiState.copy(
                    //error = ReviewError(rating = "Rating cannot be empty"),
                ),
            onIntent = { },
        )
    }
}
