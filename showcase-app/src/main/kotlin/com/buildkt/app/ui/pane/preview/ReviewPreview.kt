package com.buildkt.app.ui.pane.preview

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.ScaffoldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.buildkt.app.R
import com.buildkt.feature.review.presentation.item.ReviewItemPane
import com.buildkt.feature.review.presentation.item.ReviewItemUiState
import com.buildkt.feature.review.presentation.rating.ReviewRatingPane
import com.buildkt.feature.review.presentation.rating.ReviewRatingUiState
import com.buildkt.feature.review.presentation.summary.ReviewSummaryPane
import com.buildkt.feature.review.presentation.summary.ReviewSummaryUiState
import com.buildkt.material3.ExtendedMaterialTheme
import kotlinx.coroutines.delay

@Composable
fun ReviewPreview(
    onLaunch: () -> Unit,
    onTheme: () -> Unit,
    colorScheme: ColorScheme,
    modifier: Modifier = Modifier
) {
    FlowPreview(
        title = stringResource(R.string.review_preview_title),
        description = stringResource(R.string.review_preview_description),
        onLaunch = onLaunch,
        onTheme = onTheme,
        modifier = modifier
    ) {
        ExtendedMaterialTheme(colorScheme) {
            var contentIndex by remember { mutableIntStateOf(value = 1) }

            LaunchedEffect(Unit) {
                while (true) {
                    delay(1800L) // Duration to show each composable
                    contentIndex = contentIndex % 3 + 1
                }
            }

            AnimatedContent(
                targetState = contentIndex,
                transitionSpec = {
                    fadeIn(animationSpec = tween(800)) togetherWith fadeOut(
                        animationSpec = tween(
                            800
                        )
                    )
                },
            ) { index ->
                when (index) {
                    1 -> ReviewItemPane(
                        state = ReviewItemUiState(
                            itemName = "Mechanical Keyboard",
                            shortDescription = "A high-quality keyboard with satisfying tactile feedback.",
                            imageUrl = "",
                        ),
                        onIntent = { },
                        modifier = Modifier.consumeWindowInsets(ScaffoldDefaults.contentWindowInsets)
                    )

                    2 -> ReviewRatingPane(
                        state = ReviewRatingUiState(
                            maxRating = 5,
                            rating = 4,
                            description = "Great product!",
                        ),
                        onIntent = { },
                        modifier = Modifier.consumeWindowInsets(ScaffoldDefaults.contentWindowInsets)
                    )
                    3 -> ReviewSummaryPane(
                        state = ReviewSummaryUiState(
                            review = ReviewRatingUiState(
                                maxRating = 5,
                                rating = 4,
                                description = "Great product!",
                            ),
                        ),
                        onIntent = { },
                        modifier = Modifier.consumeWindowInsets(ScaffoldDefaults.contentWindowInsets)
                    )
                }
            }
        }
    }
}