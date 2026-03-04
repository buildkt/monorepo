package com.buildkt.feature.data

import com.buildkt.feature.data.local.FeatureDao
import com.buildkt.feature.data.local.toEntity
import com.buildkt.feature.domain.Domain
import com.buildkt.feature.domain.repository.FeatureRepository
import java.util.UUID

class FeatureRepositoryImpl(
    private val dao: FeatureDao,
) : FeatureRepository {

    override suspend fun getAll(): List<Domain> =
        dao.getAll().map { it.toDomain() }

    override suspend fun getById(id: String): Domain? =
        dao.getById(id)?.toDomain()

    override suspend fun create(domain: Domain): Domain {
        val withId = domain.copy(id = UUID.randomUUID().toString())
        dao.insert(withId.toEntity())
        return withId
    }

    override suspend fun update(domain: Domain) {
        dao.update(domain.toEntity())
    }

    override suspend fun delete(id: String) {
        dao.deleteById(id)
    }
}
