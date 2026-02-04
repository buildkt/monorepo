package com.buildkt.habit.app.di

import com.buildkt.habit.data.HabitRepositoryImpl
import com.buildkt.habit.domain.repository.HabitRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object HabitModule {

    @Provides
    @Singleton
    fun provideHabitRepository(): HabitRepository = HabitRepositoryImpl()
}