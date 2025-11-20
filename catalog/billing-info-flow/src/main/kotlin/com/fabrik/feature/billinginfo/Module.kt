package com.fabrik.feature.billinginfo

import android.content.Context
import androidx.room.Room
import com.fabrik.feature.billinginfo.data.BillingInfoRepositoryImpl
import com.fabrik.feature.billinginfo.data.local.AddressDao
import com.fabrik.feature.billinginfo.data.local.BillingInfoDatabase
import com.fabrik.feature.billinginfo.data.local.BuyerInfoDao
import com.fabrik.feature.billinginfo.domain.BillingInfoRepository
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
interface BillingInfoEntryPoint {

    fun getBillingInfoRepository(): BillingInfoRepository
}

@Module
@InstallIn(SingletonComponent::class)
object BillingInfoDataModule {

    @Provides
    @Singleton
    fun provideBillingInfoDatabase(@ApplicationContext context: Context): BillingInfoDatabase = Room
        .databaseBuilder(
            context,
            BillingInfoDatabase::class.java,
            "billing_info_database"
        )
        .build()

    @Provides
    @Singleton
    fun provideAddressDao(database: BillingInfoDatabase): AddressDao =
        database.addressDao()

    @Provides
    @Singleton
    fun provideBuyerInfoDao(database: BillingInfoDatabase): BuyerInfoDao =
        database.buyerInfoDao()

    @Provides
    @Singleton
    fun provideBuyerInfoRepository(addressDao: AddressDao, buyerInfoDao: BuyerInfoDao): BillingInfoRepository =
        BillingInfoRepositoryImpl(addressDao, buyerInfoDao)
}