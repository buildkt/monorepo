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
import com.buildkt.material3.ExtendedMaterialTheme
import com.buildkt.railguide.domain.DataSource
import com.buildkt.railguide.feature.articledetail.ArticleDetailPane
import com.buildkt.railguide.feature.articledetail.ArticleDetailUiState
import com.buildkt.railguide.feature.articlelist.ArticleListPane
import com.buildkt.railguide.feature.articlelist.ArticleListUiState
import com.buildkt.railguide.feature.articlelist.ArticleUiModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.emptyFlow

@Composable
fun RailGuidePreviewPane(
    onLaunch: () -> Unit,
    onTheme: () -> Unit,
    colorScheme: ColorScheme,
    modifier: Modifier = Modifier,
) {
    FlowPreview(
        title = stringResource(R.string.railguide_preview_title),
        description = stringResource(R.string.railguide_preview_description),
        onLaunch = onLaunch,
        onTheme = onTheme,
        modifier = modifier,
    ) {
        ExtendedMaterialTheme(colorScheme) {
            var contentIndex by remember { mutableIntStateOf(value = 1) }

            LaunchedEffect(Unit) {
                while (true) {
                    delay(3000L)
                    contentIndex = contentIndex % 2 + 1
                }
            }

            AnimatedContent(
                targetState = contentIndex,
                transitionSpec = {
                    fadeIn(animationSpec = tween(durationMillis = 600)) togetherWith
                        fadeOut(animationSpec = tween(durationMillis = 800))
                },
            ) { index ->
                when (index) {
                    1 -> ArticleListPane(
                        state = ArticleListUiState(
                            isLoading = false,
                            articles = sampleArticles,
                            filteredArticles = sampleArticles,
                            categories = listOf("Getting Started", "Planning", "Practical Info"),
                            dataSource = DataSource.NETWORK,
                        ),
                        onIntent = {},
                        uiEvents = emptyFlow(),
                        modifier = Modifier.consumeWindowInsets(ScaffoldDefaults.contentWindowInsets),
                    )
                    2 -> ArticleDetailPane(
                        state = ArticleDetailUiState.Success(
                            title = "Getting Started with Your Rail Pass",
                            summary = "Learn how to activate and use your Eurail pass for the first time.",
                            content = """
## Activation

Before your first journey, you need to activate your pass:

1. **Mobile Pass**: Open the Rail Planner app and follow the activation steps
2. **Paper Pass**: Fill in your passport details and travel dates

## Tips for Success

- Download offline maps in the Rail Planner app
- Check schedules the day before travel
- Arrive at stations **15-20 minutes** early
                            """.trimIndent(),
                            category = "Getting Started",
                            updatedAt = "Mar 10, 2024",
                        ),
                        onIntent = {},
                        uiEvents = emptyFlow(),
                        articleId = "1",
                        modifier = Modifier.consumeWindowInsets(ScaffoldDefaults.contentWindowInsets),
                    )
                }
            }
        }
    }
}

private val sampleArticles = listOf(
    ArticleUiModel(
        id = "1",
        title = "Getting Started with Your Rail Pass",
        summary = "Learn how to activate and use your Eurail pass for the first time.",
        category = "Getting Started",
        updatedAt = "Mar 10, 2024",
    ),
    ArticleUiModel(
        id = "2",
        title = "Seat Reservations Explained",
        summary = "Understanding when and how to reserve seats on European trains.",
        category = "Planning",
        updatedAt = "Mar 8, 2024",
    ),
    ArticleUiModel(
        id = "3",
        title = "Night Trains: A Complete Guide",
        summary = "Everything you need to know about overnight train travel in Europe.",
        category = "Train Types",
        updatedAt = "Mar 5, 2024",
    ),
)
