package com.buildkt.fieldservice.composition.dependencies

import com.buildkt.fieldservice.data.ClientRepositoryImpl
import com.buildkt.fieldservice.data.JobRepositoryImpl
import com.buildkt.fieldservice.data.UserRepositoryImpl
import com.buildkt.fieldservice.domain.repository.ClientRepository
import com.buildkt.fieldservice.domain.repository.JobRepository
import com.buildkt.fieldservice.domain.repository.UserRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindJobRepository(impl: JobRepositoryImpl): JobRepository

    @Binds
    @Singleton
    abstract fun bindClientRepository(impl: ClientRepositoryImpl): ClientRepository

    @Binds
    @Singleton
    abstract fun bindUserRepository(impl: UserRepositoryImpl): UserRepository
}
