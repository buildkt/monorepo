package com.buildkt.flow.account.data

import com.buildkt.feature.address.Address
import com.buildkt.feature.billinginfo.BuyerInfo
import com.buildkt.flow.account.data.local.AddressDao
import com.buildkt.flow.account.data.local.BuyerInfoDao
import com.buildkt.flow.account.data.local.toDto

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