package com.buildkt.pricetrack.server.price

import com.buildkt.backend.persistence.ChangeFeed
import com.buildkt.pricetrack.server.PricesTable
import java.util.UUID
import org.jetbrains.exposed.v1.core.Op
import org.jetbrains.exposed.v1.core.ResultRow
import org.jetbrains.exposed.v1.core.SortOrder
import org.jetbrains.exposed.v1.core.and
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.core.isNull
import org.jetbrains.exposed.v1.core.statements.UpdateBuilder
import org.jetbrains.exposed.v1.jdbc.insert
import org.jetbrains.exposed.v1.jdbc.selectAll
import org.jetbrains.exposed.v1.jdbc.update

/** A row of `product_prices`. */
data class PriceRecord(
    val id: UUID,
    val ownerId: UUID,
    val productId: UUID,
    val supermarketId: UUID,
    val amountCents: Long,
    val recordedAtMillis: Long,
    val updatedAtMillis: Long,
    val deletedAtMillis: Long?,
    /** Set by the database on every write. */
    val changeSeq: Long = 0,
)

/** `product_prices` queries. Every function runs inside the caller's transaction (see `Transactor`). */
class PriceRepository {

    /** [ownerId]'s prices that aren't deleted, newest first, optionally of one product. */
    fun ownedBy(ownerId: UUID, productId: UUID?): List<PriceRecord> {
        var condition: Op<Boolean> = (PricesTable.ownerId eq ownerId) and PricesTable.deletedAtMillis.isNull()
        if (productId != null) condition = condition and (PricesTable.productId eq productId)
        return PricesTable.selectAll()
            .where(condition)
            .orderBy(PricesTable.recordedAtMillis to SortOrder.DESC, PricesTable.id to SortOrder.ASC)
            .map { it.toRecord() }
    }

    /** The price, deleted or not, whoever owns it. */
    fun find(id: UUID): PriceRecord? = PricesTable.selectAll().where { PricesTable.id eq id }.singleOrNull()?.toRecord()

    /** Changes to [ownerId]'s prices after number [after], deletions included, oldest first. */
    fun changes(ownerId: UUID, after: Long, limit: Int): List<PriceRecord> =
        ChangeFeed.changes(PricesTable, after, limit, PricesTable.ownerId eq ownerId).map { it.toRecord() }

    /**
     * Reports the prices of [productId] or [supermarketId] as changed. Devices drop them together with a deleted
     * product or supermarket, so they need them again when it comes back.
     */
    fun touch(productId: UUID? = null, supermarketId: UUID? = null) {
        val condition = if (productId != null) {
            PricesTable.productId eq productId
        } else {
            PricesTable.supermarketId eq requireNotNull(supermarketId)
        }
        // Any update gets a new change number, even one that changes nothing
        PricesTable.update({ condition }) { it[updatedAtMillis] = updatedAtMillis }
    }

    fun insert(record: PriceRecord) {
        PricesTable.insert {
            it[id] = record.id
            it[ownerId] = record.ownerId
            it.writeFields(record)
        }
    }

    fun update(record: PriceRecord) {
        PricesTable.update({ PricesTable.id eq record.id }) { it.writeFields(record) }
    }

    private fun UpdateBuilder<*>.writeFields(record: PriceRecord) {
        this[PricesTable.productId] = record.productId
        this[PricesTable.supermarketId] = record.supermarketId
        this[PricesTable.amountCents] = record.amountCents
        this[PricesTable.recordedAtMillis] = record.recordedAtMillis
        this[PricesTable.updatedAtMillis] = record.updatedAtMillis
        this[PricesTable.deletedAtMillis] = record.deletedAtMillis
    }

    private fun ResultRow.toRecord() = PriceRecord(
        id = this[PricesTable.id],
        ownerId = this[PricesTable.ownerId],
        productId = this[PricesTable.productId],
        supermarketId = this[PricesTable.supermarketId],
        amountCents = this[PricesTable.amountCents],
        recordedAtMillis = this[PricesTable.recordedAtMillis],
        updatedAtMillis = this[PricesTable.updatedAtMillis],
        deletedAtMillis = this[PricesTable.deletedAtMillis],
        changeSeq = this[PricesTable.changeSeq],
    )
}
