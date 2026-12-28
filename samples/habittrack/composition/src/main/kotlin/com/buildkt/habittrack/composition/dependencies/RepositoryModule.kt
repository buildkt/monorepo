package com.buildkt.habittrack.composition.dependencies

import com.buildkt.habittrack.data.HabitEntryRepositoryImpl
import com.buildkt.habittrack.data.HabitRepositoryImpl
import com.buildkt.habittrack.data.SettingsRepositoryImpl
import com.buildkt.habittrack.data.TimerRepositoryImpl
import com.buildkt.habittrack.domain.repository.HabitEntryRepository
import com.buildkt.habittrack.domain.repository.HabitRepository
import com.buildkt.habittrack.domain.repository.SettingsRepository
import com.buildkt.habittrack.domain.repository.TimerRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal interface RepositoryModule {

    @Binds
    @Singleton
    fun bindHabitRepository(repository: HabitRepositoryImpl): HabitRepository

    @Binds
    @Singleton
    fun bindHabitEntryRepository(repository: HabitEntryRepositoryImpl): HabitEntryRepository

    @Binds
    @Singleton
    fun bindSettingsRepository(repository: SettingsRepositoryImpl): SettingsRepository

    @Binds
    @Singleton
    fun bindTimerRepository(repository: TimerRepositoryImpl): TimerRepository
}
