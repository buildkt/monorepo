package com.buildkt.pricetrack.desktop

import com.buildkt.pricetrack.domain.Supermarket
import com.buildkt.pricetrack.domain.repository.SupermarketRepository
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * The spike's stand-in for the data layer: the real `:samples:pricetrack:data` is an Android library (Room, WorkManager,
 * Credential Manager), so desktop has no repository of its own yet.
 */
class InMemorySupermarketRepository(initial: List<Supermarket> = SampleSupermarkets,) : SupermarketRepository {

    private val mutex = Mutex()
    private val supermarkets = initial.associateBy { it.id }.toMutableMap()

    override suspend fun getAll(): List<Supermarket> = mutex.withLock { supermarkets.values.sortedBy { it.name } }

    override suspend fun getById(id: String): Supermarket? = mutex.withLock { supermarkets[id] }

    override suspend fun create(supermarket: Supermarket): Supermarket = mutex.withLock {
        supermarket.also { supermarkets[it.id] = it }
    }

    override suspend fun update(supermarket: Supermarket) {
        mutex.withLock { supermarkets[supermarket.id] = supermarket }
    }

    override suspend fun delete(id: String) {
        mutex.withLock { supermarkets.remove(id) }
    }
}

internal val SampleSupermarkets = listOf(
    Supermarket(id = "1", name = "Albert Heijn", logoUri = "", mapsLink = ""),
    Supermarket(id = "2", name = "Jumbo", logoUri = "", mapsLink = ""),
    Supermarket(id = "3", name = "Lidl", logoUri = "", mapsLink = ""),
    Supermarket(id = "4", name = "Corner shop", logoUri = "", mapsLink = "", isCustom = true),
)
