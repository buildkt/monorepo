package com.buildkt.backend.storage

import io.ktor.http.ContentType

/** A stored file: its bytes and media type. */
class StoredObject(val bytes: ByteArray, val contentType: ContentType)

/**
 * Where uploaded files (images, attachments) live, addressed by a key such as `products/42.jpg`.
 *
 * Implementations: [LocalDiskObjectStorage] for development and single-server deployments. An S3-compatible adapter
 * (AWS S3, Cloudflare R2, MinIO, …) follows once a host is chosen; routes only depend on this interface.
 */
interface ObjectStorage {

    suspend fun put(key: ObjectKey, bytes: ByteArray, contentType: ContentType)

    /** The object, or `null` if there's none under [key]. */
    suspend fun get(key: ObjectKey): StoredObject?
}

/**
 * A validated storage key: one or more path segments of letters, digits, `-`, `_` and `.`, separated by `/`.
 * No empty, `.` or `..` segments, so a key can never point outside its storage.
 */
@JvmInline
value class ObjectKey private constructor(val value: String) {

    override fun toString() = value

    companion object {
        private const val MAX_LENGTH = 512
        private val SEGMENT = Regex("[A-Za-z0-9_\\-][A-Za-z0-9_.\\-]*")

        /** The key for [value], or `null` if it isn't a valid key. */
        fun parse(value: String): ObjectKey? {
            if (value.length > MAX_LENGTH) return null
            val segments = value.split('/')
            val valid = segments.all { it.matches(SEGMENT) && it != "." && it != ".." }
            return if (valid) ObjectKey(value) else null
        }
    }
}
