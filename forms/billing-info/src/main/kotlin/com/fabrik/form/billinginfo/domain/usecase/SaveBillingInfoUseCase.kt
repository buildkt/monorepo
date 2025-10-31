package com.fabrik.form.billinginfo.domain.usecase

import com.fabrik.form.billinginfo.domain.BillingInfo
import kotlinx.coroutines.delay

class SaveBillingInfoUseCase {

    // TODO
    suspend operator fun invoke(billingInfo: BillingInfo): Boolean {
        delay(timeMillis = 1500)

        return true
    }
}