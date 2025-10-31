package com.fabrik.form.billinginfo.domain.usecase

import com.fabrik.form.billinginfo.domain.BuyerInfo
import kotlinx.coroutines.delay

class SaveBuyerInfoUseCase {

    // TODO in memory storage
    private var buyerInfo: BuyerInfo? = null

    suspend operator fun invoke(name: String, lastName: String) {
        delay(timeMillis = 1500)
        BuyerInfo(name = name, lastName = lastName)
    }
}
