package com.buildkt.pricetrack.server

import com.buildkt.backend.auth.AuthMigrations
import com.buildkt.backend.auth.AuthService
import com.buildkt.backend.auth.GoogleIdTokenVerifier
import com.buildkt.backend.auth.JwksGoogleIdTokenVerifier
import com.buildkt.backend.auth.LinkAuthEmails
import com.buildkt.backend.auth.PasswordHasher
import com.buildkt.backend.auth.TokenService
import com.buildkt.backend.email.ConsoleEmailSender
import com.buildkt.backend.email.EmailSender
import com.buildkt.backend.email.SmtpEmailSender
import com.buildkt.backend.persistence.Transactor
import com.buildkt.backend.persistence.migrate
import com.buildkt.backend.storage.LocalDiskObjectStorage
import com.buildkt.backend.storage.ObjectStorage
import com.buildkt.pricetrack.server.price.PriceRepository
import com.buildkt.pricetrack.server.price.PriceService
import com.buildkt.pricetrack.server.product.ProductRepository
import com.buildkt.pricetrack.server.product.ProductService
import com.buildkt.pricetrack.server.supermarket.SupermarketRepository
import com.buildkt.pricetrack.server.supermarket.SupermarketService
import java.time.Clock
import javax.sql.DataSource
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope

/**
 * The server's object graph, built by hand: the composition root. `main` builds it with real dispatchers and the
 * system clock; tests build it with a test database, clock and dispatchers.
 */
class ServerDependencies(
    val config: ServerConfig,
    val transactor: Transactor,
    val tokens: TokenService,
    val auth: AuthService,
    val products: ProductService,
    val supermarkets: SupermarketService,
    val prices: PriceService,
    val storage: ObjectStorage,
) {
    companion object {
        /**
         * Wires everything on top of [dataSource]. [ioDispatcher] runs blocking IO (JDBC, files); [cpuDispatcher]
         * runs CPU-heavy work (password hashing); [backgroundScope] outlives requests and sends emails.
         */
        fun create(
            config: ServerConfig,
            dataSource: DataSource,
            clock: Clock,
            ioDispatcher: CoroutineDispatcher,
            cpuDispatcher: CoroutineDispatcher,
            backgroundScope: CoroutineScope,
            emailSender: EmailSender = config.smtp?.let { SmtpEmailSender(it, ioDispatcher) } ?: ConsoleEmailSender(),
            google: GoogleIdTokenVerifier? = config.googleClientId?.let {
                JwksGoogleIdTokenVerifier(it, clock, ioDispatcher)
            },
        ): ServerDependencies {
            val transactor = Transactor(dataSource, ioDispatcher)
            val tokens = TokenService(config.tokens, clock)
            val productRepository = ProductRepository()
            val supermarkets = SupermarketService(transactor, SupermarketRepository(), clock)

            return ServerDependencies(
                config = config,
                transactor = transactor,
                tokens = tokens,
                auth = AuthService(
                    transactor = transactor,
                    hasher = PasswordHasher(),
                    tokens = tokens,
                    clock = clock,
                    hashingDispatcher = cpuDispatcher,
                    emails = LinkAuthEmails(emailSender, appName = "PriceTrack", publicUrl = config.publicUrl),
                    emailScope = backgroundScope,
                    google = google,
                ),
                products = ProductService(transactor, productRepository, clock),
                supermarkets = supermarkets,
                prices = PriceService(transactor, PriceRepository(), productRepository, supermarkets, clock),
                storage = LocalDiskObjectStorage(config.storageDirectory, ioDispatcher),
            )
        }
    }
}

/** Brings the database schema up to date: the auth library's tables first, since PriceTrack's reference them. */
object PriceTrackMigrations {
    fun migrate(dataSource: DataSource) {
        AuthMigrations.migrate(dataSource)
        migrate(dataSource, location = "classpath:db/migration", historyTable = "flyway_history_pricetrack")
    }
}
