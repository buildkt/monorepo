package com.buildkt.backend.auth

import com.buildkt.backend.persistence.migrate as migrateLocation
import javax.sql.DataSource
import org.jetbrains.exposed.v1.core.Table
import org.jetbrains.exposed.v1.core.java.javaUUID

/** The auth library's tables, created by its own migrations in `db/backend-auth`. */
internal object Users : Table("auth_users") {
    val id = javaUUID("id")
    val email = text("email")
    val passwordHash = text("password_hash")
    val createdAtMillis = long("created_at_millis")

    override val primaryKey = PrimaryKey(id)
}

/**
 * One row per refresh token. Tokens issued from one login share a [familyId]: presenting a token that was already
 * rotated away revokes the whole family, since only a stolen copy can be used twice.
 */
internal object RefreshTokens : Table("auth_refresh_tokens") {
    val id = javaUUID("id")
    val userId = javaUUID("user_id").references(Users.id)
    val familyId = javaUUID("family_id")
    val tokenHash = text("token_hash")
    val expiresAtMillis = long("expires_at_millis")
    val revokedAtMillis = long("revoked_at_millis").nullable()
    val createdAtMillis = long("created_at_millis")

    override val primaryKey = PrimaryKey(id)
}

/** The auth library's migrations. Run them before the app's, whose tables reference `auth_users(id)`. */
object AuthMigrations {
    const val LOCATION = "classpath:db/backend-auth"
    const val HISTORY_TABLE = "flyway_history_auth"

    fun migrate(dataSource: DataSource) = migrateLocation(dataSource, LOCATION, HISTORY_TABLE)
}
