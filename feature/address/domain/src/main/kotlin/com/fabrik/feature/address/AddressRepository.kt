package com.fabrik.feature.address

interface AddressRepository {

    suspend fun upsert(address: Address): Long
}