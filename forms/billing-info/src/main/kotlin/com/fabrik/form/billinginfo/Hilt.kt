package com.fabrik.form.billinginfo

import com.fabrik.form.billinginfo.domain.usecase.SaveBillingInfoAddressUseCase
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ActivityComponent

@EntryPoint
@InstallIn(ActivityComponent::class)
interface BillingInfoEntryPoint {

    fun getSaveBillingInfoAddressUseCase(): SaveBillingInfoAddressUseCase
}