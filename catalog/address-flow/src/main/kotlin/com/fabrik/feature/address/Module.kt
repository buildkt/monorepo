package com.fabrik.feature.address

import android.content.Context
import androidx.room.Room
import com.fabrik.feature.address.local.AddressDao
import com.fabrik.feature.address.local.AddressDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ActivityComponent
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@EntryPoint
@InstallIn(ActivityComponent::class)
interface AddressEntryPoint {

    fun getAddressRepository(): AddressRepository
}

@Module
@InstallIn(SingletonComponent::class)
object AddressDataModule {

    @Provides
    @Singleton
    fun provideAddressDatabase(@ApplicationContext context: Context): AddressDatabase = Room
        .databaseBuilder(
            context,
            AddressDatabase::class.java,
            "address_database"
        )
        .build()

    @Provides
    @Singleton
    fun provideAddressDao(database: AddressDatabase): AddressDao = database.addressDao()

    @Provides
    @Singleton
    fun provideAddressRepository(addressDao: AddressDao): AddressRepository = AddressRepositoryImpl(addressDao)
}
