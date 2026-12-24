package com.buildkt.pricetrack.server.product

import com.buildkt.backend.persistence.ChangeFeed
import com.buildkt.backend.persistence.containsPattern
import com.buildkt.pricetrack.server.ProductsTable
import java.util.UUID
import org.jetbrains.exposed.v1.core.Op
import org.jetbrains.exposed.v1.core.ResultRow
import org.jetbrains.exposed.v1.core.SortOrder
import org.jetbrains.exposed.v1.core.and
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.core.inList
import org.jetbrains.exposed.v1.core.isNull
import org.jetbrains.exposed.v1.core.like
import org.jetbrains.exposed.v1.core.lowerCase
import org.jetbrains.exposed.v1.core.or
import org.jetbrains.exposed.v1.jdbc.insert
import org.jetbrains.exposed.v1.jdbc.selectAll
import org.jetbrains.exposed.v1.jdbc.update

/** A row of `products`. */
data class ProductRecord(
    val id: UUID,
    val name: String,
    val helperText: String?,
    val barcode: String?,
    val brand: String?,
    val imagePath: String?,
    val createdBy: UUID,
    val updatedAtMillis: Long,
    val deletedAtMillis: Long?,
    /** Set by the database on every write. */
    val changeSeq: Long = 0,
)

/** `products` queries. Every function runs inside the caller's transaction (see `Transactor`). */
class ProductRepository {

    fun page(offset: Int, limit: Int, query: String?, brand: String?): List<ProductRecord> {
        var condition: Op<Boolean> = ProductsTable.deletedAtMillis.isNull()
        if (query != null) {
            val pattern = containsPattern(query.lowercase())
            condition = condition and (
                (ProductsTable.name.lowerCase() like pattern) or (ProductsTable.brand.lowerCase() like pattern)
                )
        }
        if (brand != null) condition = condition and (ProductsTable.brand eq brand)

        return ProductsTable.selectAll()
            .where(condition)
            .orderBy(ProductsTable.name.lowerCase() to SortOrder.ASC, ProductsTable.id to SortOrder.ASC)
            .limit(limit)
            .offset(offset.toLong())
            .map { it.toRecord() }
    }

    /** The product, deleted or not. */
    fun find(id: UUID): ProductRecord? =
        ProductsTable.selectAll().where { ProductsTable.id eq id }.singleOrNull()?.toRecord()

    /** The products with these [ids] that aren't deleted. */
    fun findAll(ids: Collection<UUID>): List<ProductRecord> = ProductsTable.selectAll()
        .where { (ProductsTable.id inList ids) and ProductsTable.deletedAtMillis.isNull() }
        .map { it.toRecord() }

    /** Changes after number [after], deletions included, oldest first. */
    fun changes(after: Long, limit: Int): List<ProductRecord> =
        ChangeFeed.changes(ProductsTable, after, limit).map { it.toRecord() }

    fun insert(record: ProductRecord) {
        ProductsTable.insert {
            it[id] = record.id
            it[createdBy] = record.createdBy
            it.writeFields(record)
        }
    }

    /** Replaces the editable fields, and un-deletes the product if [record] isn't deleted. */
    fun update(record: ProductRecord) {
        ProductsTable.update({ ProductsTable.id eq record.id }) { it.writeFields(record) }
    }

    private fun org.jetbrains.exposed.v1.core.statements.UpdateBuilder<*>.writeFields(record: ProductRecord) {
        this[ProductsTable.name] = record.name
        this[ProductsTable.helperText] = record.helperText
        this[ProductsTable.barcode] = record.barcode
        this[ProductsTable.brand] = record.brand
        this[ProductsTable.imagePath] = record.imagePath
        this[ProductsTable.updatedAtMillis] = record.updatedAtMillis
        this[ProductsTable.deletedAtMillis] = record.deletedAtMillis
    }

    private fun ResultRow.toRecord() = ProductRecord(
        id = this[ProductsTable.id],
        name = this[ProductsTable.name],
        helperText = this[ProductsTable.helperText],
        barcode = this[ProductsTable.barcode],
        brand = this[ProductsTable.brand],
        imagePath = this[ProductsTable.imagePath],
        createdBy = this[ProductsTable.createdBy],
        updatedAtMillis = this[ProductsTable.updatedAtMillis],
        deletedAtMillis = this[ProductsTable.deletedAtMillis],
        changeSeq = this[ProductsTable.changeSeq],
    )
}
