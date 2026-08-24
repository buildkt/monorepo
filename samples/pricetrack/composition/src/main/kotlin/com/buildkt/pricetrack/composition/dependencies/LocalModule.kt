package com.buildkt.pricetrack.composition.dependencies

import android.content.Context
import androidx.room.Room
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.buildkt.pricetrack.data.local.PriceDao
import com.buildkt.pricetrack.data.local.PriceTrackDatabase
import com.buildkt.pricetrack.data.local.ProductDao
import com.buildkt.pricetrack.data.local.SupermarketDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal object LocalModule {

    private const val DatabaseName = "price_track.db"

    private val MIGRATION_2_3 = object : Migration(2, 3) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE supermarkets ADD COLUMN userId TEXT")
        }
    }

    @Provides
    @Singleton
    fun providePriceTrackDatabase(@ApplicationContext context: Context): PriceTrackDatabase = Room
        .databaseBuilder(context, PriceTrackDatabase::class.java, DatabaseName)
        .addMigrations(MIGRATION_2_3)
        .fallbackToDestructiveMigration(dropAllTables = true)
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
}
