package com.buildkt.feature.data

import com.buildkt.feature.data.cache.LocalDataSource
import com.buildkt.feature.data.remote.RemoteDataSource
import com.buildkt.feature.domain.Domain
import com.buildkt.feature.domain.repository.Repository

class RepositoryImpl(
    private val cache: LocalDataSource,
    private val remote: RemoteDataSource,
): Repository {

    override suspend fun crudAction(domain: Domain) {
        TODO("Not yet implemented")
    }
}