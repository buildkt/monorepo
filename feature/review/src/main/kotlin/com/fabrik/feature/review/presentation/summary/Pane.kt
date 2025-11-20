package com.fabrik.feature.review.presentation.summary

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.fabrik.feature.review.presentation.rating.ReviewRatingUiState
import com.fabrik.material3.components.AdaptivePane
import com.fabrik.material3.components.Button
import com.fabrik.material3.components.DynamicTopAppBar
import com.fabrik.material3.components.Modal
import com.fabrik.material3.tokens.spacers
import com.fabrik.material3.components.StarIcon
import com.fabrik.mvi.NavigablePane

@Composable
@NavigablePane(reducer = ReviewSummaryReducer::class)
fun ReviewSummaryPane(
    state: ReviewSummaryUiState,
    onIntent: (intent: ReviewSummaryIntent) -> Unit,
    modifier: Modifier = Modifier,
) {

    AdaptivePane(
        scaffoldContent = {
            Scaffold(
                topBar = { DynamicTopAppBar(title = "This is what your review looks like") },
                modifier = modifier
            ) { contentPadding ->
                ReviewSummaryContent(
                    modifier = Modifier
                        .padding(paddingValues = contentPadding)
                        .padding(horizontal = MaterialTheme.spacers.medium),
                    state = state.review,
                    onSubmitReview = { onIntent(ReviewSummaryIntent.SubmitReview) },
                    onChangeReview = { onIntent(ReviewSummaryIntent.ChangeReview) },
                )
            }
        },
        modalContent = {
            Modal(
                modifier = modifier,
                topBar = { DynamicTopAppBar(title = "This is what your review looks like") },
                content = {
                    ReviewSummaryContent(
                        modifier = Modifier.padding(all = MaterialTheme.spacers.medium),
                        state = state.review,
                        onSubmitReview = { onIntent(ReviewSummaryIntent.SubmitReview) },
                        onChangeReview = { onIntent(ReviewSummaryIntent.ChangeReview) },
                    )
                }
            )
        }
    )
}

@Composable
private fun ReviewSummaryContent(
    state: ReviewRatingUiState,
    onSubmitReview: () -> Unit,
    onChangeReview: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Absolute.SpaceEvenly
        ) {
            for (i in 1..state.maxRating) {
                StarIcon(
                    selected = state.rating >= i,
                    modifier = Modifier.padding(vertical = MaterialTheme.spacers.small)
                )
            }
        }

        Spacer(modifier = Modifier.height(height = MaterialTheme.spacers.medium))

        Text(
            text = "\"${state.description}\"",
            fontStyle = FontStyle.Italic,
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .padding(horizontal = MaterialTheme.spacers.medium)
                .fillMaxWidth(),
        )

        Spacer(modifier = Modifier.height(height = MaterialTheme.spacers.large))

        Row(
            modifier = Modifier
                .padding(horizontal = MaterialTheme.spacers.medium)
                .align(Alignment.End),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TextButton(
                onClick = onChangeReview,
                enabled = !state.synchronizing
            ) {
                Text("Change review")
            }
            Button(
                onClick = onSubmitReview,
                enabled = !state.synchronizing,
                text = "Submit"
            )

            if (state.synchronizing) {
                CircularProgressIndicator(
                    modifier = Modifier
                        .padding(start = MaterialTheme.spacers.extraSmall)
                        .size(28.dp)
                )
            }
        }
    }
}

@Preview
@Composable
fun ReviewSummaryPanePreview() {
    ReviewSummaryPane(
        state = ReviewSummaryUiState(),
        onIntent = { },
    )
}
