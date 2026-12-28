package com.buildkt.pricetrack.server.price

import com.buildkt.backend.core.ApiException
import com.buildkt.backend.persistence.Transactor
import com.buildkt.pricetrack.api.ErrorCodes
import com.buildkt.pricetrack.api.PriceDto
import com.buildkt.pricetrack.api.PriceUpsertDto
import com.buildkt.pricetrack.server.Limits
import com.buildkt.pricetrack.server.Written
import com.buildkt.pricetrack.server.product.ProductRepository
import com.buildkt.pricetrack.server.supermarket.SupermarketService
import java.time.Clock
import java.util.UUID

/**
 * Prices are private: each user sees and changes only the prices they recorded, at a supermarket they can see, for a
 * product of the catalog. Another user's price behaves as if it didn't exist.
 */
class PriceService(
    private val transactor: Transactor,
    private val repository: PriceRepository,
    private val products: ProductRepository,
    private val supermarkets: SupermarketService,
    private val clock: Clock,
) {

    suspend fun ownedBy(userId: UUID, productId: UUID?): List<PriceDto> =
        transactor.transaction { repository.ownedBy(userId, productId) }.map { it.toDto() }

    suspend fun get(userId: UUID, id: UUID): PriceDto = transactor.transaction { repository.find(id) }
        ?.takeIf { it.ownerId == userId && it.deletedAtMillis == null }
        ?.toDto()
        ?: throw ApiException.notFound("No price $id")

    suspend fun upsert(userId: UUID, id: UUID, body: PriceUpsertDto): Written<PriceDto> =
        transactor.transaction { write(userId, id, body, clock.millis()) }

    /** Deletes the user's price. Unknown ids (and other users' prices) are ignored, so retries are safe. */
    suspend fun delete(userId: UUID, id: UUID) = transactor.transaction { remove(userId, id, clock.millis()) }

    /** [upsert] inside the caller's transaction, as an edit made at [atMillis]. */
    fun write(userId: UUID, id: UUID, body: PriceUpsertDto, atMillis: Long): Written<PriceDto> {
        if (body.amountCents !in 0..Limits.MAX_AMOUNT_CENTS) {
            throw ApiException.badRequest("'amountCents' must be between 0 and ${Limits.MAX_AMOUNT_CENTS}")
        }
        val productId = body.productId.toUuid("productId")
        val supermarketId = body.supermarketId.toUuid("supermarketId")
        val fields = PriceRecord(
            id = id,
            ownerId = userId,
            productId = productId,
            supermarketId = supermarketId,
            amountCents = body.amountCents,
            recordedAtMillis = body.recordedAtMillis,
            updatedAtMillis = atMillis,
            deletedAtMillis = null,
        )

        val product = products.find(productId)
        if (product == null || product.deletedAtMillis != null) {
            throw ApiException.badRequest("No product $productId", ErrorCodes.UNKNOWN_PRODUCT)
        }
        if (supermarkets.findUsable(userId, supermarketId) == null) {
            throw ApiException.badRequest("No supermarket $supermarketId", ErrorCodes.UNKNOWN_SUPERMARKET)
        }

        val existing = repository.find(id)
        if (existing == null) {
            repository.insert(fields)
            return Written(fields.toDto(), created = true)
        }
        if (existing.ownerId != userId) throw ApiException.notFound("No price $id")
        repository.update(fields)
        return Written(fields.toDto(), created = existing.deletedAtMillis != null)
    }

    /** [delete] inside the caller's transaction, as an edit made at [atMillis]. */
    fun remove(userId: UUID, id: UUID, atMillis: Long) {
        val existing = repository.find(id)
            ?.takeIf { it.ownerId == userId && it.deletedAtMillis == null }
            ?: return
        repository.update(existing.copy(updatedAtMillis = atMillis, deletedAtMillis = clock.millis()))
    }

    private fun String.toUuid(field: String): UUID = runCatching { UUID.fromString(this) }.getOrNull()
        ?: throw ApiException.badRequest("'$field' must be a UUID")
}

internal fun PriceRecord.toDto() = PriceDto(
    id = id.toString(),
    productId = productId.toString(),
    supermarketId = supermarketId.toString(),
    amountCents = amountCents,
    recordedAtMillis = recordedAtMillis,
    updatedAtMillis = updatedAtMillis,
)
