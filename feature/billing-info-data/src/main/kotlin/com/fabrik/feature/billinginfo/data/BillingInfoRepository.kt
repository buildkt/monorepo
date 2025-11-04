package com.fabrik.feature.billinginfo.data

import com.fabrik.feature.address.domain.Address
import com.fabrik.feature.billinginfo.data.local.AddressDao
import com.fabrik.feature.billinginfo.data.local.BuyerInfoDao
import com.fabrik.feature.billinginfo.data.local.toDto
import com.fabrik.form.billinginfo.domain.BuyerInfo

class BillingInfoRepository(
    private val addressDao: AddressDao,
    private val buyerInfoDao: BuyerInfoDao,
) {

    suspend fun upsertAddress(address: Address) = addressDao.upsertAddress(address = address.toDto())

    suspend fun upsertBuyer(buyer: BuyerInfo) = buyerInfoDao.upsertBuyerInfo(buyer = buyer.toDto())
}
