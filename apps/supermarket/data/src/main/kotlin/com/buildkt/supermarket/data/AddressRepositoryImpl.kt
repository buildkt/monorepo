package com.buildkt.supermarket.data

import com.buildkt.supermarket.data.local.AddressDao
import com.buildkt.supermarket.data.local.toEntity
import com.buildkt.supermarket.domain.Address
import com.buildkt.supermarket.domain.repository.AddressRepository
import java.util.UUID

class AddressRepositoryImpl(
    private val addressDao: AddressDao,
) : AddressRepository {

    override suspend fun getAddresses(): List<Address> =
        addressDao.getAll().map { it.toDomain() }

    override suspend fun getById(id: String): Address? =
        addressDao.getById(id)?.toDomain()

    override suspend fun getDefault(): Address? =
        addressDao.getDefault()?.toDomain()

    override suspend fun create(address: Address): Address {
        val withId = address.copy(id = UUID.randomUUID().toString())
        if (withId.isDefault) {
            addressDao.clearDefault()
        }
        addressDao.insert(withId.toEntity())
        return withId
    }

    override suspend fun update(address: Address) {
        if (address.isDefault) {
            addressDao.clearDefault()
        }
        addressDao.update(address.toEntity())
    }

    override suspend fun delete(id: String) {
        addressDao.deleteById(id)
    }

    override suspend fun setDefault(id: String) {
        addressDao.clearDefault()
        addressDao.setDefault(id)
    }
}
