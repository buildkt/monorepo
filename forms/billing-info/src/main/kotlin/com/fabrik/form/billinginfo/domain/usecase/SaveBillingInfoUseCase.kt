package com.fabrik.form.billinginfo.domain.usecase

import com.fabrik.form.billinginfo.domain.BillingInfo

interface SaveBillingInfoUseCase {

    suspend operator fun invoke(billingInfo: BillingInfo): Boolean
}
