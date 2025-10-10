package com.fabrik.form.review.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.ColorImage
import coil3.annotation.ExperimentalCoilApi
import coil3.compose.AsyncImage
import coil3.compose.AsyncImagePreviewHandler
import coil3.compose.LocalAsyncImagePreviewHandler
import coil3.request.ImageRequest
import com.fabrik.design.DynamicLayout
import com.fabrik.design.component.DynamicTopAppBar
import com.fabrik.design.component.Modal
import com.fabrik.design.theme.spacers
import com.fabrik.form.review.MockReviewItemUiState
import com.fabrik.form.review.R
import com.fabrik.form.review.ReviewItemUiState

@Composable
fun ReviewLandingPane(
    state: ReviewItemUiState<*>,
    onStartReview: () -> Unit,
    modifier: Modifier = Modifier,
) {
    DynamicLayout(
        screen = {
            Scaffold(
                modifier = modifier,
                topBar = { DynamicTopAppBar(title = stringResource(R.string.item_to_review)) },
                content = { contentPadding ->
                    ReviewLandingContent(
                        modifier = Modifier
                            .padding(paddingValues = contentPadding)
                            .padding(horizontal = MaterialTheme.spacers.medium),
                        state = state,
                        onStartReview = onStartReview
                    )
                }
            )
        },
        modal = {
            Modal(
                modifier = modifier,
                topAppBar = { DynamicTopAppBar(title = stringResource(R.string.item_to_review)) },
                content = {
                    ReviewLandingContent(
                        modifier = Modifier.padding(all = MaterialTheme.spacers.medium),
                        state = state,
                        onStartReview = onStartReview
                    )
                }
            )
        }
    )
}

@Composable
private fun ReviewLandingContent(
    state: ReviewItemUiState<*>,
    onStartReview: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(modifier = modifier) {
        AsyncImage(
            model = ImageRequest.Builder(context = LocalContext.current)
                .data(state.imageUrl)
                .build(),
            contentDescription = null,
            modifier = Modifier
                .padding(end = MaterialTheme.spacers.small)
                .size(140.dp)
        )

        Column {
            Text(
                text = state.itemName,
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(modifier = Modifier.height(height = MaterialTheme.spacers.small))

            Text(
                text = state.shortDescription,
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(modifier = Modifier.height(height = MaterialTheme.spacers.large))

            Button(
                onClick = onStartReview,
                modifier = Modifier.align(Alignment.End)
            ) {
                Text(stringResource(R.string.start_review))
            }
        }
    }
}

@Preview
@Composable
@OptIn(ExperimentalCoilApi::class)
private fun ReviewLandingPanePreview() {
    val imagePreviewHandler = AsyncImagePreviewHandler {
        ColorImage(color = Color.LightGray.toArgb())
    }

    CompositionLocalProvider(LocalAsyncImagePreviewHandler provides imagePreviewHandler) {
        ReviewLandingPane(
            state = MockReviewItemUiState,
            onStartReview = { }
        )
    }
}
