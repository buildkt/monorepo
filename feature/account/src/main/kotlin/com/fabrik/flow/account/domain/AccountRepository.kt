package com.fabrik.flow.account.domain

import com.fabrik.feature.address.domain.Address
import com.fabrik.feature.billinginfo.domain.BuyerInfo

interface AccountRepository {

    suspend fun upsertAddress(address: Address)

    suspend fun upsertBuyer(buyer: BuyerInfo)
}