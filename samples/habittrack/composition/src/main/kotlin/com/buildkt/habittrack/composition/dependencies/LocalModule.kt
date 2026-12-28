package com.buildkt.habittrack.composition.dependencies

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.preferencesDataStoreFile
import androidx.room.Room
import com.buildkt.coroutines.IoDispatcher
import com.buildkt.habittrack.data.TimerDataStore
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
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob

@Module
@InstallIn(SingletonComponent::class)
internal object LocalModule {

    private const val DATABASE_NAME = "habit_track.db"

    private const val SETTINGS_NAME = "settings"

    /** Backups leave it out by its file name: see `habittrack_data_extraction_rules.xml`. */
    internal const val TIMER_NAME = "timer"

    @Provides
    @Singleton
    fun provideHabitTrackDatabase(@ApplicationContext context: Context, clock: Clock): HabitTrackDatabase = Room
        .databaseBuilder(context, HabitTrackDatabase::class.java, DATABASE_NAME)
        .addMigrations(*HabitTrackMigrations.ALL)
        .addCallback(StarterHabitsCallback(context = context, clock = clock))
        .build()

    /** A singleton: DataStore allows one instance per file. */
    @Provides
    @Singleton
    fun provideSettingsDataStore(
        @ApplicationContext context: Context,
        @IoDispatcher ioDispatcher: CoroutineDispatcher,
    ): DataStore<Preferences> = createDataStore(context, ioDispatcher, SETTINGS_NAME)

    @Provides
    @Singleton
    @TimerDataStore
    fun provideTimerDataStore(
        @ApplicationContext context: Context,
        @IoDispatcher ioDispatcher: CoroutineDispatcher,
    ): DataStore<Preferences> = createDataStore(context, ioDispatcher, TIMER_NAME)

    private fun createDataStore(context: Context, ioDispatcher: CoroutineDispatcher, name: String) =
        PreferenceDataStoreFactory.create(
            // A damaged file costs the user their theme or the running session, not the app
            corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() },
            scope = CoroutineScope(ioDispatcher + SupervisorJob()),
            produceFile = { context.preferencesDataStoreFile(name) },
        )
}
