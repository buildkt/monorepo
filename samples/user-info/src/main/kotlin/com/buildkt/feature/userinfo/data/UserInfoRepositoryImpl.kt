package com.buildkt.feature.userinfo.data

import com.buildkt.feature.address.data.local.AddressDao
import com.buildkt.feature.address.data.local.toDto
import com.buildkt.feature.address.domain.Address
import com.buildkt.feature.userinfo.data.local.UserInfoDao
import com.buildkt.feature.userinfo.data.local.toDto
import com.buildkt.feature.userinfo.domain.UserInfo
import com.buildkt.feature.userinfo.domain.UserInfoRepository

class UserInfoRepositoryImpl(
    private val addressDao: AddressDao,
    private val userInfoDao: UserInfoDao,
) : UserInfoRepository {

    override suspend fun upsertAddress(address: Address) {
        addressDao.upsertAddress(address = address.toDto())
    }

    override suspend fun upsertUser(buyer: UserInfo) {
        userInfoDao.upsertBuyerInfo(buyer = buyer.toDto())
    }
}