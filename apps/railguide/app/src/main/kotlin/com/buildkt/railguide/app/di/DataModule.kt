package com.buildkt.railguide.app.di

import com.buildkt.railguide.data.ArticleRepositoryImpl
import com.buildkt.railguide.data.cache.ArticleCache
import com.buildkt.railguide.data.cache.InMemoryArticleCache
import com.buildkt.railguide.data.remote.ArticleRemoteDataSource
import com.buildkt.railguide.data.remote.MockArticleRemoteDataSource
import com.buildkt.railguide.domain.repository.ArticleRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DataModule {

    @Provides
    @Singleton
    fun provideArticleCache(): ArticleCache = InMemoryArticleCache()

    @Provides
    @Singleton
    fun provideArticleRemoteDataSource(): ArticleRemoteDataSource =
        MockArticleRemoteDataSource(
            errorProbability = 0.15f,
            simulateNetworkDelay = true,
        )

    @Provides
    @Singleton
    fun provideArticleRepository(
        remoteDataSource: ArticleRemoteDataSource,
        cache: ArticleCache,
    ): ArticleRepository = ArticleRepositoryImpl(
        remoteDataSource = remoteDataSource,
        cache = cache,
    )
}
