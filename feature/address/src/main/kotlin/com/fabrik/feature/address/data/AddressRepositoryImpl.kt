package com.fabrik.feature.address.data

import com.fabrik.feature.address.domain.Address
import com.fabrik.feature.address.domain.AddressRepository
import com.fabrik.feature.address.data.local.AddressDao
import com.fabrik.feature.address.data.local.AddressDto
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class AddressRepositoryImpl(
    private val addressDao: AddressDao,
) : AddressRepository {

    override fun obtainAddresses(): Flow<List<Address>> = addressDao
        .getAllAddresses().map { addresses -> addresses.map { address -> address.toDomain() } }

    override suspend fun upsert(street: String, city: String, zip: String, country: String): Long {
        val addressDto =  AddressDto(street = street, city = city, zip = zip, country = country)

        return addressDao.upsertAddress(address = addressDto)
    }
}
