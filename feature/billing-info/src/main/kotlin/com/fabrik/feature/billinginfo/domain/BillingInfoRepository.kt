package com.fabrik.feature.billinginfo.domain

import com.fabrik.feature.address.Address

interface BillingInfoRepository {

    suspend fun upsertAddress(address: Address)

    suspend fun upsertBuyer(buyer: BuyerInfo)
}
