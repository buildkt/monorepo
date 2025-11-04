package com.fabrik.feature.billinginfo.domain

import com.fabrik.form.billinginfo.domain.BillingInfo
import com.fabrik.form.billinginfo.domain.usecase.SaveBillingInfoUseCase
import kotlinx.coroutines.delay
import javax.inject.Inject

class SaveBillingInfoUseCaseImpl @Inject constructor() : SaveBillingInfoUseCase {

    // TODO from here I should get the buyer info and save it with the address in a billing info!
    override suspend operator fun invoke(billingInfo: BillingInfo): Boolean {
        delay(timeMillis = 1500)

        return true
    }
}