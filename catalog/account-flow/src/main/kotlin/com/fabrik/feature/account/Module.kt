package com.fabrik.feature.account

import android.content.Context
import androidx.room.Room
import com.fabrik.flow.account.data.local.AccountDatabase
import com.fabrik.flow.account.data.local.AddressDao
import com.fabrik.flow.account.data.AccountRepositoryImpl
import com.fabrik.flow.account.data.local.BuyerInfoDao
import com.fabrik.flow.account.domain.AccountRepository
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
interface AccountEntryPoint {

    fun getAccountRepository(): AccountRepository
}

@Module
@InstallIn(SingletonComponent::class)
object AccountDataModule {

    @Provides
    @Singleton
    fun provideBillingInfoDatabase(@ApplicationContext context: Context): AccountDatabase = Room
        .databaseBuilder(
            context,
            AccountDatabase::class.java,
            "account_database"
        )
        .build()

    @Provides
    @Singleton
    fun provideAddressDao(database: AccountDatabase): AddressDao =
        database.addressDao()

    @Provides
    @Singleton
    fun provideBuyerInfoDao(database: AccountDatabase): BuyerInfoDao =
        database.buyerInfoDao()

    @Provides
    @Singleton
    fun provideBuyerInfoRepository(addressDao: AddressDao, buyerInfoDao: BuyerInfoDao): AccountRepository =
        AccountRepositoryImpl(addressDao, buyerInfoDao)
}