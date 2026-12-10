package com.buildkt.pricetrack.server

import org.jetbrains.exposed.v1.core.Table
import org.jetbrains.exposed.v1.core.java.javaUUID

/** Exposed mappings of `db/migration`. The SQL migrations own the schema; these only describe it. */
internal object ProductsTable : Table("products") {
    val id = javaUUID("id")
    val name = text("name")
    val helperText = text("helper_text").nullable()
    val barcode = text("barcode").nullable()
    val brand = text("brand").nullable()
    val imagePath = text("image_path").nullable()
    val createdBy = javaUUID("created_by")
    val updatedAtMillis = long("updated_at_millis")
    val deletedAtMillis = long("deleted_at_millis").nullable()

    override val primaryKey = PrimaryKey(id)
}

internal object SupermarketsTable : Table("supermarkets") {
    val id = javaUUID("id")
    val name = text("name")
    val logoUri = text("logo_uri")
    val mapsLink = text("maps_link")
    val ownerId = javaUUID("owner_id").nullable()
    val updatedAtMillis = long("updated_at_millis")
    val deletedAtMillis = long("deleted_at_millis").nullable()

    override val primaryKey = PrimaryKey(id)
}

internal object PricesTable : Table("product_prices") {
    val id = javaUUID("id")
    val ownerId = javaUUID("owner_id")
    val productId = javaUUID("product_id")
    val supermarketId = javaUUID("supermarket_id")
    val amountCents = long("amount_cents")
    val recordedAtMillis = long("recorded_at_millis")
    val updatedAtMillis = long("updated_at_millis")
    val deletedAtMillis = long("deleted_at_millis").nullable()

    override val primaryKey = PrimaryKey(id)
}
