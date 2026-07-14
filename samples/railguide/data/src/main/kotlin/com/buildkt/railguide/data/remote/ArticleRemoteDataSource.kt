package com.buildkt.railguide.data.remote

import com.buildkt.railguide.data.remote.dto.ArticleDto
import com.buildkt.railguide.domain.ArticleError

interface ArticleRemoteDataSource {

    suspend fun getArticles(): RemoteResult<List<ArticleDto>>

    suspend fun getArticleById(id: String): RemoteResult<ArticleDto>
}

sealed class RemoteResult<out T> {

    data class Success<T>(val data: T) : RemoteResult<T>()

    data class Error(val error: ArticleError) : RemoteResult<Nothing>()
}
