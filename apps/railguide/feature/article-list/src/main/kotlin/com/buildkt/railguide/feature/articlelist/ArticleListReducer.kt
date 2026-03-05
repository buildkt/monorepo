package com.buildkt.railguide.feature.articlelist

import com.buildkt.mvi.Reducer
import com.buildkt.railguide.domain.Article
import com.buildkt.railguide.domain.DataSource

val ArticleListReducer: Reducer<ArticleListUiState, ArticleListIntent> =
    Reducer { state, intent ->
        when (intent) {
            ArticleListIntent.PaneLaunched -> state.copy(
                isLoading = true,
                error = null,
            )

            ArticleListIntent.RefreshRequested -> state.copy(
                isRefreshing = true,
            )

            ArticleListIntent.RetryClicked -> state.copy(
                isLoading = true,
                error = null,
            )

            is ArticleListIntent.CategorySelected -> {
                val filtered = filterArticles(state.articles, intent.category)
                state.copy(
                    selectedCategory = intent.category,
                    filteredArticles = filtered,
                )
            }

            is ArticleListIntent.ArticleClicked -> state

            is ArticleListIntent.LoadResult.Success -> {
                val filtered = filterArticles(intent.articles, state.selectedCategory)
                state.copy(
                    isLoading = false,
                    isRefreshing = false,
                    articles = intent.articles,
                    filteredArticles = filtered,
                    categories = intent.categories,
                    dataSource = intent.source,
                    error = null,
                )
            }

            is ArticleListIntent.LoadResult.Failure -> state.copy(
                isLoading = false,
                isRefreshing = false,
                error = ErrorUiModel(
                    title = intent.title,
                    message = intent.message,
                ),
            )

            is ArticleListIntent.RefreshResult.Success -> state.copy(
                isRefreshing = false,
                articles = intent.articles,
                filteredArticles = intent.articles.filter { it.category == state.selectedCategory },
                categories = intent.categories,
                dataSource = DataSource.NETWORK,
            )

            is ArticleListIntent.RefreshResult.Failure -> state.copy(
                isRefreshing = false,
            )
        }
    }

private fun filterArticles(articles: List<ArticleUiModel>, category: String?): List<ArticleUiModel> {
    return if (category == "All") {
        articles
    } else {
        articles.filter { it.category == category }
    }
}
