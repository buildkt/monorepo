package com.buildkt.pricetrack.server.sync

import com.buildkt.backend.core.ApiException
import com.buildkt.backend.persistence.ChangeCursor
import com.buildkt.backend.persistence.ChangeFeed
import com.buildkt.backend.persistence.Transactor
import com.buildkt.pricetrack.api.ApiRoutes.Sync
import com.buildkt.pricetrack.api.ErrorCodes
import com.buildkt.pricetrack.api.SyncChangesDto
import com.buildkt.pricetrack.api.SyncEntity
import com.buildkt.pricetrack.api.SyncOperationDto
import com.buildkt.pricetrack.api.SyncOutcome
import com.buildkt.pricetrack.api.SyncResultDto
import com.buildkt.pricetrack.server.PricesTable
import com.buildkt.pricetrack.server.ProductsTable
import com.buildkt.pricetrack.server.SupermarketsTable
import com.buildkt.pricetrack.server.price.PriceRecord
import com.buildkt.pricetrack.server.price.PriceRepository
import com.buildkt.pricetrack.server.price.PriceService
import com.buildkt.pricetrack.server.price.toDto
import com.buildkt.pricetrack.server.product.ProductRecord
import com.buildkt.pricetrack.server.product.ProductRepository
import com.buildkt.pricetrack.server.product.ProductService
import com.buildkt.pricetrack.server.product.toDto
import com.buildkt.pricetrack.server.supermarket.SupermarketRecord
import com.buildkt.pricetrack.server.supermarket.SupermarketRepository
import com.buildkt.pricetrack.server.supermarket.SupermarketService
import com.buildkt.pricetrack.server.supermarket.toDto
import io.ktor.http.HttpStatusCode
import java.time.Clock
import java.util.UUID
import kotlin.time.Duration
import org.jetbrains.exposed.v1.core.notInSubQuery
import org.jetbrains.exposed.v1.jdbc.select

/**
 * Offline sync: a device pushes the edits it made, then pulls what changed since its last pull. Who may see and
 * change what is up to the resources' own services.
 */
class SyncService(
    private val transactor: Transactor,
    private val products: ProductService,
    private val supermarkets: SupermarketService,
    private val prices: PriceService,
    private val productRepository: ProductRepository,
    private val supermarketRepository: SupermarketRepository,
    private val priceRepository: PriceRepository,
    private val clock: Clock,
) {

    /** The first [limit] changes [userId] may see after [cursor]; 410 when the device has to start over without one. */
    suspend fun changes(userId: UUID, cursor: ChangeCursor?, limit: Int): SyncChangesDto = transactor.snapshot {
        val from = ChangeFeed.resume(this, cursor)
            ?: throw ApiException(HttpStatusCode.Gone, ErrorCodes.SYNC_CURSOR_EXPIRED, "Start over without a cursor")

        // One more than asked, to know whether there's more
        val allProducts = productRepository.changes(from.position, limit + 1)
        val allSupermarkets = supermarketRepository.changes(userId, from.position, limit + 1)
        val allPrices = priceRepository.changes(userId, from.position, limit + 1)

        val numbers = (
            allProducts.map { it.changeSeq } + allSupermarkets.map { it.changeSeq } + allPrices.map { it.changeSeq }
            ).sorted()
        val end = numbers.take(limit).lastOrNull() ?: from.position
        val hasMore = numbers.size > limit
        val next = from.copy(position = end)
        page(
            userId = userId,
            products = allProducts.filter { it.changeSeq <= end },
            supermarkets = allSupermarkets.filter { it.changeSeq <= end },
            prices = allPrices.filter { it.changeSeq <= end },
            end = end,
            nextCursor = if (hasMore) next else ChangeFeed.caughtUp(next, SYNCED_TABLES),
            hasMore = hasMore,
        )
    }

    private fun page(
        userId: UUID,
        products: List<ProductRecord>,
        supermarkets: List<SupermarketRecord>,
        prices: List<PriceRecord>,
        end: Long,
        nextCursor: ChangeCursor,
        hasMore: Boolean,
    ): SyncChangesDto {
        val livePrices = prices.filter { it.deletedAtMillis == null }
        // A price may come before a product that was edited after it. Send that product now too (and again in its turn),
        // so a device never gets a price without its product and supermarket.
        val laterProducts = productRepository.findAll(livePrices.map { it.productId }.distinct())
            .filter { it.changeSeq > end }
        val laterSupermarkets = supermarketRepository.findAll(livePrices.map { it.supermarketId }.distinct())
            .filter { it.changeSeq > end && (it.ownerId == null || it.ownerId == userId) }

        return SyncChangesDto(
            products = (products.filter { it.deletedAtMillis == null } + laterProducts).map { it.toDto() },
            supermarkets = (supermarkets.filter { it.deletedAtMillis == null } + laterSupermarkets).map { it.toDto() },
            prices = livePrices.map { it.toDto() },
            deletedProductIds = products.filter { it.deletedAtMillis != null }.map { it.id.toString() },
            deletedSupermarketIds = supermarkets.filter { it.deletedAtMillis != null }.map { it.id.toString() },
            deletedPriceIds = prices.filter { it.deletedAtMillis != null }.map { it.id.toString() },
            nextCursor = nextCursor.toString(),
            hasMore = hasMore,
        )
    }

    /**
     * Applies [operations] in order and reports on each. One that can't be applied doesn't stop the others. The last
     * edit wins, by the time the user made it; a device's clock can't push an edit into the future.
     */
    suspend fun push(userId: UUID, operations: List<SyncOperationDto>): List<SyncResultDto> {
        if (operations.size > Sync.MAX_OPERATIONS) {
            throw ApiException.badRequest("At most ${Sync.MAX_OPERATIONS} operations per push")
        }
        return transactor.transaction {
            // Compare and write without anyone writing in between
            ChangeFeed.lock(this)
            operations.map { apply(userId, it) }
        }
    }

    private fun apply(userId: UUID, operation: SyncOperationDto): SyncResultDto {
        val id = runCatching { UUID.fromString(operation.id) }.getOrNull()
            ?: return SyncResultDto(operation.id, SyncOutcome.REJECTED, ErrorCodes.BAD_REQUEST)
        val at = minOf(operation.updatedAtMillis, clock.millis())
        return try {
            val lastEdit = lastEdit(userId, operation.entity, id)
            if (lastEdit != null && at < lastEdit) {
                result(userId, operation, id, SyncOutcome.STALE)
            } else {
                write(userId, operation, id, at)
                result(userId, operation, id, SyncOutcome.APPLIED)
            }
        } catch (e: ApiException) {
            result(userId, operation, id, SyncOutcome.REJECTED, e.code)
        }
    }

    private fun lastEdit(userId: UUID, entity: SyncEntity, id: UUID): Long? = when (entity) {
        SyncEntity.PRODUCT -> productRepository.find(id)?.updatedAtMillis
        SyncEntity.SUPERMARKET -> supermarkets.findVisible(userId, id)?.updatedAtMillis
        SyncEntity.PRICE -> priceRepository.find(id)?.takeIf { it.ownerId == userId }?.updatedAtMillis
    }

    private fun write(userId: UUID, operation: SyncOperationDto, id: UUID, at: Long) {
        when (operation.entity) {
            SyncEntity.PRODUCT ->
                if (operation.isDelete) {
                    products.remove(userId, id, at)
                } else {
                    products.write(userId, id, operation.product ?: throw missingBody(operation), at)
                }
            SyncEntity.SUPERMARKET ->
                if (operation.isDelete) {
                    supermarkets.remove(userId, id, at)
                } else {
                    supermarkets.write(userId, id, operation.supermarket ?: throw missingBody(operation), at)
                }
            SyncEntity.PRICE ->
                if (operation.isDelete) {
                    prices.remove(userId, id, at)
                } else {
                    prices.write(userId, id, operation.price ?: throw missingBody(operation), at)
                }
        }
    }

    private fun missingBody(operation: SyncOperationDto) =
        ApiException.badRequest("${operation.entity} ${operation.id} has nothing to write")

    /** The outcome, with what the server holds now, so the device ends up with the same whatever happened. */
    private fun result(
        userId: UUID,
        operation: SyncOperationDto,
        id: UUID,
        outcome: SyncOutcome,
        errorCode: String? = null,
    ): SyncResultDto {
        val result = SyncResultDto(operation.id, outcome, errorCode)
        return when (operation.entity) {
            SyncEntity.PRODUCT ->
                result.copy(product = productRepository.find(id)?.takeIf { it.deletedAtMillis == null }?.toDto())
            SyncEntity.SUPERMARKET ->
                result.copy(supermarket = supermarkets.findUsable(userId, id)?.toDto())
            SyncEntity.PRICE -> result.copy(
                price = priceRepository.find(id)
                    ?.takeIf { it.ownerId == userId && it.deletedAtMillis == null }
                    ?.toDto(),
            )
        }
    }

    /**
     * Really deletes what was deleted more than [retention] ago. A device that hasn't synced since starts over. A
     * product or supermarket stays while a price refers to it.
     */
    suspend fun purgeDeleted(retention: Duration): Int = transactor.transaction {
        val before = clock.millis() - retention.inWholeMilliseconds
        ChangeFeed.purge(this, PricesTable, before) +
            ChangeFeed.purge(
                this,
                ProductsTable,
                before,
                ProductsTable.id notInSubQuery PricesTable.select(PricesTable.productId),
            ) +
            ChangeFeed.purge(
                this,
                SupermarketsTable,
                before,
                SupermarketsTable.id notInSubQuery PricesTable.select(PricesTable.supermarketId),
            )
    }

    private companion object {
        val SYNCED_TABLES = listOf(ProductsTable, SupermarketsTable, PricesTable)
    }
}
