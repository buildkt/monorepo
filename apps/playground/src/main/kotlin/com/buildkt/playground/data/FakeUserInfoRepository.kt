package com.buildkt.playground.data

import com.buildkt.feature.address.domain.Address
import com.buildkt.feature.userinfo.domain.UserInfo
import com.buildkt.feature.userinfo.domain.UserInfoRepository

class FakeUserInfoRepository : UserInfoRepository {

    override suspend fun upsertAddress(address: Address) {
        // No-op for playground
    }

    override suspend fun upsertUser(buyer: UserInfo) {
        // No-op for playground
    }
}
