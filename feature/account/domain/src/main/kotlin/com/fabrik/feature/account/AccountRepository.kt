package com.fabrik.feature.account

import com.fabrik.feature.address.Address
import com.fabrik.feature.billinginfo.BuyerInfo

interface AccountRepository {

    suspend fun upsertAddress(address: Address)

    suspend fun upsertBuyer(buyer: BuyerInfo)
}