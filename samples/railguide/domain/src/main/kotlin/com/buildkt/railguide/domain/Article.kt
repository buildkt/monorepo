package com.buildkt.railguide.domain

data class Article(
    val id: String,
    val title: String,
    val summary: String,
    val content: String,
    val updatedAtMillis: Long,
    val category: String,
)
