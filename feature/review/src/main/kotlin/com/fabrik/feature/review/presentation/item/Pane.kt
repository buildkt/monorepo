package com.fabrik.feature.review.presentation.item

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.ColorImage
import coil3.annotation.ExperimentalCoilApi
import coil3.compose.AsyncImage
import coil3.compose.AsyncImagePreviewHandler
import coil3.compose.LocalAsyncImagePreviewHandler
import coil3.request.ImageRequest
import com.fabrik.feature.review.presentation.summary.MockReviewItemUiState
import com.fabrik.material3.components.AdaptivePane
import com.fabrik.material3.components.Button
import com.fabrik.material3.components.DynamicTopAppBar
import com.fabrik.material3.components.Modal
import com.fabrik.material3.tokens.spacers
import com.fabrik.mvi.NavigablePane

@Composable
@NavigablePane(reducer = ReviewItemReducer::class)
fun ReviewItemPane(
    state: ReviewItemUiState,
    onIntent: (ReviewItemIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    AdaptivePane(
        scaffoldContent = {
            Scaffold(
                modifier = modifier,
                topBar = { DynamicTopAppBar(title = "Item to review") },
                content = { contentPadding ->
                    ReviewLandingContent(
                        modifier = Modifier
                            .padding(paddingValues = contentPadding)
                            .padding(horizontal = MaterialTheme.spacers.medium),
                        state = state,
                        onIntent = onIntent
                    )
                }
            )
        },
        modalContent = {
            Modal(
                modifier = modifier,
                topBar = { DynamicTopAppBar(title = "Item to review") },
                content = {
                    ReviewLandingContent(
                        modifier = Modifier.padding(all = MaterialTheme.spacers.medium),
                        state = state,
                        onIntent = onIntent
                    )
                }
            )
        }
    )
}

@Composable
private fun ReviewLandingContent(
    state: ReviewItemUiState,
    onIntent: (ReviewItemIntent) -> Unit,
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
                onClick = { onIntent(ReviewItemIntent.StartReview) },
                modifier = Modifier.align(Alignment.End),
                text = "Start review"
            )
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
        ReviewItemPane(
            state = MockReviewItemUiState,
            onIntent = { }
        )
    }
}
