package com.buildkt.pricetrack.data

import com.buildkt.pricetrack.data.local.SupermarketDao
import com.buildkt.pricetrack.data.local.toEntity
import com.buildkt.pricetrack.domain.Supermarket
import com.buildkt.pricetrack.domain.repository.SupermarketRepository
import java.util.UUID

class SupermarketRepositoryImpl(
    private val supermarketDao: SupermarketDao,
) : SupermarketRepository {

    override suspend fun getAll(): List<Supermarket> =
        supermarketDao.getAll().map { it.toDomain() }

    override suspend fun getById(id: String): Supermarket? =
        supermarketDao.getById(id)?.toDomain()

    override suspend fun create(supermarket: Supermarket): Supermarket {
        val withId = supermarket.copy(id = UUID.randomUUID().toString())
        supermarketDao.insert(withId.toEntity())
        return withId
    }

    override suspend fun update(supermarket: Supermarket) {
        supermarketDao.insert(supermarket.toEntity())
    }

    override suspend fun delete(id: String) {
        supermarketDao.deleteById(id)
    }
}
