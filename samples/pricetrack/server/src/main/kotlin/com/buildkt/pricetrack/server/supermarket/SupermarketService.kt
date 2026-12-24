package com.buildkt.pricetrack.server.supermarket

import com.buildkt.backend.core.ApiException
import com.buildkt.backend.persistence.Transactor
import com.buildkt.pricetrack.api.SupermarketDto
import com.buildkt.pricetrack.api.SupermarketUpsertDto
import com.buildkt.pricetrack.server.Limits
import com.buildkt.pricetrack.server.Written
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
    private val clock: Clock,
) {

    suspend fun visibleTo(userId: UUID): List<SupermarketDto> =
        transactor.transaction { repository.visibleTo(userId) }.map { it.toDto() }

    suspend fun get(userId: UUID, id: UUID): SupermarketDto = transactor.transaction { repository.find(id) }
        ?.takeIf { it.deletedAtMillis == null && it.isVisibleTo(userId) }
        ?.toDto()
        ?: throw ApiException.notFound("No supermarket $id")

    suspend fun upsert(userId: UUID, id: UUID, body: SupermarketUpsertDto): Written<SupermarketDto> {
        val fields = SupermarketRecord(
            id = id,
            name = requiredText("name", body.name, Limits.NAME),
            logoUri = requiredText("logoUri", body.logoUri, Limits.URL),
            mapsLink = requiredText("mapsLink", body.mapsLink, Limits.URL),
            ownerId = userId,
            updatedAtMillis = clock.millis(),
            deletedAtMillis = null,
        )

        return transactor.transaction {
            val existing = repository.find(id)
            if (existing == null) {
                repository.insert(fields)
                Written(fields.toDto(), created = true)
            } else {
                requireOwner(existing, userId)
                repository.update(fields)
                Written(fields.toDto(), created = existing.deletedAtMillis != null)
            }
        }
    }

    /** Deletes the user's supermarket. Unknown ids (and other users' supermarkets) are ignored, so retries are safe. */
    suspend fun delete(userId: UUID, id: UUID) = transactor.transaction {
        val existing = repository.find(id)?.takeIf { it.deletedAtMillis == null && it.isVisibleTo(userId) }
            ?: return@transaction
        requireOwner(existing, userId)
        repository.update(existing.copy(updatedAtMillis = clock.millis(), deletedAtMillis = clock.millis()))
    }

    /** The supermarket if [userId] may record prices there: visible to them and not deleted. */
    fun findUsable(userId: UUID, id: UUID): SupermarketRecord? =
        repository.find(id)?.takeIf { it.deletedAtMillis == null && it.isVisibleTo(userId) }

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
