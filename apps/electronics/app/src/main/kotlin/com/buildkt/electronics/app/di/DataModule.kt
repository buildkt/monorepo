package com.buildkt.electronics.app.di

import android.content.Context
import androidx.room.Room
import com.buildkt.electronics.data.FavoriteRepositoryImpl
import com.buildkt.electronics.data.OrderRepositoryImpl
import com.buildkt.electronics.data.ProductRepositoryImpl
import com.buildkt.electronics.data.SettingsRepositoryImpl
import com.buildkt.electronics.data.UserRepositoryImpl
import com.buildkt.electronics.data.local.ElectronicsDatabase
import com.buildkt.electronics.data.local.FavoriteDao
import com.buildkt.electronics.data.local.OrderDao
import com.buildkt.electronics.data.local.ProductDao
import com.buildkt.electronics.data.local.UserDao
import com.buildkt.electronics.domain.repository.FavoriteRepository
import com.buildkt.electronics.domain.repository.OrderRepository
import com.buildkt.electronics.domain.repository.ProductRepository
import com.buildkt.electronics.domain.repository.SettingsRepository
import com.buildkt.electronics.domain.repository.UserRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal object DataModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): ElectronicsDatabase =
        Room.databaseBuilder(
            context,
            ElectronicsDatabase::class.java,
            "electronics.db"
        ).build()

    @Provides
    @Singleton
    fun provideProductDao(database: ElectronicsDatabase): ProductDao =
        database.productDao()

    @Provides
    @Singleton
    fun provideOrderDao(database: ElectronicsDatabase): OrderDao =
        database.orderDao()

    @Provides
    @Singleton
    fun provideUserDao(database: ElectronicsDatabase): UserDao =
        database.userDao()

    @Provides
    @Singleton
    fun provideFavoriteDao(database: ElectronicsDatabase): FavoriteDao =
        database.favoriteDao()

    @Provides
    @Singleton
    fun provideProductRepository(productDao: ProductDao): ProductRepository =
        ProductRepositoryImpl(productDao)

    @Provides
    @Singleton
    fun provideOrderRepository(orderDao: OrderDao): OrderRepository =
        OrderRepositoryImpl(orderDao)

    @Provides
    @Singleton
    fun provideUserRepository(
        @ApplicationContext context: Context,
        userDao: UserDao
    ): UserRepository =
        UserRepositoryImpl(context, userDao)

    @Provides
    @Singleton
    fun provideFavoriteRepository(favoriteDao: FavoriteDao): FavoriteRepository =
        FavoriteRepositoryImpl(favoriteDao)

    @Provides
    @Singleton
    fun provideSettingsRepository(@ApplicationContext context: Context): SettingsRepository =
        SettingsRepositoryImpl(context)
}
