package com.buildkt.fieldservice.data

import com.buildkt.coroutines.IoDispatcher
import com.buildkt.fieldservice.data.local.ClientDao
import com.buildkt.fieldservice.data.mapper.toDomain
import com.buildkt.fieldservice.data.mapper.toEntity
import com.buildkt.fieldservice.data.remote.ClientRemoteDataSource
import com.buildkt.fieldservice.domain.Client
import com.buildkt.fieldservice.domain.Location
import com.buildkt.fieldservice.domain.repository.ClientRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject

class ClientRepositoryImpl @Inject constructor(
    private val clientDao: ClientDao,
    private val remoteDataSource: ClientRemoteDataSource,
    @param:IoDispatcher private val ioDispatcher: CoroutineDispatcher
) : ClientRepository {

    override fun observeClients(): Flow<List<Client>> = clientDao.observeClients().map { entities ->
        entities.map { it.toDomain() }
    }

    override fun observeLocations(clientId: String): Flow<List<Location>> = clientDao.observeLocations(clientId).map { entities ->
        entities.map { it.toDomain() }
    }

    override suspend fun refreshClients(): Result<Unit> = withContext(ioDispatcher) {
        kotlin.runCatching {
            val remoteClients = remoteDataSource.getClients()
            clientDao.insertClients(remoteClients.map { it.toEntity() })

            // Optionally refresh locations for each client or lazily
            remoteClients.forEach { client ->
                val remoteLocations = remoteDataSource.getLocations(client.id)
                clientDao.insertLocations(remoteLocations.map { it.toEntity() })
            }
        }
    }
}
