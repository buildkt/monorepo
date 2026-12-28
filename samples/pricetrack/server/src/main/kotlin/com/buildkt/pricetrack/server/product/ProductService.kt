package com.buildkt.pricetrack.server.product

import com.buildkt.backend.core.ApiException
import com.buildkt.backend.persistence.Transactor
import com.buildkt.pricetrack.api.ProductDto
import com.buildkt.pricetrack.api.ProductUpsertDto
import com.buildkt.pricetrack.server.Limits
import com.buildkt.pricetrack.server.Written
import com.buildkt.pricetrack.server.optionalText
import com.buildkt.pricetrack.server.requiredText
import java.time.Clock
import java.util.UUID

/**
 * The shared product catalog: every signed-in user reads every product and may add products. Only the user who
 * created a product may change or delete it.
 */
class ProductService(
    private val transactor: Transactor,
    private val repository: ProductRepository,
    private val clock: Clock,
) {

    suspend fun page(offset: Int, limit: Int, query: String?, brand: String?): List<ProductDto> =
        transactor.transaction { repository.page(offset, limit, query, brand) }.map { it.toDto() }

    suspend fun get(id: UUID): ProductDto = transactor.transaction { repository.find(id) }
        ?.takeIf { it.deletedAtMillis == null }
        ?.toDto()
        ?: throw ApiException.notFound("No product $id")

    /** Creates the product [id], or replaces it (bringing it back if it was deleted). */
    suspend fun upsert(userId: UUID, id: UUID, body: ProductUpsertDto): Written<ProductDto> {
        val now = clock.millis()
        val fields = ProductRecord(
            id = id,
            name = requiredText("name", body.name, Limits.NAME),
            helperText = optionalText("helperText", body.helperText, Limits.TEXT),
            barcode = optionalText("barcode", body.barcode, Limits.BARCODE),
            brand = optionalText("brand", body.brand, Limits.NAME),
            imagePath = optionalText("imagePath", body.imagePath, Limits.PATH),
            createdBy = userId,
            updatedAtMillis = now,
            deletedAtMillis = null,
        )

        return transactor.transaction {
            val existing = repository.find(id)
            if (existing == null) {
                repository.insert(fields)
                Written(fields.toDto(), created = true)
            } else {
                requireCreator(existing, userId)
                val updated = fields.copy(createdBy = existing.createdBy)
                repository.update(updated)
                Written(updated.toDto(), created = existing.deletedAtMillis != null)
            }
        }
    }

    /** Deletes the product. Deleting one that doesn't exist (or no longer does) succeeds, so retries are safe. */
    suspend fun delete(userId: UUID, id: UUID) = transactor.transaction {
        val existing = repository.find(id)?.takeIf { it.deletedAtMillis == null } ?: return@transaction
        requireCreator(existing, userId)
        repository.update(existing.copy(updatedAtMillis = clock.millis(), deletedAtMillis = clock.millis()))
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
