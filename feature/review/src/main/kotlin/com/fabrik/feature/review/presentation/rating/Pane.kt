package com.fabrik.feature.review.presentation.rating

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.fabrik.material3.components.AdaptivePane
import com.fabrik.material3.components.DynamicTopAppBar
import com.fabrik.material3.components.Modal
import com.fabrik.material3.tokens.spacers
import com.fabrik.feature.review.domain.DescriptionError
import com.fabrik.feature.review.domain.NoReviewError
import com.fabrik.feature.review.domain.ReviewError
import com.fabrik.feature.review.presentation.summary.MockReviewRatingUiState
import com.fabrik.material3.components.Button
import com.fabrik.material3.components.StarButton
import com.fabrik.mvi.NavigablePane

@Composable
@NavigablePane(reducer = ReviewRatingReducer::class)
fun ReviewRatingPane(
    state: ReviewRatingUiState,
    onIntent: (intent: ReviewRatingIntent) -> Unit,
    modifier: Modifier = Modifier,
   // errors: ReviewError? = null,
) {
    AdaptivePane(
        scaffoldContent = {
            Scaffold(
                topBar = { DynamicTopAppBar(title = "How many starts would you give?") },
                modifier = modifier
            ) { contentPadding ->
                ReviewRatingContent(
                    modifier = Modifier
                        .padding(paddingValues = contentPadding)
                        .padding(horizontal = MaterialTheme.spacers.medium),
                    state = state,
                    onRatingSelected = { onIntent(ReviewRatingIntent.RatingSelected(rating = it)) },
                    onDescriptionChanged = { onIntent(ReviewRatingIntent.DescriptionChanged(description = it)) },
                    onReviewFinished = { onIntent(ReviewRatingIntent.VerifyReview) },
                    errors = null,
                )
            }
        },
        modalContent = {
            Modal(
                modifier = modifier,
                topBar = { DynamicTopAppBar(title = "How many starts would you give?") },
                content = {
                    ReviewRatingContent(
                        modifier = Modifier.padding(all = MaterialTheme.spacers.medium),
                        state = state,
                        onRatingSelected = { onIntent(ReviewRatingIntent.RatingSelected(rating = it)) },
                        onDescriptionChanged = { onIntent(ReviewRatingIntent.DescriptionChanged(description = it)) },
                        onReviewFinished = { onIntent(ReviewRatingIntent.VerifyReview) },
                        errors = null,
                    )
                }
            )
        }
    )
}

@Composable
private fun ReviewRatingContent(
    state: ReviewRatingUiState,
    onRatingSelected: (rating: Int) -> Unit,
    onDescriptionChanged: (description: String) -> Unit,
    onReviewFinished: () -> Unit,
    modifier: Modifier = Modifier,
    errors: ReviewError? = null,
) {
    Column(modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Absolute.SpaceEvenly
        ) {
            for (i in 1..state.maxRating) {
                StarButton(selected = state.rating >= i, onClick = { onRatingSelected(i) })
            }
        }
        if (errors?.rating != null) {
            Text(
                text = "Please rate the product",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.error
            )
        }

        Spacer(modifier = Modifier.height(height = MaterialTheme.spacers.medium))

        OutlinedTextField(
            value = state.description,
            onValueChange = onDescriptionChanged,
            label = { Text("Describe your experience") },
            supportingText = if (errors?.description == null) {
                null
            } else {
                {
                    Text(
                        text = when (errors.description) {
                            DescriptionError.DescriptionTooLong -> "Description too long"
                            DescriptionError.DescriptionTooShort -> "Description too short"
                            null -> ""
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            minLines = 3,
            modifier = Modifier
                .padding(horizontal = MaterialTheme.spacers.medium)
                .fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(height = MaterialTheme.spacers.large))

        Button(
            onClick = onReviewFinished,
            enabled = errors == NoReviewError,
            text = "Next",
            modifier = Modifier
                .padding(horizontal = MaterialTheme.spacers.medium)
                .align(Alignment.End)
        )
    }
}

@Preview
@Composable
internal fun ReviewRatingPanePreview() {
    ReviewRatingPane(
        state = MockReviewRatingUiState,
        //errors /=/ NoReviewError,
        onIntent = { }
    )
}
