package com.fabrik.form.billinginfo.defaults

import com.fabrik.feature.address.domain.SaveAddressUseCase
import com.fabrik.form.billinginfo.BillingInfoSaveAddressUseCase
import com.fabrik.form.billinginfo.BillingInfoSaveBillingInfoUseCase
import com.fabrik.form.billinginfo.BillingInfoSaveBuyerInfoUseCase
import com.fabrik.form.billinginfo.domain.usecase.SaveBillingInfoUseCase
import com.fabrik.form.billinginfo.domain.usecase.SaveBuyerInfoUseCase
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ActivityComponent

/**
 * Hilt module that provides the default concrete implementations for the use case interfaces.
 */
@Module
@InstallIn(ActivityComponent::class)
abstract class BillingInfoUseCaseModule {

    /**
     * Binds the SaveAddressUseCase interface to its default implementation.
     * When Hilt needs a [SaveAddressUseCase], it will provide a [DefaultSaveAddressUseCase].
     */
    @Binds
    @BillingInfoSaveAddressUseCase
    abstract fun bindSaveAddressUseCase(
        saveAddressUseCaseImpl: DefaultSaveAddressUseCase
    ): SaveAddressUseCase

    /**
     * Binds the SaveBuyerInfoUseCase interface to its default implementation.
     */
    @Binds
    @BillingInfoSaveBuyerInfoUseCase
    abstract fun bindSaveBuyerInfoUseCase(
        saveBuyerInfoUseCaseImpl: DefaultSaveBuyerInfoUseCase
    ): SaveBuyerInfoUseCase

    /**
     * Binds the SaveBillingInfoUseCase interface to its default implementation.
     */
    @Binds
    @BillingInfoSaveBillingInfoUseCase
    abstract fun bindSaveBillingInfoUseCase(
        saveBillingInfoUseCaseImpl: DefaultSaveBillingInfoUseCase
    ): SaveBillingInfoUseCase
}