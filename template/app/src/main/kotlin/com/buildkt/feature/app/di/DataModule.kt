package com.buildkt.feature.app.di

import android.content.Context
import androidx.room.Room
import com.buildkt.feature.data.FeatureRepositoryImpl
import com.buildkt.feature.data.local.FeatureDao
import com.buildkt.feature.data.local.FeatureDatabase
import com.buildkt.feature.domain.repository.FeatureRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DataModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): FeatureDatabase =
        Room.databaseBuilder(
            context,
            FeatureDatabase::class.java,
            "feature.db"
        ).build()

    @Provides
    @Singleton
    fun provideDao(database: FeatureDatabase): FeatureDao =
        database.featureDao()

    @Provides
    @Singleton
    fun provideRepository(dao: FeatureDao): FeatureRepository =
        FeatureRepositoryImpl(dao = dao)
}
