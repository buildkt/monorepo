package com.buildkt.habittrack.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.buildkt.habittrack.data.mapper.catchingDataErrors
import com.buildkt.habittrack.data.mapper.runDataCatching
import com.buildkt.habittrack.domain.ActiveTimer
import com.buildkt.habittrack.domain.repository.TimerRepository
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Qualifier
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

/** The DataStore of the running timer. It isn't the settings' one, as backups leave it out. */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class TimerDataStore

private val EntryIdKey = stringPreferencesKey("entry_id")

private val HabitIdKey = stringPreferencesKey("habit_id")

private val EpochDayKey = longPreferencesKey("epoch_day")

private val AccumulatedMillisKey = longPreferencesKey("accumulated_millis")

/** Missing while the timer is paused. */
private val RunningSinceMillisKey = longPreferencesKey("running_since_millis")

/** The session in DataStore. An empty file is no session. */
class TimerRepositoryImpl @Inject constructor(@param:TimerDataStore private val dataStore: DataStore<Preferences>,) :
    TimerRepository {

    override fun observeActive(): Flow<ActiveTimer?> = dataStore.data
        .map { it.toActiveTimer() }
        .distinctUntilChanged()
        .catchingDataErrors()

    override suspend fun save(timer: ActiveTimer) = edit { preferences ->
        preferences.clear()
        preferences[EntryIdKey] = timer.entryId
        preferences[HabitIdKey] = timer.habitId
        preferences[EpochDayKey] = timer.date.toEpochDay()
        preferences[AccumulatedMillisKey] = timer.accumulated.toMillis()
        timer.runningSince?.let { preferences[RunningSinceMillisKey] = it.toEpochMilli() }
    }

    override suspend fun clear() = edit { it.clear() }

    private suspend fun edit(transform: (MutablePreferences) -> Unit) {
        runDataCatching { dataStore.edit { transform(it) } }
    }
}

private fun Preferences.toActiveTimer(): ActiveTimer? {
    return ActiveTimer(
        entryId = this[EntryIdKey] ?: return null,
        habitId = this[HabitIdKey] ?: return null,
        date = LocalDate.ofEpochDay(this[EpochDayKey] ?: return null),
        accumulated = Duration.ofMillis(this[AccumulatedMillisKey] ?: return null),
        runningSince = this[RunningSinceMillisKey]?.let(Instant::ofEpochMilli),
    )
}
