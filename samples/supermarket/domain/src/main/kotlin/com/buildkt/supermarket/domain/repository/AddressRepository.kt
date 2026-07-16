package com.buildkt.supermarket.domain.repository

import com.buildkt.supermarket.domain.Address

interface AddressRepository {
    suspend fun getAddresses(): List<Address>
    suspend fun getById(id: String): Address?
    suspend fun getDefault(): Address?
    suspend fun create(address: Address): Address
    suspend fun update(address: Address)
    suspend fun delete(id: String)
    suspend fun setDefault(id: String)
}
