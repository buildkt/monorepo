package com.buildkt.railguide.domain.repository

import com.buildkt.railguide.domain.Article
import com.buildkt.railguide.domain.ArticleError
import com.buildkt.railguide.domain.DataSource
import kotlinx.coroutines.flow.Flow

interface ArticleRepository {

    suspend fun getArticles(forceRefresh: Boolean = false): ArticleResult<List<Article>>

    suspend fun getArticleById(id: String, forceRefresh: Boolean = false): ArticleResult<Article>

    suspend fun refreshArticles(): ArticleResult<List<Article>>

    fun observeArticles(): Flow<List<Article>?>
}

sealed class ArticleResult<out T> {

    data class Success<T>(
        val data: T,
        val source: DataSource,
    ) : ArticleResult<T>()

    data class Error(
        val error: ArticleError,
    ) : ArticleResult<Nothing>()
}
