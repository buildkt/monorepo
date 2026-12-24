package com.buildkt.backend.storage.s3

import com.buildkt.backend.storage.ObjectKey
import com.buildkt.backend.storage.ObjectStorage
import com.buildkt.backend.storage.StoredObject
import io.ktor.http.BadContentTypeFormatException
import io.ktor.http.ContentType
import java.net.URI
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.runInterruptible
import kotlinx.coroutines.withContext
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider
import software.amazon.awssdk.core.checksums.RequestChecksumCalculation
import software.amazon.awssdk.core.checksums.ResponseChecksumValidation
import software.amazon.awssdk.core.sync.RequestBody
import software.amazon.awssdk.http.urlconnection.UrlConnectionHttpClient
import software.amazon.awssdk.regions.Region
import software.amazon.awssdk.services.s3.S3Client
import software.amazon.awssdk.services.s3.model.NoSuchKeyException

/**
 * A bucket of AWS S3 or any service that speaks its protocol: Cloudflare R2, Backblaze B2, Hetzner Object Storage,
 * MinIO, …
 *
 * @property endpoint the service's address; `null` for AWS S3 itself.
 * @property region `auto` for Cloudflare R2; for the others, what the service calls its region.
 * @property pathStyle `endpoint/bucket/key` addresses instead of `bucket.endpoint/key`, as MinIO needs.
 */
data class S3Settings(
    val bucket: String,
    val region: String,
    val accessKeyId: String,
    val secretAccessKey: String,
    val endpoint: String? = null,
    val pathStyle: Boolean = endpoint != null,
) {
    override fun toString() = "S3Settings(bucket=$bucket, region=$region, endpoint=$endpoint)"
}

/**
 * Keeps objects in an S3 bucket, so any number of server instances share them. The bucket has to exist, and can stay
 * private: files are served through the server. [close] it when the server stops.
 */
class S3ObjectStorage(settings: S3Settings, private val ioDispatcher: CoroutineDispatcher) :
    ObjectStorage,
    AutoCloseable {

    private val bucket = settings.bucket

    private val client: S3Client = S3Client.builder()
        .region(Region.of(settings.region))
        .credentialsProvider(
            StaticCredentialsProvider.create(
                AwsBasicCredentials.create(settings.accessKeyId, settings.secretAccessKey),
            ),
        )
        .httpClientBuilder(UrlConnectionHttpClient.builder())
        .apply { settings.endpoint?.let { endpointOverride(URI.create(it)) } }
        // Plain requests only: not every S3-compatible service knows the newer checksum and chunked-upload headers
        .requestChecksumCalculation(RequestChecksumCalculation.WHEN_REQUIRED)
        .responseChecksumValidation(ResponseChecksumValidation.WHEN_REQUIRED)
        .serviceConfiguration { it.pathStyleAccessEnabled(settings.pathStyle).chunkedEncodingEnabled(false) }
        .build()

    override suspend fun put(key: ObjectKey, bytes: ByteArray, contentType: ContentType) {
        runInterruptible(ioDispatcher) {
            client.putObject(
                { it.bucket(bucket).key(key.value).contentType(contentType.toString()) },
                RequestBody.fromBytes(bytes),
            )
        }
    }

    override suspend fun get(key: ObjectKey): StoredObject? = withContext(ioDispatcher) {
        try {
            val response = runInterruptible { client.getObjectAsBytes { it.bucket(bucket).key(key.value) } }
            StoredObject(response.asByteArray(), parse(response.response().contentType()))
        } catch (_: NoSuchKeyException) {
            null
        }
    }

    override fun close() = client.close()

    private fun parse(contentType: String?): ContentType = try {
        contentType?.let(ContentType::parse)
    } catch (_: BadContentTypeFormatException) {
        null
    } ?: ContentType.Application.OctetStream
}
