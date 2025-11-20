package com.fabrik.flow.account.data

import com.fabrik.feature.address.Address
import com.fabrik.feature.billinginfo.BuyerInfo
import com.fabrik.flow.account.data.local.AddressDao
import com.fabrik.flow.account.data.local.BuyerInfoDao
import com.fabrik.flow.account.data.local.toDto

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