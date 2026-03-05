package com.buildkt.railguide.data

import com.buildkt.railguide.data.cache.ArticleCache
import com.buildkt.railguide.data.cache.CacheAge
import com.buildkt.railguide.data.cache.CachedArticle
import com.buildkt.railguide.data.remote.ArticleRemoteDataSource
import com.buildkt.railguide.data.remote.RemoteResult
import com.buildkt.railguide.domain.Article
import com.buildkt.railguide.domain.DataSource
import com.buildkt.railguide.domain.repository.ArticleRepository
import com.buildkt.railguide.domain.repository.ArticleResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ArticleRepositoryImpl(
    private val remoteDataSource: ArticleRemoteDataSource,
    private val cache: ArticleCache,
) : ArticleRepository {

    override suspend fun getArticles(forceRefresh: Boolean): ArticleResult<List<Article>> {
        val cachedEntry = cache.getArticleList()

        if (!forceRefresh && cachedEntry != null && cachedEntry.isFresh()) {
            return ArticleResult.Success(
                data = cachedEntry.data.articles.map { it.toDomain() },
                source = DataSource.CACHE_FRESH,
            )
        }

        return when (val result = remoteDataSource.getArticles()) {
            is RemoteResult.Success -> {
                val articles = result.data
                cache.cacheArticleList(articles.map { it.toCached() })
                ArticleResult.Success(
                    data = articles.map { it.toDomain() },
                    source = DataSource.NETWORK,
                )
            }
            is RemoteResult.Error -> {
                if (cachedEntry != null) {
                    val source = when (cachedEntry.age()) {
                        CacheAge.FRESH -> DataSource.CACHE_FRESH
                        CacheAge.STALE -> DataSource.CACHE_STALE
                        CacheAge.EXPIRED -> DataSource.CACHE_EXPIRED
                    }
                    ArticleResult.Success(
                        data = cachedEntry.data.articles.map { it.toDomain() },
                        source = source,
                    )
                } else {
                    ArticleResult.Error(result.error)
                }
            }
        }
    }

    override suspend fun getArticleById(id: String, forceRefresh: Boolean): ArticleResult<Article> {
        val cachedEntry = cache.getArticleDetail(id)

        if (!forceRefresh && cachedEntry != null && cachedEntry.isFresh()) {
            return ArticleResult.Success(
                data = cachedEntry.data.toDomain(),
                source = DataSource.CACHE_FRESH,
            )
        }

        return when (val result = remoteDataSource.getArticleById(id)) {
            is RemoteResult.Success -> {
                val article = result.data
                cache.cacheArticleDetail(article.toCached())
                ArticleResult.Success(
                    data = article.toDomain(),
                    source = DataSource.NETWORK,
                )
            }
            is RemoteResult.Error -> {
                if (cachedEntry != null) {
                    val source = when (cachedEntry.age()) {
                        CacheAge.FRESH -> DataSource.CACHE_FRESH
                        CacheAge.STALE -> DataSource.CACHE_STALE
                        CacheAge.EXPIRED -> DataSource.CACHE_EXPIRED
                    }
                    ArticleResult.Success(
                        data = cachedEntry.data.toDomain(),
                        source = source,
                    )
                } else {
                    ArticleResult.Error(result.error)
                }
            }
        }
    }

    override suspend fun refreshArticles(): ArticleResult<List<Article>> {
        return when (val result = remoteDataSource.getArticles()) {
            is RemoteResult.Success -> {
                val articles = result.data
                cache.cacheArticleList(articles.map { it.toCached() })
                ArticleResult.Success(
                    data = articles.map { it.toDomain() },
                    source = DataSource.NETWORK,
                )
            }
            is RemoteResult.Error -> {
                ArticleResult.Error(result.error)
            }
        }
    }

    override fun observeArticles(): Flow<List<Article>?> {
        return cache.observeArticleList().map { entry ->
            entry?.data?.articles?.map { it.toDomain() }
        }
    }

    private fun CachedArticle.toDomain(): Article = Article(
        id = id,
        title = title,
        summary = summary,
        content = content,
        updatedAtMillis = updatedAtMillis,
        category = category,
    )
}
