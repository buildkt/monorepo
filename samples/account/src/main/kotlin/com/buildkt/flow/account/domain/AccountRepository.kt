package com.buildkt.flow.account.domain

import com.buildkt.feature.address.domain.Address
import com.buildkt.feature.billinginfo.domain.BuyerInfo

interface AccountRepository {

    suspend fun upsertAddress(address: Address)

    suspend fun upsertBuyer(buyer: BuyerInfo)
}