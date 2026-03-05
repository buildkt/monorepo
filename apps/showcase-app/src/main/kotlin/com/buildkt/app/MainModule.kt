package com.buildkt.app

import android.content.Context
import androidx.room.Room
import com.buildkt.feature.address.data.AddressRepositoryImpl
import com.buildkt.feature.address.data.local.AddressDao
import com.buildkt.feature.address.domain.AddressRepository
import com.buildkt.feature.product.data.ProductRepositoryImpl
import com.buildkt.feature.product.data.remote.FakeProductApiService
import com.buildkt.feature.product.domain.repository.ProductRepository
import com.buildkt.habit.domain.repository.HabitRepository
import com.buildkt.feature.restaurants.data.RestaurantRepositoryImpl
import com.buildkt.feature.restaurants.domain.RestaurantRepository
import com.buildkt.feature.userinfo.data.UserInfoRepositoryImpl
import com.buildkt.feature.userinfo.data.local.UserInfoDao
import com.buildkt.feature.userinfo.domain.UserInfoRepository
import com.buildkt.habit.domain.repository.PredefinedHabitRepository
import com.buildkt.habit.domain.repository.LanguageRepository
import com.buildkt.habit.domain.repository.ThemeRepository
import com.buildkt.railguide.data.ArticleRepositoryImpl
import com.buildkt.railguide.data.cache.InMemoryArticleCache
import com.buildkt.railguide.data.remote.MockArticleRemoteDataSource
import com.buildkt.railguide.domain.repository.ArticleRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ActivityComponent
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@EntryPoint
@InstallIn(ActivityComponent::class)
interface DeliveryAppEntryPoint {

    fun getAddressRepository(): AddressRepository

    fun getRestaurantRepository(): RestaurantRepository
}

@EntryPoint
@InstallIn(ActivityComponent::class)
interface ShowcaseAppEntryPoint {

    fun getAddressRepository(): AddressRepository

    fun getProductRepository(): ProductRepository

    fun getRestaurantRepository(): RestaurantRepository

    fun getUserInfoRepository(): UserInfoRepository

    fun getHabitRepository(): HabitRepository

    fun getPredefinedHabitRepository(): PredefinedHabitRepository

    fun getThemeRepository(): ThemeRepository

    fun getLanguageRepository(): LanguageRepository

    fun getArticleRepository(): ArticleRepository
}

@Module
@InstallIn(SingletonComponent::class)
object ShowcaseAppDataModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): MainDatabase = Room
        .databaseBuilder(context, MainDatabase::class.java, "showcase_database")
        .build()

    @Provides
    @Singleton
    fun provideAddressDao(database: MainDatabase): AddressDao = database.addressDao()

    @Provides
    @Singleton
    fun provideUserInfoDao(database: MainDatabase): UserInfoDao = database.userInfoDao()

    @Provides
    @Singleton
    fun provideAddressRepository(addressDao: AddressDao): AddressRepository =
        AddressRepositoryImpl(addressDao)

    @Provides
    @Singleton
    fun provideProductRepository(): ProductRepository =
        ProductRepositoryImpl(apiService = FakeProductApiService())

    @Provides
    @Singleton
    fun provideRestaurantRepository(): RestaurantRepository =
        RestaurantRepositoryImpl()

    @Provides
    @Singleton
    fun provideUserInfoRepository(addressDao: AddressDao, userInfoDao: UserInfoDao): UserInfoRepository =
        UserInfoRepositoryImpl(addressDao, userInfoDao)

    @Provides
    @Singleton
    fun provideArticleRepository(): ArticleRepository =
        ArticleRepositoryImpl(
            remoteDataSource = MockArticleRemoteDataSource(
                errorProbability = 0.15f,
                simulateNetworkDelay = true,
            ),
            cache = InMemoryArticleCache(),
        )
}