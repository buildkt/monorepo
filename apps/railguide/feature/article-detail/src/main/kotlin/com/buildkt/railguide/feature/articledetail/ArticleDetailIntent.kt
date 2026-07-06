package com.buildkt.railguide.feature.articledetail

sealed interface ArticleDetailIntent {
    data class PaneLaunched(val articleId: String) : ArticleDetailIntent
    data object BackClicked : ArticleDetailIntent
    data class RefreshRequested(val articleId: String) : ArticleDetailIntent
    data class RetryClicked(val articleId: String) : ArticleDetailIntent

    sealed interface LoadResult : ArticleDetailIntent {

        data class Success(
            val title: String,
            val summary: String,
            val content: String,
            val category: String,
            val updatedAt: String,
        ) : LoadResult

        data class Failure(val title: String, val message: String,) : LoadResult
    }

    sealed interface RefreshResult : ArticleDetailIntent {

        data class Success(
            val title: String,
            val summary: String,
            val content: String,
            val category: String,
            val updatedAt: String,
        ) : RefreshResult

        data class Failure(val message: String,) : RefreshResult
    }
}
