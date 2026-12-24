package com.buildkt.pricetrack.server.supermarket

import com.buildkt.backend.core.ApiException
import com.buildkt.backend.persistence.Transactor
import com.buildkt.pricetrack.api.SupermarketDto
import com.buildkt.pricetrack.api.SupermarketUpsertDto
import com.buildkt.pricetrack.server.Limits
import com.buildkt.pricetrack.server.Written
import com.buildkt.pricetrack.server.optionalText
import com.buildkt.pricetrack.server.price.PriceRepository
import com.buildkt.pricetrack.server.requiredText
import java.time.Clock
import java.util.UUID

/**
 * Supermarkets: shared ones (no owner) that every user sees and nobody changes through the API, and each user's own,
 * which only that user sees and changes. Another user's supermarket behaves as if it didn't exist.
 */
class SupermarketService(
    private val transactor: Transactor,
    private val repository: SupermarketRepository,
    private val prices: PriceRepository,
    private val clock: Clock,
) {

    suspend fun visibleTo(userId: UUID): List<SupermarketDto> =
        transactor.transaction { repository.visibleTo(userId) }.map { it.toDto() }

    suspend fun get(userId: UUID, id: UUID): SupermarketDto = transactor.transaction { repository.find(id) }
        ?.takeIf { it.deletedAtMillis == null && it.isVisibleTo(userId) }
        ?.toDto()
        ?: throw ApiException.notFound("No supermarket $id")

    suspend fun upsert(userId: UUID, id: UUID, body: SupermarketUpsertDto): Written<SupermarketDto> =
        transactor.transaction { write(userId, id, body, clock.millis()) }

    /** Deletes the user's supermarket. Unknown ids (and other users' supermarkets) are ignored, so retries are safe. */
    suspend fun delete(userId: UUID, id: UUID) = transactor.transaction { remove(userId, id, clock.millis()) }

    /** [upsert] inside the caller's transaction, as an edit made at [atMillis]. */
    fun write(userId: UUID, id: UUID, body: SupermarketUpsertDto, atMillis: Long): Written<SupermarketDto> {
        val fields = SupermarketRecord(
            id = id,
            name = requiredText("name", body.name, Limits.NAME),
            // The app shows a placeholder without one
            logoUri = optionalText("logoUri", body.logoUri, Limits.URL).orEmpty(),
            mapsLink = requiredText("mapsLink", body.mapsLink, Limits.URL),
            ownerId = userId,
            updatedAtMillis = atMillis,
            deletedAtMillis = null,
        )

        val existing = repository.find(id)
        if (existing == null) {
            repository.insert(fields)
            return Written(fields.toDto(), created = true)
        }
        requireOwner(existing, userId)
        repository.update(fields)
        val restored = existing.deletedAtMillis != null
        if (restored) prices.touch(supermarketId = id)
        return Written(fields.toDto(), created = restored)
    }

    /** [delete] inside the caller's transaction, as an edit made at [atMillis]. */
    fun remove(userId: UUID, id: UUID, atMillis: Long) {
        val existing = findVisible(userId, id)?.takeIf { it.deletedAtMillis == null } ?: return
        requireOwner(existing, userId)
        repository.update(existing.copy(updatedAtMillis = atMillis, deletedAtMillis = clock.millis()))
    }

    /** The supermarket, deleted or not, unless it's another user's. */
    fun findVisible(userId: UUID, id: UUID): SupermarketRecord? = repository.find(id)?.takeIf { it.isVisibleTo(userId) }

    /** The supermarket if [userId] may record prices there: visible to them and not deleted. */
    fun findUsable(userId: UUID, id: UUID): SupermarketRecord? =
        findVisible(userId, id)?.takeIf { it.deletedAtMillis == null }

    private fun requireOwner(supermarket: SupermarketRecord, userId: UUID) {
        when (supermarket.ownerId) {
            userId -> Unit
            null -> throw ApiException.forbidden("Shared supermarket ${supermarket.id} can't be changed")
            else -> throw ApiException.notFound("No supermarket ${supermarket.id}")
        }
    }

    private fun SupermarketRecord.isVisibleTo(userId: UUID) = ownerId == null || ownerId == userId
}

internal fun SupermarketRecord.toDto() = SupermarketDto(
    id = id.toString(),
    name = name,
    logoUri = logoUri,
    mapsLink = mapsLink,
    ownerId = ownerId?.toString(),
    updatedAtMillis = updatedAtMillis,
)
