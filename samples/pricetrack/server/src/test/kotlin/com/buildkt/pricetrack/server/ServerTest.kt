package com.buildkt.pricetrack.server

import com.buildkt.backend.auth.TokenSettings
import com.buildkt.backend.core.BackendJson
import com.buildkt.backend.persistence.DatabaseSettings
import com.buildkt.backend.persistence.pooledDataSource
import com.buildkt.backend.testing.TestClock
import com.buildkt.backend.testing.TestPostgres
import com.buildkt.pricetrack.api.ApiRoutes
import com.buildkt.pricetrack.api.CredentialsDto
import com.buildkt.pricetrack.api.ErrorResponseDto
import com.buildkt.pricetrack.api.SessionDto
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.HttpRequestBuilder
import io.ktor.client.request.bearerAuth
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.testing.testApplication
import java.nio.file.Files
import kotlin.test.AfterTest
import kotlin.test.assertEquals
import kotlinx.coroutines.Dispatchers

/**
 * Base of the server's route tests: a fresh database per test (embedded PostgreSQL, migrated), a [TestClock], and
 * [api] to run requests against the whole server module in memory.
 */
abstract class ServerTest {

    protected val clock = TestClock()
    private val database = TestPostgres.newDatabase()
    protected val dataSource = pooledDataSource(
        DatabaseSettings(database.jdbcUrl, database.username, database.password, maximumPoolSize = 4),
    ).also(PriceTrackMigrations::migrate)

    @AfterTest
    fun closeDataSource() = dataSource.close()

    protected fun config(authRateLimitPerMinute: Int = 1_000) = ServerConfig(
        port = 0,
        database = DatabaseSettings(database.jdbcUrl, database.username, database.password),
        tokens = TokenSettings(issuer = "test", audience = "test-app", secret = "test-secret-with-at-least-32-bytes!!"),
        storageDirectory = Files.createTempDirectory("pricetrack-storage"),
        authRateLimitPerMinute = authRateLimitPerMinute,
    )

    protected fun api(config: ServerConfig = config(), block: suspend Api.() -> Unit) = testApplication {
        val dependencies = ServerDependencies.create(
            config = config,
            dataSource = dataSource,
            clock = clock,
            ioDispatcher = Dispatchers.Unconfined,
            cpuDispatcher = Dispatchers.Unconfined,
        )
        application { priceTrackModule(dependencies) }
        val client = createClient { install(ContentNegotiation) { json(BackendJson) } }
        Api(client).block()
    }

    /** Runs raw SQL, for state the API can't create (shared supermarkets). */
    protected fun sql(statement: String) {
        dataSource.connection.use { connection ->
            connection.createStatement().use { it.execute(statement) }
            connection.commit()
        }
    }

    class Api(val client: HttpClient) {

        suspend fun signUp(email: String = "ada@example.com", password: String = "correct horse battery"): SessionDto {
            val response = client.post(ApiRoutes.Auth.SIGN_UP) { json(CredentialsDto(email, password)) }
            assertEquals(HttpStatusCode.Created, response.status)
            return response.body()
        }
    }
}

fun HttpRequestBuilder.json(body: Any) {
    contentType(ContentType.Application.Json)
    setBody(body)
}

fun HttpRequestBuilder.auth(session: SessionDto) = bearerAuth(session.accessToken)

suspend fun HttpResponse.assertError(status: HttpStatusCode, code: String) {
    assertEquals(status, this.status)
    assertEquals(code, body<ErrorResponseDto>().code)
}
