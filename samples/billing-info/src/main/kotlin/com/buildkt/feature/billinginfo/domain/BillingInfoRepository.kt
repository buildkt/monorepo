package com.buildkt.feature.billinginfo.domain

import com.buildkt.feature.address.Address

interface BillingInfoRepository {

    suspend fun upsertAddress(address: Address)

    suspend fun upsertBuyer(buyer: BuyerInfo)
}
