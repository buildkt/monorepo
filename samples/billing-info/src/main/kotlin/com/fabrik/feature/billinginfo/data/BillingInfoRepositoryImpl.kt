package com.fabrik.feature.billinginfo.data

import com.fabrik.feature.address.Address
import com.fabrik.feature.billinginfo.data.local.AddressDao
import com.fabrik.feature.billinginfo.data.local.BuyerInfoDao
import com.fabrik.feature.billinginfo.data.local.toDto

class BillingInfoRepositoryImpl(
    private val addressDao: AddressDao,
    private val buyerInfoDao: BuyerInfoDao,
) : BillingInfoRepository {

    override suspend fun upsertAddress(address: Address) {
        addressDao.upsertAddress(address = address.toDto())
    }


    override suspend fun upsertBuyer(buyer: BuyerInfo) {
        buyerInfoDao.upsertBuyerInfo(buyer = buyer.toDto())
    }
}