package com.buildkt.pricetrack.composition.dependencies

import android.content.Context
import androidx.room.Room
import com.buildkt.pricetrack.data.PriceRepositoryImpl
import com.buildkt.pricetrack.data.ProductRepositoryImpl
import com.buildkt.pricetrack.data.SupermarketRepositoryImpl
import com.buildkt.pricetrack.data.local.PriceDao
import com.buildkt.pricetrack.data.local.PriceTrackDatabase
import com.buildkt.pricetrack.data.local.ProductDao
import com.buildkt.pricetrack.data.local.SupermarketDao
import com.buildkt.pricetrack.domain.repository.PriceRepository
import com.buildkt.pricetrack.domain.repository.ProductRepository
import com.buildkt.pricetrack.domain.repository.SupermarketRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal object DataModule {

    private const val DatabaseName = "price_track.db"
    private const val DatabaseSeedPath = "database/supermarkets_seed.db"

    @Provides
    @Singleton
    fun providePriceTrackDatabase(@ApplicationContext context: Context): PriceTrackDatabase = Room
        .databaseBuilder(context, PriceTrackDatabase::class.java, DatabaseName)
        .createFromAsset(databaseFilePath = DatabaseSeedPath)
        .build()

    @Provides
    @Singleton
    fun providePriceDao(database: PriceTrackDatabase): PriceDao = database.priceDao()

    @Provides
    @Singleton
    fun provideProductDao(database: PriceTrackDatabase): ProductDao = database.productDao()

    @Provides
    @Singleton
    fun provideSupermarketDao(database: PriceTrackDatabase): SupermarketDao = database.supermarketDao()

    @Provides
    @Singleton
    fun providePriceRepository(priceDao: PriceDao, supermarketDao: SupermarketDao, ): PriceRepository =
        PriceRepositoryImpl(priceDao = priceDao, supermarketDao = supermarketDao)

    @Provides
    @Singleton
    fun provideProductRepository(priceDao: PriceDao, productDao: ProductDao): ProductRepository =
        ProductRepositoryImpl(productDao = productDao, priceDao = priceDao)

    @Provides
    @Singleton
    fun provideSupermarketRepository(supermarketDao: SupermarketDao): SupermarketRepository =
        SupermarketRepositoryImpl(supermarketDao = supermarketDao)
}
