package com.buildkt.backend.persistence

import com.zaxxer.hikari.HikariConfig
import com.zaxxer.hikari.HikariDataSource
import javax.sql.DataSource
import org.flywaydb.core.Flyway

/** How to reach the database: a JDBC URL (`jdbc:postgresql://host:5432/name`) and credentials. */
data class DatabaseSettings(
    val jdbcUrl: String,
    val username: String,
    val password: String,
    val maximumPoolSize: Int = 10,
) {
    override fun toString() = "DatabaseSettings(jdbcUrl=$jdbcUrl, username=$username, password=***)"
}

/** A pooled [DataSource] for [settings]. Close it when the server stops. */
fun pooledDataSource(settings: DatabaseSettings): HikariDataSource = HikariDataSource(
    HikariConfig().apply {
        jdbcUrl = settings.jdbcUrl
        username = settings.username
        password = settings.password
        maximumPoolSize = settings.maximumPoolSize
        isAutoCommit = false
        transactionIsolation = "TRANSACTION_READ_COMMITTED"
        poolName = "backend"
    },
)

/**
 * Applies the Flyway migrations found at [location] (for example `classpath:db/migration`), recording them in
 * [historyTable].
 *
 * Each library that owns tables (such as `library/backend/auth`) keeps its own location and history table, so its
 * version numbers never collide with the app's. Run the libraries' migrations before the app's, since app tables may
 * reference theirs.
 */
fun migrate(dataSource: DataSource, location: String, historyTable: String) {
    Flyway.configure()
        .dataSource(dataSource)
        .locations(location)
        .table(historyTable)
        .baselineOnMigrate(true)
        .baselineVersion("0")
        .load()
        .migrate()
}
