package com.buildkt.railguide.data.remote.dto

import com.buildkt.railguide.data.cache.CachedArticle
import com.buildkt.railguide.domain.Article
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

data class ArticleDto(
    val id: String,
    val title: String,
    val summary: String,
    val content: String,
    val updatedAt: String,
    val category: String,
) {
    fun toDomain(): Article = Article(
        id = id,
        title = title,
        summary = summary,
        content = content,
        updatedAtMillis = parseIsoDate(updatedAt),
        category = category,
    )

    fun toCached(): CachedArticle = CachedArticle(
        id = id,
        title = title,
        summary = summary,
        content = content,
        updatedAtMillis = parseIsoDate(updatedAt),
        category = category,
    )

    private fun parseIsoDate(isoDate: String): Long {
        return try {
            val format = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US)
            format.timeZone = TimeZone.getTimeZone("UTC")
            format.parse(isoDate)?.time ?: 0L
        } catch (_: Exception) {
            0L
        }
    }
}

data class ErrorDto(
    val errorCode: String,
    val errorTitle: String,
    val errorMessage: String,
)
