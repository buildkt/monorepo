package com.fabrik.feature.billinginfo.domain

import com.fabrik.form.billinginfo.domain.BuyerInfo
import com.fabrik.form.billinginfo.domain.usecase.SaveBuyerInfoUseCase
import kotlinx.coroutines.delay
import javax.inject.Inject

class SaveBuyerInfoUseCaseImpl @Inject constructor() : SaveBuyerInfoUseCase {

    // TODO in memory storage
    private var buyerInfo: BuyerInfo? = null

    override suspend operator fun invoke(name: String, lastName: String) {
        delay(timeMillis = 1500)
        BuyerInfo(name = name, lastName = lastName)
    }
}
