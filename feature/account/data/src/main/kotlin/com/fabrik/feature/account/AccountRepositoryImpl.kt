package com.fabrik.feature.account

import com.fabrik.feature.address.Address
import com.fabrik.feature.billinginfo.BuyerInfo
import com.fabrik.feature.account.local.AddressDao
import com.fabrik.feature.account.local.BuyerInfoDao
import com.fabrik.feature.account.local.toDto

class AccountRepositoryImpl(
    private val addressDao: AddressDao,
    private val buyerInfoDao: BuyerInfoDao,
) : AccountRepository {

    override suspend fun upsertAddress(address: Address) {
        addressDao.upsertAddress(address = address.toDto())
    }


    override suspend fun upsertBuyer(buyer: BuyerInfo) {
        buyerInfoDao.upsertBuyerInfo(buyer = buyer.toDto())
    }
}