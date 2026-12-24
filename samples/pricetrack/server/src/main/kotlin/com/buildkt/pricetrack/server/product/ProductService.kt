package com.buildkt.pricetrack.server.product

import com.buildkt.backend.core.ApiException
import com.buildkt.backend.persistence.Transactor
import com.buildkt.pricetrack.api.ProductDto
import com.buildkt.pricetrack.api.ProductUpsertDto
import com.buildkt.pricetrack.server.Limits
import com.buildkt.pricetrack.server.Written
import com.buildkt.pricetrack.server.optionalText
import com.buildkt.pricetrack.server.price.PriceRepository
import java.time.Clock
import java.util.UUID

/**
 * The shared product catalog: every signed-in user reads every product and may add products. Only the user who
 * created a product may change or delete it.
 */
class ProductService(
    private val transactor: Transactor,
    private val repository: ProductRepository,
    private val prices: PriceRepository,
    private val clock: Clock,
) {

    suspend fun page(offset: Int, limit: Int, query: String?, brand: String?): List<ProductDto> =
        transactor.transaction { repository.page(offset, limit, query, brand) }.map { it.toDto() }

    suspend fun get(id: UUID): ProductDto = transactor.transaction { repository.find(id) }
        ?.takeIf { it.deletedAtMillis == null }
        ?.toDto()
        ?: throw ApiException.notFound("No product $id")

    /** Creates the product [id], or replaces it (bringing it back if it was deleted). */
    suspend fun upsert(userId: UUID, id: UUID, body: ProductUpsertDto): Written<ProductDto> =
        transactor.transaction { write(userId, id, body, clock.millis()) }

    /** Deletes the product. Deleting one that doesn't exist (or no longer does) succeeds, so retries are safe. */
    suspend fun delete(userId: UUID, id: UUID) = transactor.transaction { remove(userId, id, clock.millis()) }

    /** [upsert] inside the caller's transaction, as an edit made at [atMillis]. */
    fun write(userId: UUID, id: UUID, body: ProductUpsertDto, atMillis: Long): Written<ProductDto> {
        val name = optionalText("name", body.name, Limits.NAME)
        val helperText = optionalText("helperText", body.helperText, Limits.TEXT)
        // The app asks for one of the two
        if (name == null &&
            helperText == null
        ) {
            throw ApiException.badRequest("'name' or 'helperText' must not be blank")
        }
        val fields = ProductRecord(
            id = id,
            name = name.orEmpty(),
            helperText = helperText,
            barcode = optionalText("barcode", body.barcode, Limits.BARCODE),
            brand = optionalText("brand", body.brand, Limits.NAME),
            imagePath = optionalText("imagePath", body.imagePath, Limits.PATH),
            createdBy = userId,
            updatedAtMillis = atMillis,
            deletedAtMillis = null,
        )

        val existing = repository.find(id)
        if (existing == null) {
            repository.insert(fields)
            return Written(fields.toDto(), created = true)
        }
        requireCreator(existing, userId)
        val updated = fields.copy(createdBy = existing.createdBy)
        repository.update(updated)
        val restored = existing.deletedAtMillis != null
        if (restored) prices.touch(productId = id)
        return Written(updated.toDto(), created = restored)
    }

    /** [delete] inside the caller's transaction, as an edit made at [atMillis]. */
    fun remove(userId: UUID, id: UUID, atMillis: Long) {
        val existing = repository.find(id)?.takeIf { it.deletedAtMillis == null } ?: return
        requireCreator(existing, userId)
        repository.update(existing.copy(updatedAtMillis = atMillis, deletedAtMillis = clock.millis()))
    }

    /** A 403 unless [userId] created the product; for routes that change something the product owns. */
    suspend fun requireCreatorIfExists(userId: UUID, id: UUID) = transactor.transaction {
        repository.find(id)?.let { requireCreator(it, userId) }
    }

    private fun requireCreator(product: ProductRecord, userId: UUID) {
        if (product.createdBy != userId) {
            throw ApiException.forbidden("Only the user who added product ${product.id} can change it")
        }
    }
}

internal fun ProductRecord.toDto() = ProductDto(
    id = id.toString(),
    name = name,
    helperText = helperText,
    barcode = barcode,
    brand = brand,
    imagePath = imagePath,
    updatedAtMillis = updatedAtMillis,
)
