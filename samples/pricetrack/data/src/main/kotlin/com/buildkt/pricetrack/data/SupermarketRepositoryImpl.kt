package com.buildkt.pricetrack.data

import com.buildkt.coroutines.IoDispatcher
import com.buildkt.pricetrack.data.local.SupermarketDao
import com.buildkt.pricetrack.data.mapper.runDataCatching
import com.buildkt.pricetrack.data.remote.SupermarketRemoteDataSource
import com.buildkt.pricetrack.domain.Supermarket
import com.buildkt.pricetrack.domain.repository.SupermarketRepository
import java.util.UUID
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext

class SupermarketRepositoryImpl(
    private val supermarketDao: SupermarketDao,
    private val supermarketRemoteDataSource: SupermarketRemoteDataSource,
    @param:IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : SupermarketRepository {

    override suspend fun getAll(): List<Supermarket> = withContext(ioDispatcher) {
        runDataCatching {
            try {
                val remoteSupermarkets = supermarketRemoteDataSource.getSupermarkets()
                supermarketDao.insertAll(remoteSupermarkets.map { it.toEntity() })
            } catch (e: Exception) {
                // Ignore remote errors if we have local data
            }

            val local = supermarketDao.getAll().map { it.toDomain() }
            local.ifEmpty {
                // If local is also empty, we might want to know why the remote failed
                // Re-triggering the remote call to let runDataCatching handle it
                supermarketRemoteDataSource.getSupermarkets().map { it.toEntity() }.also {
                    supermarketDao.insertAll(it)
                }.map { it.toDomain() }
            }
        }
    }

    override suspend fun getById(id: String): Supermarket? = withContext(ioDispatcher) {
        runDataCatching {
            supermarketDao.getById(id)?.toDomain()
        }
    }

    override suspend fun create(supermarket: Supermarket): Supermarket = withContext(ioDispatcher) {
        runDataCatching {
            val withId = supermarket.copy(id = UUID.randomUUID().toString())

            val remote = supermarketRemoteDataSource.createSupermarket(
                id = withId.id,
                name = withId.name,
                logoUri = withId.logoUri,
                mapsLink = withId.mapsLink
            )
            supermarketDao.insert(remote.toEntity())
            remote.toEntity().toDomain()
        }
    }

    override suspend fun update(supermarket: Supermarket): Unit = withContext(ioDispatcher) {
        runDataCatching {
            val remote = supermarketRemoteDataSource.updateSupermarket(
                id = supermarket.id,
                name = supermarket.name,
                logoUri = supermarket.logoUri,
                mapsLink = supermarket.mapsLink
            )
            supermarketDao.insert(remote.toEntity())
        }
    }

    override suspend fun delete(id: String): Unit = withContext(ioDispatcher) {
        runDataCatching {
            supermarketRemoteDataSource.deleteSupermarket(id)
            supermarketDao.deleteById(id)
        }
    }
}
