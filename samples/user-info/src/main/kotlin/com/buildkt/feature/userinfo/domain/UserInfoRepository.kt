package com.buildkt.feature.userinfo.domain

import com.buildkt.feature.address.domain.Address

interface UserInfoRepository {

    suspend fun upsertAddress(address: Address)

    suspend fun upsertUser(buyer: UserInfo)
}
