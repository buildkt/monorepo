package com.buildkt.pricetrack.server

import com.buildkt.backend.persistence.pooledDataSource
import io.ktor.server.application.ApplicationStopped
import io.ktor.server.engine.embeddedServer
import io.ktor.server.netty.Netty
import java.time.Clock
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel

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

    embeddedServer(Netty, port = config.port) {
        monitor.subscribe(ApplicationStopped) {
            backgroundScope.cancel()
            dataSource.close()
        }
        priceTrackModule(dependencies)
    }.start(wait = true)
}
