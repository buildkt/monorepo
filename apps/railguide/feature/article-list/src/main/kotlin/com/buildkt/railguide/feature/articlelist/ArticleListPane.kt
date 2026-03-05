package com.buildkt.railguide.feature.articlelist

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.buildkt.material3.ExtendedMaterialTheme
import com.buildkt.material3.components.ScreenScaffold
import com.buildkt.material3.tokens.spacers
import com.buildkt.mvi.MviScreen
import com.buildkt.mvi.android.CollectUiEvents
import com.buildkt.mvi.android.UiEvent
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow

@Composable
@MviScreen(
    uiState = ArticleListUiState::class,
    intent = ArticleListIntent::class,
)
fun ArticleListPane(
    state: ArticleListUiState,
    onIntent: (ArticleListIntent) -> Unit,
    uiEvents: Flow<UiEvent>,
    modifier: Modifier = Modifier,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    CollectUiEvents(uiEvents, snackbarHostState)

    LaunchedEffect(Unit) {
        onIntent(ArticleListIntent.PaneLaunched)
    }

    ScreenScaffold(
        modifier = modifier,
        title = "Help Articles",
        onBackClicked = null,
        snackbarHostState = snackbarHostState,
        isLoading = state.isLoading,
    ) {
        Crossfade(
            targetState = state.isLoading && state.articles.isEmpty(),
            label = "content_crossfade",
        ) { isInitialLoading ->
            when {
                isInitialLoading -> LoadingContent()

                state.error != null && state.articles.isEmpty() -> ErrorContent(
                    error = state.error,
                    onRetry = { onIntent(ArticleListIntent.RetryClicked) },
                )

                else -> ArticleListContent(
                    state = state,
                    onIntent = onIntent,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ArticleListContent(
    state: ArticleListUiState,
    onIntent: (ArticleListIntent) -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize()) {
        AnimatedVisibility(
            visible = state.showStaleDataBanner,
            enter = expandVertically(),
            exit = shrinkVertically(),
        ) {
            StaleDataBanner()
        }

        if (state.categories.isNotEmpty()) {
            CategoryFilterBar(
                categories = state.categories,
                selectedCategory = state.selectedCategory,
                onCategorySelected = { onIntent(ArticleListIntent.CategorySelected(it)) },
            )
        }

        PullToRefreshBox(
            isRefreshing = state.isRefreshing,
            onRefresh = { onIntent(ArticleListIntent.RefreshRequested) },
            modifier = Modifier.fillMaxSize(),
        ) {
            if (state.isEmpty) {
                EmptyContent(
                    hasFilter = state.selectedCategory != null,
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(MaterialTheme.spacers.medium),
                    verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacers.small),
                ) {
                    items(
                        items = state.filteredArticles,
                        key = { it.id },
                    ) { article ->
                        ArticleCard(
                            article = article,
                            onClick = { onIntent(ArticleListIntent.ArticleClicked(article.id)) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CategoryFilterBar(
    categories: List<String>,
    selectedCategory: String?,
    onCategorySelected: (String?) -> Unit,
) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacers.small),
    ) {
        item {
            FilterChip(
                selected = selectedCategory == null,
                onClick = { onCategorySelected(null) },
                label = { Text("All") },
                modifier = Modifier.padding(start = MaterialTheme.spacers.medium),
            )
        }
        itemsIndexed(categories) { index, category ->
            FilterChip(
                selected = selectedCategory == category,
                onClick = {
                    onCategorySelected(if (selectedCategory == category) null else category)
                },
                label = { Text(category) },
                modifier = if (index == categories.lastIndex) {
                    Modifier.padding(end = MaterialTheme.spacers.medium)
                } else {
                    Modifier
                },
            )
        }
    }
}

@Composable
private fun StaleDataBanner() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.tertiaryContainer,
    ) {
        Row(
            modifier = Modifier.padding(
                horizontal = MaterialTheme.spacers.medium,
                vertical = MaterialTheme.spacers.small,
            ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacers.small),
        ) {
            Icon(
                imageVector = Icons.Default.Warning,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onTertiaryContainer,
            )
            Text(
                text = "Showing cached data. Pull to refresh.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onTertiaryContainer,
            )
        }
    }
}

@Composable
private fun ArticleCard(
    article: ArticleUiModel,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(
            modifier = Modifier.padding(MaterialTheme.spacers.medium),
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacers.small),
        ) {
            Text(
                text = article.category,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = article.title,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = article.summary,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = article.updatedAt,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.outline,
            )
        }
    }
}

@Composable
private fun LoadingContent() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(MaterialTheme.spacers.medium),
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacers.small),
    ) {
        repeat(5) {
            ShimmerCard()
        }
    }
}

@Composable
private fun ShimmerCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(
            modifier = Modifier.padding(MaterialTheme.spacers.medium),
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacers.small),
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth(0.3f)
                    .padding(vertical = 4.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                shape = MaterialTheme.shapes.small,
            ) {
                Text(" ", style = MaterialTheme.typography.labelSmall)
            }
            Surface(
                modifier = Modifier
                    .fillMaxWidth(0.8f)
                    .padding(vertical = 4.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                shape = MaterialTheme.shapes.small,
            ) {
                Text(" ", style = MaterialTheme.typography.titleMedium)
            }
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                shape = MaterialTheme.shapes.small,
            ) {
                Text(" \n ", style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Composable
private fun EmptyContent(hasFilter: Boolean) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(MaterialTheme.spacers.extraLarge),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = if (hasFilter) "No results" else "No articles",
            style = MaterialTheme.typography.titleLarge,
        )
        Text(
            text = if (hasFilter) {
                "Try adjusting your search or filters"
            } else {
                "No help articles available yet"
            },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun ErrorContent(
    error: ErrorUiModel,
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
            text = error.title,
            style = MaterialTheme.typography.titleLarge,
        )
        Text(
            text = error.message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = MaterialTheme.spacers.small),
        )
        androidx.compose.material3.TextButton(
            onClick = onRetry,
            modifier = Modifier.padding(top = MaterialTheme.spacers.medium),
        ) {
            Text("Retry")
        }
    }
}

@PreviewLightDark
@Composable
private fun Preview_ArticleListPane_Loading() {
    ExtendedMaterialTheme {
        ArticleListPane(
            state = ArticleListUiState(isLoading = true),
            onIntent = {},
            uiEvents = emptyFlow(),
        )
    }
}

@PreviewLightDark
@Composable
private fun Preview_ArticleListPane_WithArticles() {
    ExtendedMaterialTheme {
        ArticleListPane(
            state = ArticleListUiState(
                isLoading = false,
                articles = listOf(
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
                ),
                filteredArticles = listOf(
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
                ),
                categories = listOf("Getting Started", "Planning", "Practical Info"),
            ),
            onIntent = {},
            uiEvents = emptyFlow(),
        )
    }
}
