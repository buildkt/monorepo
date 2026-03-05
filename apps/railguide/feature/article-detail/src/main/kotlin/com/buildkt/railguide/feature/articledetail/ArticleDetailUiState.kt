package com.buildkt.railguide.feature.articledetail

import androidx.compose.runtime.Immutable

sealed interface ArticleDetailUiState {

    data object Loading : ArticleDetailUiState

    @Immutable
    data class Success(
        val title: String,
        val summary: String,
        val content: String,
        val category: String,
        val updatedAt: String,
        val isRefreshing: Boolean = false,
    ) : ArticleDetailUiState

    @Immutable
    data class Error(
        val title: String,
        val message: String,
    ) : ArticleDetailUiState
}
