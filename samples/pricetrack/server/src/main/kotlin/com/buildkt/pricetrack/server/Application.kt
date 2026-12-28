package com.buildkt.pricetrack.server

import com.buildkt.backend.persistence.pooledDataSource
import com.buildkt.pricetrack.server.sync.SyncService
import io.ktor.server.application.ApplicationStopped
import io.ktor.server.engine.embeddedServer
import io.ktor.server.netty.Netty
import java.time.Clock
import kotlin.time.Duration.Companion.days
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.slf4j.LoggerFactory

/** Starts the PriceTrack API with its configuration from the environment (see [ServerConfig]). */
fun main() = runServer(ServerConfig.fromEnvironment())

/** Migrates the database, wires the server and serves until the process stops. */
fun runServer(config: ServerConfig) {
    val dataSource = pooledDataSource(config.database)
    PriceTrackMigrations.migrate(dataSource)

    // The composition root is where the real dispatchers are chosen; everything else gets them injected.
    @Suppress("InjectedDispatcher")
    val backgroundScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    @Suppress("InjectedDispatcher")
    val dependencies = ServerDependencies.create(
        config = config,
        dataSource = dataSource,
        clock = Clock.systemUTC(),
        ioDispatcher = Dispatchers.IO,
        cpuDispatcher = Dispatchers.Default,
        backgroundScope = backgroundScope,
    )

    backgroundScope.launch { purgeDeletedDaily(dependencies.sync) }

    embeddedServer(Netty, port = config.port) {
        monitor.subscribe(ApplicationStopped) {
            backgroundScope.cancel()
            dataSource.close()
            (dependencies.storage as? AutoCloseable)?.close()
        }
        priceTrackModule(dependencies)
    }.start(wait = true)
}

/** How long a device can stay offline and still sync incrementally. */
private val DELETED_RETENTION = 90.days

private suspend fun purgeDeletedDaily(sync: SyncService) {
    val logger = LoggerFactory.getLogger("com.buildkt.pricetrack.server.purge")
    while (true) {
        try {
            logger.info("Purged {} deleted rows", sync.purgeDeleted(DELETED_RETENTION))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            logger.error("Purging deleted rows failed; trying again tomorrow", e)
        }
        delay(1.days)
    }
}
