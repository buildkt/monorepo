package com.buildkt.pricetrack.composition.dependencies

import android.content.Context
import androidx.room.Room
import com.buildkt.pricetrack.data.local.PendingImages
import com.buildkt.pricetrack.data.local.PriceDao
import com.buildkt.pricetrack.data.local.PriceTrackDatabase
import com.buildkt.pricetrack.data.local.PriceTrackMigrations
import com.buildkt.pricetrack.data.local.ProductDao
import com.buildkt.pricetrack.data.local.SessionManager
import com.buildkt.pricetrack.data.local.SupermarketDao
import com.buildkt.pricetrack.data.local.openSessionManager
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import java.io.File
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal object LocalModule {

    private const val DatabaseName = "price_track.db"

    @Provides
    @Singleton
    fun providePriceTrackDatabase(@ApplicationContext context: Context): PriceTrackDatabase = Room
        .databaseBuilder(context, PriceTrackDatabase::class.java, DatabaseName)
        .addMigrations(*PriceTrackMigrations.ALL)
        // Only installs from before schemas were exported; later versions must migrate, keeping unsynced changes
        .fallbackToDestructiveMigrationFrom(dropAllTables = true, *PriceTrackMigrations.DESTRUCTIVE_FROM)
        .build()

    @Provides
    @Singleton
    fun provideSessionManager(@ApplicationContext context: Context): SessionManager = openSessionManager(context)

    @Provides
    @Singleton
    fun providePendingImages(@ApplicationContext context: Context): PendingImages =
        PendingImages(File(context.filesDir, "pending-images"))

    @Provides
    @Singleton
    fun providePriceDao(database: PriceTrackDatabase): PriceDao = database.priceDao()

    @Provides
    @Singleton
    fun provideProductDao(database: PriceTrackDatabase): ProductDao = database.productDao()

    @Provides
    @Singleton
    fun provideSupermarketDao(database: PriceTrackDatabase): SupermarketDao = database.supermarketDao()
}
