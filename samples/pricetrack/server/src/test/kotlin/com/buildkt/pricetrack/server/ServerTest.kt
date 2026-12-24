package com.buildkt.pricetrack.server

import com.buildkt.backend.auth.GoogleIdentity
import com.buildkt.backend.auth.TokenSettings
import com.buildkt.backend.core.BackendJson
import com.buildkt.backend.email.Email
import com.buildkt.backend.persistence.DatabaseSettings
import com.buildkt.backend.persistence.pooledDataSource
import com.buildkt.backend.testing.TestClock
import com.buildkt.backend.testing.TestPostgres
import com.buildkt.pricetrack.api.ApiRoutes
import com.buildkt.pricetrack.api.CredentialsDto
import com.buildkt.pricetrack.api.EmailTokenDto
import com.buildkt.pricetrack.api.ErrorResponseDto
import com.buildkt.pricetrack.api.SessionDto
import com.buildkt.pricetrack.server.sync.SyncService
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
import kotlinx.coroutines.CoroutineScope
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
        s3 = null,
        storageDirectory = Files.createTempDirectory("pricetrack-storage"),
        trustedProxies = 0,
        metricsToken = null,
        authRateLimitPerMinute = authRateLimitPerMinute,
        publicUrl = "https://pricetrack.test/",
        smtp = null,
        googleClientId = null,
        appLinks = AppLinks("com.buildkt.pricetrack", listOf("AA:BB"), debugScheme = "pricetrack-debug"),
    )

    protected val emails = mutableListOf<Email>()
    protected var googleIdentity: GoogleIdentity? = null

    protected fun api(config: ServerConfig = config(), block: suspend Api.() -> Unit) = testApplication {
        val dependencies = ServerDependencies.create(
            config = config,
            dataSource = dataSource,
            clock = clock,
            ioDispatcher = Dispatchers.Unconfined,
            cpuDispatcher = Dispatchers.Unconfined,
            backgroundScope = CoroutineScope(Dispatchers.Unconfined),
            emailSender = { emails += it },
            google = { _, _ -> googleIdentity },
        )
        application { priceTrackModule(dependencies) }
        val client = createClient { install(ContentNegotiation) { json(BackendJson) } }
        Api(client, emails, dependencies.sync).block()
    }

    /** Runs raw SQL, for state the API can't create (shared supermarkets). */
    protected fun sql(statement: String) {
        dataSource.connection.use { connection ->
            connection.createStatement().use { it.execute(statement) }
            connection.commit()
        }
    }

    class Api(val client: HttpClient, private val emails: List<Email>, val sync: SyncService) {

        suspend fun signIn(email: String, password: String = "correct horse battery"): SessionDto =
            client.post(ApiRoutes.Auth.LOG_IN) { json(CredentialsDto(email, password)) }.body()

        /** The token in the last email sent to [email]. */
        fun emailedToken(email: String): String =
            emails.last { it.to == email }.text.substringAfter("?token=").substringBefore("\n")

        /** Signs up and confirms the email, which signs in. */
        suspend fun signUp(email: String = "ada@example.com", password: String = "correct horse battery"): SessionDto {
            val response = client.post(ApiRoutes.Auth.SIGN_UP) { json(CredentialsDto(email, password)) }
            assertEquals(HttpStatusCode.Created, response.status)
            return client.post(ApiRoutes.Auth.VERIFY_EMAIL) { json(EmailTokenDto(emailedToken(email))) }.body()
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
