package com.buildkt.habittrack.composition.dependencies

import android.content.Context
import androidx.room.Room
import com.buildkt.habittrack.data.local.HabitTrackDatabase
import com.buildkt.habittrack.data.local.HabitTrackMigrations
import com.buildkt.habittrack.data.local.StarterHabitsCallback
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import java.time.Clock
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal object LocalModule {

    private const val DATABASE_NAME = "habit_track.db"

    @Provides
    @Singleton
    fun provideHabitTrackDatabase(@ApplicationContext context: Context, clock: Clock): HabitTrackDatabase = Room
        .databaseBuilder(context, HabitTrackDatabase::class.java, DATABASE_NAME)
        .addMigrations(*HabitTrackMigrations.ALL)
        .addCallback(StarterHabitsCallback(context = context, clock = clock))
        .build()
}
