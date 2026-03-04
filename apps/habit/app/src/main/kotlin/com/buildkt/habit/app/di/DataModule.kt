package com.buildkt.habit.app.di

import android.content.Context
import androidx.room.Room
import com.buildkt.habit.data.HabitRepositoryImpl
import com.buildkt.habit.data.PredefinedHabitRepositoryImpl
import com.buildkt.habit.data.LanguageRepositoryImpl
import com.buildkt.habit.data.ThemeRepositoryImpl
import com.buildkt.habit.data.local.HabitDao
import com.buildkt.habit.data.local.HabitDatabase
import com.buildkt.habit.data.local.PredefinedHabitDao
import com.buildkt.habit.domain.repository.HabitRepository
import com.buildkt.habit.domain.repository.PredefinedHabitRepository
import com.buildkt.habit.domain.repository.LanguageRepository
import com.buildkt.habit.domain.repository.ThemeRepository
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
    fun provideHabitDatabase(@ApplicationContext context: Context): HabitDatabase = Room
        .databaseBuilder(
            context,
            HabitDatabase::class.java,
            "habit.db"
        )
        .build()

    @Provides
    @Singleton
    fun provideHabitDao(database: HabitDatabase): HabitDao =
        database.habitDao()

    @Provides
    @Singleton
    fun providePredefinedHabitDao(database: HabitDatabase): PredefinedHabitDao =
        database.predefinedHabitDao()
    
    @Provides
    @Singleton
    fun provideHabitRepository(habitDao: HabitDao): HabitRepository =
        HabitRepositoryImpl(habitDao = habitDao)

    @Provides
    @Singleton
    fun providePredefinedHabitRepository(predefinedHabitDao: PredefinedHabitDao): PredefinedHabitRepository =
        PredefinedHabitRepositoryImpl(predefinedHabitDao = predefinedHabitDao)

    @Provides
    @Singleton
    fun provideThemeRepository(@ApplicationContext context: Context): ThemeRepository =
        ThemeRepositoryImpl(context = context)

    @Provides
    @Singleton
    fun provideLanguageRepository(@ApplicationContext context: Context): LanguageRepository =
        LanguageRepositoryImpl(context = context)
}