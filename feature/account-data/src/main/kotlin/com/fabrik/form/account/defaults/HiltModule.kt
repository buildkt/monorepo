package com.fabrik.form.account.defaults

import com.fabrik.flow.account.AccountSaveAddressUseCase
import com.fabrik.flow.account.AccountSaveBillingInfoAddressUseCase
import com.fabrik.flow.account.AccountSaveBillingInfoBuyerInfoUseCase
import com.fabrik.flow.account.AccountSaveBillingInfoUseCase
import com.fabrik.feature.address.domain.SaveAddressUseCase
import com.fabrik.form.billinginfo.domain.usecase.SaveBillingInfoUseCase
import com.fabrik.form.billinginfo.domain.usecase.SaveBuyerInfoUseCase
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ActivityComponent

@Module
@InstallIn(ActivityComponent::class)
abstract class AccountUseCaseModule {

    @Binds
    @AccountSaveAddressUseCase
    abstract fun bindAccountSaveAddressUseCase(
        saveAddressUseCaseImpl: DefaultSaveAddressUseCase
    ): SaveAddressUseCase

    @Binds
    @AccountSaveBillingInfoAddressUseCase
    abstract fun bindAccountSaveBillingInfoAddressUseCase(
        saveAddressUseCaseImpl: DefaultSaveAddressUseCase
    ): SaveAddressUseCase

    @Binds
    @AccountSaveBillingInfoBuyerInfoUseCase
    abstract fun bindAccountSaveBillingInfoBuyerInfoUseCase(
        saveBuyerInfoUseCaseImpl: DefaultSaveBuyerInfoUseCase
    ): SaveBuyerInfoUseCase

    @Binds
    @AccountSaveBillingInfoUseCase
    abstract fun bindAccountSaveBillingInfoUseCase(
        saveBillingInfoUseCaseImpl: DefaultSaveBillingInfoUseCase
    ): SaveBillingInfoUseCase
}
