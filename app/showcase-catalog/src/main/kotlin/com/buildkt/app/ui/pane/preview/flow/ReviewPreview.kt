package com.buildkt.app.ui.pane.preview.flow

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.buildkt.app.R
import com.buildkt.material3.components.PaneAmbientProvider
import com.buildkt.material3.components.ScreenDisplay
import com.buildkt.material3.components.TopAppBar
import com.buildkt.material3.ExtendedMaterialTheme
import com.buildkt.form.review.MockReviewItemUiState
import com.buildkt.form.review.MockReviewRatingUiState
import com.buildkt.form.review.ui.ReviewLandingPane
import com.buildkt.form.review.ui.ReviewRatingPane
import com.buildkt.form.review.ui.ReviewSummaryPane
import kotlinx.coroutines.delay

@Composable
fun ReviewPreview(
    onLaunch: () -> Unit,
    onTheme: () -> Unit,
    colorScheme: ColorScheme,
    topAppBar: TopAppBar,
    modifier: Modifier = Modifier
) {
    FlowPreview(
        title = stringResource(R.string.review_preview_title),
        shortDescription = stringResource(R.string.review_preview_description),
        onLaunch = onLaunch,
        onTheme = onTheme,
        modifier = modifier
    ) {
        ExtendedMaterialTheme(colorScheme) {
            PaneAmbientProvider(
                topAppBar = topAppBar,
                display = ScreenDisplay.Modal
            ) {
                var contentIndex by remember { mutableIntStateOf(value = 1) }

                LaunchedEffect(Unit) {
                    while (true) {
                        delay(2000L) // Duration to show each composable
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
                        1 -> ReviewLandingPane(
                            state = MockReviewItemUiState,
                            onStartReview = { },
                        )

                        2 -> ReviewRatingPane(
                            state = MockReviewRatingUiState,
                            onRatingSelected = { },
                            onDescriptionChanged = { },
                            onReviewFinished = { },
                        )

                        3 -> ReviewSummaryPane(
                            state = MockReviewRatingUiState,
                            onSubmitReview = { },
                            onChangeReview = { },
                        )
                    }
                }
            }
        }
    }
}