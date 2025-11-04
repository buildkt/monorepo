package com.fabrik.feature.address.data

import com.fabrik.feature.address.data.local.AddressDao
import com.fabrik.feature.address.data.local.toDto
import com.fabrik.feature.address.domain.Address

class AddressRepository(private val addressDao: AddressDao) {

    suspend fun upsert(address: Address) = addressDao.upsertAddress(address = address.toDto())
}
