package com.fabrik.feature.address.data

import com.fabrik.feature.address.domain.Address
import com.fabrik.feature.address.domain.AddressRepository
import com.fabrik.feature.address.data.local.AddressDao
import com.fabrik.feature.address.data.local.toDto

class AddressRepositoryImpl(
    private val addressDao: AddressDao,
) : AddressRepository {

    override suspend fun upsert(address: Address): Long = addressDao.upsertAddress(address = address.toDto())
}
