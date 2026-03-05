package com.buildkt.railguide.feature.articledetail

import com.buildkt.mvi.Reducer

val ArticleDetailReducer: Reducer<ArticleDetailUiState, ArticleDetailIntent> =
    Reducer { state, intent ->
        when (intent) {
            is ArticleDetailIntent.PaneLaunched -> ArticleDetailUiState.Loading

            ArticleDetailIntent.BackClicked -> state

            is ArticleDetailIntent.RefreshRequested -> {
                when (state) {
                    is ArticleDetailUiState.Success -> state.copy(isRefreshing = true)
                    else -> state
                }
            }

            is ArticleDetailIntent.RetryClicked -> ArticleDetailUiState.Loading

            is ArticleDetailIntent.LoadResult.Success -> ArticleDetailUiState.Success(
                title = intent.title,
                summary = intent.summary,
                content = intent.content,
                category = intent.category,
                updatedAt = intent.updatedAt,
            )

            is ArticleDetailIntent.LoadResult.Failure -> ArticleDetailUiState.Error(
                title = intent.title,
                message = intent.message,
            )

            is ArticleDetailIntent.RefreshResult.Success -> ArticleDetailUiState.Success(
                title = intent.title,
                summary = intent.summary,
                content = intent.content,
                category = intent.category,
                updatedAt = intent.updatedAt,
                isRefreshing = false,
            )

            is ArticleDetailIntent.RefreshResult.Failure -> {
                when (state) {
                    is ArticleDetailUiState.Success -> state.copy(isRefreshing = false)
                    else -> state
                }
            }
        }
    }
