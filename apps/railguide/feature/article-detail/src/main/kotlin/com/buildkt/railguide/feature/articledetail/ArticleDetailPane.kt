package com.buildkt.railguide.feature.articledetail

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.buildkt.material3.ExtendedMaterialTheme
import com.buildkt.material3.components.ScreenScaffold
import com.buildkt.material3.tokens.spacers
import com.buildkt.mvi.MviScreen
import com.buildkt.mvi.NavArgument
import com.buildkt.mvi.android.CollectUiEvents
import com.buildkt.mvi.android.UiEvent
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow

@Composable
@MviScreen(
    uiState = ArticleDetailUiState::class,
    intent = ArticleDetailIntent::class,
    requiresInitialState = true,
)
fun ArticleDetailPane(
    state: ArticleDetailUiState,
    onIntent: (ArticleDetailIntent) -> Unit,
    uiEvents: Flow<UiEvent>,
    @NavArgument articleId: String,
    modifier: Modifier = Modifier,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    CollectUiEvents(uiEvents, snackbarHostState)

    LaunchedEffect(articleId) {
        onIntent(ArticleDetailIntent.PaneLaunched(articleId))
    }

    val title = when (state) {
        is ArticleDetailUiState.Success -> state.title
        else -> "Article"
    }

    ScreenScaffold(
        modifier = modifier,
        title = title,
        onBackClicked = { onIntent(ArticleDetailIntent.BackClicked) },
        snackbarHostState = snackbarHostState,
        actions = {
            if (state is ArticleDetailUiState.Success) {
                IconButton(
                    onClick = { onIntent(ArticleDetailIntent.RefreshRequested(articleId)) },
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Refresh",
                    )
                }
            }
        },
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            if (state is ArticleDetailUiState.Success && state.isRefreshing) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }

            Crossfade(
                targetState = state,
                label = "detail_content",
            ) { currentState ->
                when (currentState) {
                    is ArticleDetailUiState.Loading -> LoadingContent()

                    is ArticleDetailUiState.Success -> ArticleContent(
                        category = currentState.category,
                        title = currentState.title,
                        updatedAt = currentState.updatedAt,
                        content = currentState.content,
                    )

                    is ArticleDetailUiState.Error -> ErrorContent(
                        title = currentState.title,
                        message = currentState.message,
                        onRetry = { onIntent(ArticleDetailIntent.RetryClicked(articleId)) },
                    )
                }
            }
        }
    }
}

@Composable
private fun ArticleContent(
    category: String,
    title: String,
    updatedAt: String,
    content: String,
    modifier: Modifier = Modifier,
) {
    SelectionContainer {
        Column(
            modifier = modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(MaterialTheme.spacers.medium),
        ) {
            SuggestionChip(
                onClick = {},
                label = {
                    Text(
                        text = category,
                        style = MaterialTheme.typography.labelSmall,
                    )
                },
            )

            Spacer(modifier = Modifier.height(MaterialTheme.spacers.small))

            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )

            Spacer(modifier = Modifier.height(MaterialTheme.spacers.small))

            Text(
                text = "Last updated: $updatedAt",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.outline,
            )

            Spacer(modifier = Modifier.height(MaterialTheme.spacers.large))

            MarkdownText(content = content)
        }
    }
}

@Composable
private fun MarkdownText(
    content: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text = content,
        style = MaterialTheme.typography.bodyMedium,
        modifier = modifier,
    )
}

@Composable
private fun LoadingContent() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        CircularProgressIndicator()
    }
}

@Composable
private fun ErrorContent(
    title: String,
    message: String,
    onRetry: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(MaterialTheme.spacers.extraLarge),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
        )
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = MaterialTheme.spacers.small),
        )
        TextButton(
            onClick = onRetry,
            modifier = Modifier.padding(top = MaterialTheme.spacers.medium),
        ) {
            Text("Retry")
        }
    }
}

@PreviewLightDark
@Composable
private fun Preview_ArticleDetailPane_Loading() {
    ExtendedMaterialTheme {
        ArticleDetailPane(
            state = ArticleDetailUiState.Loading,
            onIntent = {},
            uiEvents = emptyFlow(),
            articleId = "1",
        )
    }
}

@PreviewLightDark
@Composable
private fun Preview_ArticleDetailPane_Success() {
    ExtendedMaterialTheme {
        ArticleDetailPane(
            state = ArticleDetailUiState.Success(
                title = "Getting Started with Your Rail Pass",
                summary = "Learn how to activate and use your Eurail pass for the first time.",
                content = "Welcome to your European rail adventure! This guide will help you get started...",
                category = "Getting Started",
                updatedAt = "Mar 10, 2024",
            ),
            onIntent = {},
            uiEvents = emptyFlow(),
            articleId = "1",
        )
    }
}

@PreviewLightDark
@Composable
private fun Preview_ArticleDetailPane_Error() {
    ExtendedMaterialTheme {
        ArticleDetailPane(
            state = ArticleDetailUiState.Error(
                title = "Error",
                message = "Something went wrong",
            ),
            onIntent = {},
            uiEvents = emptyFlow(),
            articleId = "1",
        )
    }
}
