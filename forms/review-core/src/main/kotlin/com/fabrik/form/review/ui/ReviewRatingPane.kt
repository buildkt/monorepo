package com.fabrik.form.review.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.fabrik.design.DynamicLayout
import com.fabrik.design.component.DynamicTopAppBar
import com.fabrik.design.component.Modal
import com.fabrik.design.theme.spacers
import com.fabrik.form.review.DescriptionError
import com.fabrik.form.review.NoReviewError
import com.fabrik.form.review.R
import com.fabrik.form.review.ReviewError
import com.fabrik.form.review.ReviewRatingUiState
import com.fabrik.design.component.StarButton
import com.fabrik.form.review.MockReviewRatingUiState

@Composable
fun ReviewRatingPane(
    state: ReviewRatingUiState,
    onRatingSelected: (rating: Int) -> Unit,
    onDescriptionChanged: (description: String) -> Unit,
    onReviewFinished: () -> Unit,
    modifier: Modifier = Modifier,
    errors: ReviewError? = null,
) {
    DynamicLayout(
        screen = {
            Scaffold(
                topBar = { DynamicTopAppBar(title = stringResource(R.string.how_many_stars_would_you_give)) },
                modifier = modifier
            ) { contentPadding ->
                ReviewRatingContent(
                    modifier = Modifier
                        .padding(paddingValues = contentPadding)
                        .padding(horizontal = MaterialTheme.spacers.medium),
                    state = state,
                    onRatingSelected = onRatingSelected,
                    onDescriptionChanged = onDescriptionChanged,
                    onReviewFinished = onReviewFinished,
                    errors = errors,
                )
            }
        },
        modal = {
            Modal(
                modifier = modifier,
                topAppBar = { DynamicTopAppBar(title = stringResource(R.string.how_many_stars_would_you_give)) },
                content = {
                    ReviewRatingContent(
                        modifier = Modifier.padding(all = MaterialTheme.spacers.medium),
                        state = state,
                        onRatingSelected = onRatingSelected,
                        onDescriptionChanged = onDescriptionChanged,
                        onReviewFinished = onReviewFinished,
                        errors = errors,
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
                text = stringResource(R.string.please_rate_the_product),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.error
            )
        }

        Spacer(modifier = Modifier.height(height = MaterialTheme.spacers.medium))

        OutlinedTextField(
            value = state.description,
            onValueChange = onDescriptionChanged,
            label = { Text(stringResource(R.string.describe_your_experience)) },
            supportingText = if (errors?.description == null) {
                null
            } else {
                {
                    Text(
                        text = when (errors.description) {
                            DescriptionError.DescriptionTooLong -> stringResource(R.string.description_too_long)
                            DescriptionError.DescriptionTooShort -> stringResource(R.string.description_too_short)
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
            modifier = Modifier
                .padding(horizontal = MaterialTheme.spacers.medium)
                .align(Alignment.End)
        ) {
            Text(stringResource(R.string.next))
        }
    }
}

@Preview
@Composable
internal fun ReviewRatingPanePreview() {
    ReviewRatingPane(
        state = MockReviewRatingUiState,
        errors = NoReviewError,
        onRatingSelected = { },
        onDescriptionChanged = { },
        onReviewFinished = { },
    )
}
