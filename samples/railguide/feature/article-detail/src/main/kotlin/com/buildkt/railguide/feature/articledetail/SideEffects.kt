package com.buildkt.railguide.feature.articledetail

import com.buildkt.mvi.sideEffect
import com.buildkt.railguide.domain.ArticleError
import com.buildkt.railguide.domain.repository.ArticleRepository
import com.buildkt.railguide.domain.repository.ArticleResult
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun loadArticleDetail(repository: ArticleRepository) =
    sideEffect<ArticleDetailUiState, ArticleDetailIntent> { _, intent ->
        val articleId = when (intent) {
            is ArticleDetailIntent.PaneLaunched -> intent.articleId
            is ArticleDetailIntent.RetryClicked -> intent.articleId
            else -> return@sideEffect null
        }

        when (val result = repository.getArticleById(articleId)) {
            is ArticleResult.Success -> {
                val article = result.data
                ArticleDetailIntent.LoadResult.Success(
                    title = article.title,
                    summary = article.summary,
                    content = article.content,
                    category = article.category,
                    updatedAt = formatDate(article.updatedAtMillis),
                )
            }
            is ArticleResult.Error -> {
                val (title, message) = result.error.toUiError()
                ArticleDetailIntent.LoadResult.Failure(
                    title = title,
                    message = message,
                )
            }
        }
    }

fun refreshArticleDetail(repository: ArticleRepository) =
    sideEffect<ArticleDetailUiState, ArticleDetailIntent> { _, intent ->
        if (intent !is ArticleDetailIntent.RefreshRequested) return@sideEffect null

        when (val result = repository.getArticleById(intent.articleId, forceRefresh = true)) {
            is ArticleResult.Success -> {
                val article = result.data
                ArticleDetailIntent.RefreshResult.Success(
                    title = article.title,
                    summary = article.summary,
                    content = article.content,
                    category = article.category,
                    updatedAt = formatDate(article.updatedAtMillis),
                )
            }
            is ArticleResult.Error -> {
                ArticleDetailIntent.RefreshResult.Failure(
                    message = result.error.message,
                )
            }
        }
    }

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
