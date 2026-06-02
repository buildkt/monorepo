package com.buildkt.pricetrack.domain.repository

import com.buildkt.pricetrack.domain.Supermarket

interface SupermarketRepository {

    suspend fun getAll(): List<Supermarket>

    suspend fun getById(id: String): Supermarket?

    suspend fun create(supermarket: Supermarket): Supermarket

    suspend fun update(supermarket: Supermarket)

    suspend fun delete(id: String)
}
