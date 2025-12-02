package com.buildkt.feature.review.presentation.rating

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.buildkt.material3.components.TopAppBar
import com.buildkt.material3.tokens.spacers
import com.buildkt.feature.review.domain.DescriptionError
import com.buildkt.feature.review.domain.NoReviewError
import com.buildkt.feature.review.domain.ReviewError
import com.buildkt.feature.review.presentation.summary.MockReviewRatingUiState
import com.buildkt.material3.components.Button
import com.buildkt.feature.review.presentation.component.StarButton
import com.buildkt.material3.components.TextField
import com.buildkt.mvi.NavigableComposable

@Composable
@NavigableComposable(reducer = ReviewRatingReducer::class)
fun ReviewRatingPane(
    state: ReviewRatingUiState,
    onIntent: (intent: ReviewRatingIntent) -> Unit,
    modifier: Modifier = Modifier,
   // errors: ReviewError? = null,
) {
    Scaffold(
        topBar = { TopAppBar(title = "How many starts would you give?") },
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

        val errorText = when (errors?.description) {
            DescriptionError.DescriptionTooLong -> "Description too long"
            DescriptionError.DescriptionTooShort -> "Description too short"
            null -> null
        }

        TextField(
            value = state.description,
            onValueChange = onDescriptionChanged,
            label = "Describe your experience",
            errorText = errorText,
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
