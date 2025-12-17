package com.buildkt.feature.review.presentation.item

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.buildkt.feature.review.presentation.summary.MockReviewItemUiState
import com.buildkt.material3.ExtendedMaterialTheme
import com.buildkt.material3.components.Button
import com.buildkt.material3.components.ScreenScaffold
import com.buildkt.material3.tokens.spacers
import com.buildkt.mvi.MviScreen

@Composable
@MviScreen(
    uiState = ReviewItemUiState::class,
    intent = ReviewItemIntent::class,
)
fun ReviewItemPane(
    state: ReviewItemUiState,
    onIntent: (ReviewItemIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    ScreenScaffold(
        modifier = modifier,
        title = "Review Item",
        bottomBar = {
            Button(
                onClick = { onIntent(ReviewItemIntent.StartReview) },
                text = "Start review",
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(all = MaterialTheme.spacers.medium),
            )
        },
    ) {
        ReviewLandingContent(
            state = state,
            modifier = Modifier
                .padding(all = MaterialTheme.spacers.medium),
        )
    }
}

@Composable
private fun ReviewLandingContent(
    state: ReviewItemUiState,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
    ) {
        Card(
            modifier = Modifier.width(140.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        ) {
            AsyncImage(
                model = state.imageUrl,
                contentDescription = state.itemName,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .clip(CardDefaults.shape),
            )
        }

        Spacer(modifier = Modifier.width(MaterialTheme.spacers.medium))

        Column(
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacers.small),
        ) {
            Text(
                text = state.itemName,
                style = MaterialTheme.typography.titleLarge,
            )

            Text(
                text = state.shortDescription,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ReviewLandingPanePreview() {
    ExtendedMaterialTheme {
        ReviewItemPane(
            state = MockReviewItemUiState,
            onIntent = { },
        )
    }
}
