package com.fabrik.feature.address.domain

interface AddressRepository {

    suspend fun upsert(address: Address): Long
}