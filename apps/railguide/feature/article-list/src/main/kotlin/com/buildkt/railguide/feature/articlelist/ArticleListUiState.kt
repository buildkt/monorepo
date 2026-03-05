package com.buildkt.railguide.feature.articlelist

import androidx.compose.runtime.Immutable
import com.buildkt.railguide.domain.DataSource

@Immutable
data class ArticleListUiState(
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val articles: List<ArticleUiModel> = emptyList(),
    val filteredArticles: List<ArticleUiModel> = emptyList(),
    val categories: List<String> = emptyList(),
    val selectedCategory: String? = null,
    val error: ErrorUiModel? = null,
    val dataSource: DataSource? = null,
) {
    val isEmpty: Boolean get() = filteredArticles.isEmpty() && !isLoading

    val showStaleDataBanner: Boolean
        get() = dataSource == DataSource.CACHE_STALE || dataSource == DataSource.CACHE_EXPIRED
}

@Immutable
data class ArticleUiModel(
    val id: String,
    val title: String,
    val summary: String,
    val category: String,
    val updatedAt: String,
)

@Immutable
data class ErrorUiModel(
    val title: String,
    val message: String,
)
