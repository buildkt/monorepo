package com.fabrik.feature.billinginfo

import android.content.Context
import androidx.room.Room
import com.fabrik.feature.address.domain.SaveAddressUseCase
import com.fabrik.feature.billinginfo.data.BillingInfoRepository
import com.fabrik.feature.billinginfo.data.local.AddressDao
import com.fabrik.feature.billinginfo.data.local.BillingInfoDatabase
import com.fabrik.feature.billinginfo.data.local.BuyerInfoDao
import com.fabrik.form.billinginfo.BillingInfoSaveAddressUseCase
import com.fabrik.form.billinginfo.BillingInfoSaveBillingInfoUseCase
import com.fabrik.form.billinginfo.BillingInfoSaveBuyerInfoUseCase
import com.fabrik.feature.billinginfo.domain.SaveAddressUseCaseImpl
import com.fabrik.feature.billinginfo.domain.SaveBillingInfoUseCaseImpl
import com.fabrik.feature.billinginfo.domain.SaveBuyerInfoUseCaseImpl
import com.fabrik.form.billinginfo.domain.usecase.SaveBillingInfoUseCase
import com.fabrik.form.billinginfo.domain.usecase.SaveBuyerInfoUseCase
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ActivityComponent
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(ActivityComponent::class)
class BillingInfoUseCaseModule {

    @Provides
    @BillingInfoSaveAddressUseCase
    fun provideSaveAddressUseCase(billingInfoRepository: BillingInfoRepository): SaveAddressUseCase = SaveAddressUseCaseImpl(billingInfoRepository)

    @Provides
    @BillingInfoSaveBuyerInfoUseCase
    fun provideSaveBuyerInfoUseCase(billingInfoRepository: BillingInfoRepository): SaveBuyerInfoUseCase = SaveBuyerInfoUseCaseImpl(billingInfoRepository)
}

@Module
@InstallIn(ActivityComponent::class)
abstract class BillingInfoUseCaseBindingModule {

    @Binds
    @BillingInfoSaveBillingInfoUseCase
    abstract fun bindSaveBillingInfoUseCase(saveBillingInfoUseCaseImpl: SaveBillingInfoUseCaseImpl): SaveBillingInfoUseCase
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
    fun provideAddressDao(database: BillingInfoDatabase): AddressDao = database.addressDao()

    @Provides
    @Singleton
    fun provideBuyerInfoDao(database: BillingInfoDatabase): BuyerInfoDao = database.buyerInfoDao()

    @Provides
    @Singleton
    fun provideBuyerInfoRepository(addressDao: AddressDao, buyerInfoDao: BuyerInfoDao): BillingInfoRepository = BillingInfoRepository(addressDao, buyerInfoDao)
}