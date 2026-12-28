package com.buildkt.pricetrack.server.supermarket

import com.buildkt.pricetrack.server.SupermarketsTable
import java.util.UUID
import org.jetbrains.exposed.v1.core.ResultRow
import org.jetbrains.exposed.v1.core.SortOrder
import org.jetbrains.exposed.v1.core.and
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.core.isNull
import org.jetbrains.exposed.v1.core.lowerCase
import org.jetbrains.exposed.v1.core.or
import org.jetbrains.exposed.v1.core.statements.UpdateBuilder
import org.jetbrains.exposed.v1.jdbc.insert
import org.jetbrains.exposed.v1.jdbc.selectAll
import org.jetbrains.exposed.v1.jdbc.update

/** A row of `supermarkets`; [ownerId] `null` marks a shared supermarket. */
data class SupermarketRecord(
    val id: UUID,
    val name: String,
    val logoUri: String,
    val mapsLink: String,
    val ownerId: UUID?,
    val updatedAtMillis: Long,
    val deletedAtMillis: Long?,
)

/** `supermarkets` queries. Every function runs inside the caller's transaction (see `Transactor`). */
class SupermarketRepository {

    /** The shared supermarkets and [userId]'s own, not deleted. */
    fun visibleTo(userId: UUID): List<SupermarketRecord> = SupermarketsTable.selectAll()
        .where {
            SupermarketsTable.deletedAtMillis.isNull() and
                (SupermarketsTable.ownerId.isNull() or (SupermarketsTable.ownerId eq userId))
        }
        .orderBy(SupermarketsTable.name.lowerCase() to SortOrder.ASC, SupermarketsTable.id to SortOrder.ASC)
        .map { it.toRecord() }

    /** The supermarket, deleted or not, whoever owns it. */
    fun find(id: UUID): SupermarketRecord? =
        SupermarketsTable.selectAll().where { SupermarketsTable.id eq id }.singleOrNull()?.toRecord()

    fun insert(record: SupermarketRecord) {
        SupermarketsTable.insert {
            it[id] = record.id
            it[ownerId] = record.ownerId
            it.writeFields(record)
        }
    }

    fun update(record: SupermarketRecord) {
        SupermarketsTable.update({ SupermarketsTable.id eq record.id }) { it.writeFields(record) }
    }

    private fun UpdateBuilder<*>.writeFields(record: SupermarketRecord) {
        this[SupermarketsTable.name] = record.name
        this[SupermarketsTable.logoUri] = record.logoUri
        this[SupermarketsTable.mapsLink] = record.mapsLink
        this[SupermarketsTable.updatedAtMillis] = record.updatedAtMillis
        this[SupermarketsTable.deletedAtMillis] = record.deletedAtMillis
    }

    private fun ResultRow.toRecord() = SupermarketRecord(
        id = this[SupermarketsTable.id],
        name = this[SupermarketsTable.name],
        logoUri = this[SupermarketsTable.logoUri],
        mapsLink = this[SupermarketsTable.mapsLink],
        ownerId = this[SupermarketsTable.ownerId],
        updatedAtMillis = this[SupermarketsTable.updatedAtMillis],
        deletedAtMillis = this[SupermarketsTable.deletedAtMillis],
    )
}
