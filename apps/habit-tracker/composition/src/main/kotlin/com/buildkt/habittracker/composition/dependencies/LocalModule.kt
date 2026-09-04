package com.buildkt.habittracker.composition.dependencies

import android.content.Context
import androidx.room.Room
import com.buildkt.habittracker.data.local.HabitDatabase
import com.buildkt.habittracker.data.local.dao.HabitDao
import com.buildkt.habittracker.data.local.dao.HabitEntryDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal object LocalModule {
    @Provides
    @Singleton
    fun provideHabitDatabase(@ApplicationContext context: Context): HabitDatabase =
        Room.databaseBuilder(context, HabitDatabase::class.java, "habit_tracker_db")
            .fallbackToDestructiveMigration()
            .build()

    @Provides
    @Singleton
    fun provideHabitDao(database: HabitDatabase): HabitDao = database.habitDao()

    @Provides
    @Singleton
    fun provideHabitEntryDao(database: HabitDatabase): HabitEntryDao = database.habitEntryDao()
}
