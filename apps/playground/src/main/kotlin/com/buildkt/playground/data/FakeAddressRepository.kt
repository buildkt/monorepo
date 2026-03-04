package com.buildkt.playground.data

import com.buildkt.feature.address.domain.Address
import com.buildkt.feature.address.domain.AddressRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

class FakeAddressRepository : AddressRepository {

    private val addresses = MutableStateFlow(
        listOf(
            Address(1, "123 Main St", "New York", "10001", "USA"),
            Address(2, "456 Oak Ave", "Los Angeles", "90001", "USA"),
        )
    )
    private var nextId = 3L

    override fun obtainAddresses(): Flow<List<Address>> = addresses

    override suspend fun obtainAddress(id: Long): Address? =
        addresses.value.find { it.id == id }

    override suspend fun insertAddress(
        street: String,
        city: String,
        zip: String,
        country: String,
    ): Long {
        val id = nextId++
        addresses.update { it + Address(id, street, city, zip, country) }
        return id
    }

    override suspend fun updateAddress(address: Address): Long {
        addresses.update { list ->
            list.map { if (it.id == address.id) address else it }
        }
        return address.id
    }
}
