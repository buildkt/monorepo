package com.buildkt.railguide.feature.articlelist

import com.buildkt.mvi.TriggersSideEffect
import com.buildkt.railguide.domain.DataSource

sealed interface ArticleListIntent {

    @TriggersSideEffect
    data object PaneLaunched : ArticleListIntent

    @TriggersSideEffect
    data object RefreshRequested : ArticleListIntent

    @TriggersSideEffect
    data object RetryClicked : ArticleListIntent

    data class CategorySelected(val category: String?) : ArticleListIntent

    @TriggersSideEffect
    data class ArticleClicked(val articleId: String) : ArticleListIntent

    sealed interface LoadResult : ArticleListIntent {

        data class Success(
            val articles: List<ArticleUiModel>,
            val categories: List<String>,
            val source: DataSource,
        ) : LoadResult

        data class Failure(
            val title: String,
            val message: String,
        ) : LoadResult
    }

    sealed interface RefreshResult : ArticleListIntent {

        data class Success(
            val articles: List<ArticleUiModel>,
            val categories: List<String>,
        ) : RefreshResult

        data class Failure(
            val message: String,
        ) : RefreshResult
    }
}
