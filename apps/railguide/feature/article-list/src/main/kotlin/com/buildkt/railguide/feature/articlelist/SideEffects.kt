package com.buildkt.railguide.feature.articlelist

import com.buildkt.mvi.sideEffect
import com.buildkt.railguide.domain.Article
import com.buildkt.railguide.domain.ArticleError
import com.buildkt.railguide.domain.repository.ArticleRepository
import com.buildkt.railguide.domain.repository.ArticleResult
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun loadArticles(repository: ArticleRepository) =
    sideEffect<ArticleListUiState, ArticleListIntent> { _, _ ->
        when (val result = repository.getArticles()) {
            is ArticleResult.Success -> {
                val articles = result.data.map { it.toUiModel() }
                val categories = result.data.map { it.category }.distinct().sorted()
                ArticleListIntent.LoadResult.Success(
                    articles = articles,
                    categories = categories,
                    source = result.source,
                )
            }
            is ArticleResult.Error -> {
                val (title, message) = result.error.toUiError()
                ArticleListIntent.LoadResult.Failure(
                    title = title,
                    message = message,
                )
            }
        }
    }

fun refreshArticles(repository: ArticleRepository) =
    sideEffect<ArticleListUiState, ArticleListIntent> { _, _ ->
        when (val result = repository.refreshArticles()) {
            is ArticleResult.Success -> {
                val articles = result.data.map { it.toUiModel() }
                val categories = result.data.map { it.category }.distinct().sorted()
                ArticleListIntent.RefreshResult.Success(
                    articles = articles,
                    categories = categories,
                )
            }
            is ArticleResult.Error -> {
                ArticleListIntent.RefreshResult.Failure(
                    message = result.error.message,
                )
            }
        }
    }

private fun Article.toUiModel(): ArticleUiModel = ArticleUiModel(
    id = id,
    title = title,
    summary = summary,
    category = category,
    updatedAt = formatDate(updatedAtMillis),
)

private fun formatDate(millis: Long): String = try {
    val format = SimpleDateFormat("MMM d, yyyy", Locale.getDefault())
    format.format(Date(millis))
} catch (_: Exception) {
    ""
}

private fun ArticleError.toUiError(): Pair<String, String> = when (this) {
    is ArticleError.NetworkError -> type.defaultMessage.split(".").let { parts ->
        if (parts.size >= 2) {
            parts[0] to parts[1].trim()
        } else {
            "Network Error" to message
        }
    }
    is ArticleError.RemoteError -> errorTitle to message
    is ArticleError.UnknownError -> "Error" to message
}
