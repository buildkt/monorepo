package com.buildkt.feature.domain.repository

import com.buildkt.feature.domain.Domain

interface FeatureRepository {
    suspend fun getAll(): List<Domain>
    suspend fun getById(id: String): Domain?
    suspend fun create(domain: Domain): Domain
    suspend fun update(domain: Domain)
    suspend fun delete(id: String)
}
