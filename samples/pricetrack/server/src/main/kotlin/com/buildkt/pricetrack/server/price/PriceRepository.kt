package com.buildkt.pricetrack.server.price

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
    )
}
