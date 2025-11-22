package com.fabrik.feature.address.domain

import kotlinx.coroutines.flow.Flow

interface AddressRepository {

    fun obtainAddresses(): Flow<List<Address>>

    suspend fun upsert(street: String, city: String, zip: String, country: String): Long
}
