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
import com.buildkt.backend.persistence.ChangeFeed
import com.buildkt.backend.persistence.Transactor
import com.buildkt.backend.persistence.migrate
import com.buildkt.backend.storage.LocalDiskObjectStorage
import com.buildkt.backend.storage.ObjectStorage
import com.buildkt.backend.storage.s3.S3ObjectStorage
import com.buildkt.pricetrack.server.price.PriceRepository
import com.buildkt.pricetrack.server.price.PriceService
import com.buildkt.pricetrack.server.product.ProductRepository
import com.buildkt.pricetrack.server.product.ProductService
import com.buildkt.pricetrack.server.supermarket.SupermarketRepository
import com.buildkt.pricetrack.server.supermarket.SupermarketService
import com.buildkt.pricetrack.server.sync.SyncService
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
    val sync: SyncService,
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
            val supermarketRepository = SupermarketRepository()
            val priceRepository = PriceRepository()
            val products = ProductService(transactor, productRepository, priceRepository, clock)
            val supermarkets = SupermarketService(transactor, supermarketRepository, priceRepository, clock)
            val prices = PriceService(transactor, priceRepository, productRepository, supermarkets, clock)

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
                products = products,
                supermarkets = supermarkets,
                prices = prices,
                sync = SyncService(
                    transactor = transactor,
                    products = products,
                    supermarkets = supermarkets,
                    prices = prices,
                    productRepository = productRepository,
                    supermarketRepository = supermarketRepository,
                    priceRepository = priceRepository,
                    clock = clock,
                ),
                storage = config.s3?.let { S3ObjectStorage(it, ioDispatcher) }
                    ?: LocalDiskObjectStorage(config.storageDirectory, ioDispatcher),
            )
        }
    }
}

/** Brings the database schema up to date: the libraries' parts first, since PriceTrack's tables use them. */
object PriceTrackMigrations {
    fun migrate(dataSource: DataSource) {
        AuthMigrations.migrate(dataSource)
        ChangeFeed.migrate(dataSource)
        migrate(dataSource, location = "classpath:db/migration", historyTable = "flyway_history_pricetrack")
    }
}
