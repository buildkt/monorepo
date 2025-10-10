package com.fabrik.form.review.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.fabrik.design.DynamicLayout
import com.fabrik.design.component.DynamicTopAppBar
import com.fabrik.design.component.Modal
import com.fabrik.design.theme.spacers
import com.fabrik.form.review.R
import com.fabrik.form.review.ReviewRatingUiState
import com.fabrik.design.component.StarIcon
import com.fabrik.form.review.MockReviewRatingUiState

@Composable
fun ReviewSummaryPane(
    state: ReviewRatingUiState,
    onSubmitReview: () -> Unit,
    onChangeReview: () -> Unit,
    modifier: Modifier = Modifier,
) {

    DynamicLayout(
        screen = {
            Scaffold(
                topBar = { DynamicTopAppBar(title = stringResource(R.string.this_is_what_your_review_looks_like)) },
                modifier = modifier
            ) { contentPadding ->
                ReviewSummaryContent(
                    modifier = Modifier
                        .padding(paddingValues = contentPadding)
                        .padding(horizontal = MaterialTheme.spacers.medium),
                    state = state,
                    onSubmitReview = onSubmitReview,
                    onChangeReview = onChangeReview,
                )
            }
        },
        modal = {
            Modal(
                modifier = modifier,
                topAppBar = { DynamicTopAppBar(title = stringResource(R.string.this_is_what_your_review_looks_like)) },
                content = {
                    ReviewSummaryContent(
                        modifier = Modifier.padding(all = MaterialTheme.spacers.medium),
                        state = state,
                        onSubmitReview = onSubmitReview,
                        onChangeReview = onChangeReview,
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
                Text(stringResource(R.string.change_review))
            }
            Button(
                onClick = onSubmitReview,
                enabled = !state.synchronizing
            ) {
                Text(stringResource(R.string.submit))
            }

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
        state = MockReviewRatingUiState,
        onSubmitReview = { },
        onChangeReview = { },
    )
}
