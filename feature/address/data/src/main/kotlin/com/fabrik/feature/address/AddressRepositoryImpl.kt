package com.fabrik.feature.address

import com.fabrik.feature.address.local.AddressDao
import com.fabrik.feature.address.local.toDto

class AddressRepositoryImpl(
    private val addressDao: AddressDao,
) : AddressRepository {

    override suspend fun upsert(address: Address): Long = addressDao.upsertAddress(address = address.toDto())
}
