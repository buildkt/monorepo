package com.buildkt.habittracker.composition.dependencies

import com.buildkt.habittracker.data.AuthRepositoryImpl
import com.buildkt.habittracker.data.HabitRepositoryImpl
import com.buildkt.habittracker.data.HabitTrackingRepositoryImpl
import com.buildkt.habittracker.data.local.SessionManager
import com.buildkt.habittracker.data.local.dao.HabitDao
import com.buildkt.habittracker.data.local.dao.HabitEntryDao
import com.buildkt.habittracker.data.remote.AuthRemoteDataSource
import com.buildkt.habittracker.domain.repository.AuthRepository
import com.buildkt.habittracker.domain.repository.HabitRepository
import com.buildkt.habittracker.domain.repository.HabitTrackingRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal object RepositoryModule {
    @Provides
    @Singleton
    fun provideAuthRepository(
        authRemoteDataSource: AuthRemoteDataSource,
        sessionManager: SessionManager
    ): AuthRepository = AuthRepositoryImpl(authRemoteDataSource, sessionManager)

    @Provides
    @Singleton
    fun provideHabitRepository(habitDao: HabitDao): HabitRepository =
        HabitRepositoryImpl(habitDao)

    @Provides
    @Singleton
    fun provideHabitTrackingRepository(habitEntryDao: HabitEntryDao): HabitTrackingRepository =
        HabitTrackingRepositoryImpl(habitEntryDao)
}
