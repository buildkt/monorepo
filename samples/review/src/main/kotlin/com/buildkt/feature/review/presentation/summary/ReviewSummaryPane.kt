package com.buildkt.feature.review.presentation.summary

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.buildkt.feature.review.presentation.component.StarIcon
import com.buildkt.material3.ExtendedMaterialTheme
import com.buildkt.material3.components.Button
import com.buildkt.material3.components.ButtonStyle
import com.buildkt.material3.components.ScreenScaffold
import com.buildkt.material3.tokens.spacers
import com.buildkt.mvi.MviScreen

@Composable
@MviScreen(
    uiState = ReviewSummaryUiState::class,
    intent = ReviewSummaryIntent::class
)
fun ReviewSummaryPane(
    state: ReviewSummaryUiState,
    onIntent: (intent: ReviewSummaryIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    ScreenScaffold(
        modifier = modifier,
        title = "Confirm Your Review",
        // isLoading = state.review.isSubmitting,
        onBackClicked = { onIntent(ReviewSummaryIntent.ChangeReview) },
        bottomBar = {
            Column(modifier = Modifier.padding(MaterialTheme.spacers.medium)) {
                Button(
                    onClick = { onIntent(ReviewSummaryIntent.SubmitReview) },
                    // enabled = !state.review.isSubmitting,
                    // isLoading = state.review.isSubmitting,
                    text = "Confirm & Submit",
                    modifier = Modifier.fillMaxWidth()
                )
                Button(
                    onClick = { onIntent(ReviewSummaryIntent.ChangeReview) },
                    // enabled = !state.review.isSubmitting,
                    text = "Make a Change",
                    style = ButtonStyle.Text,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    ) {
        ReviewSummaryContent(
            modifier = Modifier
                .padding(all = MaterialTheme.spacers.medium)
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            state = state,
        )
    }
}

@Composable
private fun ReviewSummaryContent(
    state: ReviewSummaryUiState,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Star Rating Display
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center
        ) {
            for (i in 1..state.review.maxRating) {
                StarIcon(
                    selected = state.review.rating >= i,
                )
            }
        }

        Spacer(modifier = Modifier.height(height = MaterialTheme.spacers.large))

        // Description Display
        if (state.review.description.isNotBlank()) {
            Text(
                text = "\"${state.review.description}\"",
                style = MaterialTheme.typography.bodyLarge,
                fontStyle = FontStyle.Italic,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = MaterialTheme.spacers.medium),
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ReviewSummaryPanePreview() {
    ExtendedMaterialTheme {
        ReviewSummaryPane(
            state = ReviewSummaryUiState(
                review = MockReviewRatingUiState // .copy(isSubmitting = false)
            ),
            onIntent = { },
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ReviewSummaryPaneLoadingPreview() {
    ExtendedMaterialTheme {
        ReviewSummaryPane(
            state = ReviewSummaryUiState(
                review = MockReviewRatingUiState // .copy(isSubmitting = true)
            ),
            onIntent = { },
        )
    }
}
