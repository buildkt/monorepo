package com.fabrik.delivery

import com.fabrik.feature.restaurants.data.RestaurantRepositoryImpl
import com.fabrik.feature.restaurants.domain.RestaurantRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ActivityComponent
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@EntryPoint
@InstallIn(ActivityComponent::class)
interface DeliveryAppEntryPoint {

    fun getRestaurantRepository(): RestaurantRepository
}

@Module
@InstallIn(SingletonComponent::class)
object DeliveryAppDataModule {

    @Provides
    @Singleton
    fun provideRestaurantRepository(): RestaurantRepository = RestaurantRepositoryImpl()
}