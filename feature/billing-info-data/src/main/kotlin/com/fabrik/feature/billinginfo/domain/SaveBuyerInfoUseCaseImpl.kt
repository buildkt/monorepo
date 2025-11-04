package com.fabrik.feature.billinginfo.domain

import com.fabrik.feature.billinginfo.data.BillingInfoRepository
import com.fabrik.form.billinginfo.domain.BuyerInfo
import com.fabrik.form.billinginfo.domain.usecase.SaveBuyerInfoUseCase

class SaveBuyerInfoUseCaseImpl(
    private val billingInfoRepository: BillingInfoRepository
) : SaveBuyerInfoUseCase {

    override suspend operator fun invoke(name: String, lastName: String) {
        val buyerInfo = BuyerInfo(name, lastName)
        billingInfoRepository.upsertBuyer(buyer = buyerInfo)
    }
}
