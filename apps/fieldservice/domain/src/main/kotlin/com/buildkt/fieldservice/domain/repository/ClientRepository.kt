package com.buildkt.fieldservice.domain.repository

import com.buildkt.fieldservice.domain.Client
import com.buildkt.fieldservice.domain.Location
import kotlinx.coroutines.flow.Flow

interface ClientRepository {
    fun observeClients(): Flow<List<Client>>
    fun observeLocations(clientId: String): Flow<List<Location>>
    suspend fun refreshClients(): Result<Unit>
}
