package com.buildkt.railguide.data.cache

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

data class CachedArticle(
    val id: String,
    val title: String,
    val summary: String,
    val content: String,
    val updatedAtMillis: Long,
    val category: String,
)

data class CachedArticleList(
    val articles: List<CachedArticle>,
)

data class CacheEntry<T>(
    val data: T,
    val cachedAtMillis: Long = System.currentTimeMillis(),
) {
    fun isFresh(): Boolean = age() == CacheAge.FRESH

    fun age(): CacheAge {
        val ageMillis = System.currentTimeMillis() - cachedAtMillis
        return when {
            ageMillis < FRESH_DURATION_MILLIS -> CacheAge.FRESH
            ageMillis < STALE_DURATION_MILLIS -> CacheAge.STALE
            else -> CacheAge.EXPIRED
        }
    }

    companion object {
        private const val FRESH_DURATION_MILLIS = 5 * 60 * 1000L // 5 minutes
        private const val STALE_DURATION_MILLIS = 60 * 60 * 1000L // 1 hour
    }
}

enum class CacheAge {
    FRESH,
    STALE,
    EXPIRED,
}

interface ArticleCache {

    fun getArticleList(): CacheEntry<CachedArticleList>?

    fun cacheArticleList(articles: List<CachedArticle>)

    fun getArticleDetail(id: String): CacheEntry<CachedArticle>?

    fun cacheArticleDetail(article: CachedArticle)

    fun observeArticleList(): Flow<CacheEntry<CachedArticleList>?>

    fun clear()
}

class InMemoryArticleCache : ArticleCache {

    private val articleListFlow = MutableStateFlow<CacheEntry<CachedArticleList>?>(null)
    private val articleDetails = mutableMapOf<String, CacheEntry<CachedArticle>>()

    override fun getArticleList(): CacheEntry<CachedArticleList>? = articleListFlow.value

    override fun cacheArticleList(articles: List<CachedArticle>) {
        val entry = CacheEntry(CachedArticleList(articles))
        articleListFlow.value = entry
        articles.forEach { article ->
            articleDetails[article.id] = CacheEntry(article, entry.cachedAtMillis)
        }
    }

    override fun getArticleDetail(id: String): CacheEntry<CachedArticle>? = articleDetails[id]

    override fun cacheArticleDetail(article: CachedArticle) {
        articleDetails[article.id] = CacheEntry(article)
    }

    override fun observeArticleList(): Flow<CacheEntry<CachedArticleList>?> = articleListFlow

    override fun clear() {
        articleListFlow.value = null
        articleDetails.clear()
    }
}
