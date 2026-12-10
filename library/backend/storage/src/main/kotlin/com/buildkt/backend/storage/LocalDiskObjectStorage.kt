package com.buildkt.backend.storage

import io.ktor.http.ContentType
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption
import kotlin.io.path.createDirectories
import kotlin.io.path.exists
import kotlin.io.path.readBytes
import kotlin.io.path.readText
import kotlin.io.path.writeBytes
import kotlin.io.path.writeText
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext

/**
 * Stores objects as files under [root]: `<root>/<key>`, with the content type in a `<key>.meta` file next to it.
 * Writes go to a temporary file first and are then moved into place, so readers never see half a file.
 *
 * Good for development and for a single server with a persistent volume; it doesn't share files between instances.
 */
class LocalDiskObjectStorage(private val root: Path, private val ioDispatcher: CoroutineDispatcher,) : ObjectStorage {

    override suspend fun put(key: ObjectKey, bytes: ByteArray, contentType: ContentType) = withContext(ioDispatcher) {
        val target = resolve(key)
        target.parent.createDirectories()
        val temporary = Files.createTempFile(target.parent, ".upload", ".tmp")
        temporary.writeBytes(bytes)
        Files.move(temporary, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE)
        metadata(target).writeText(contentType.toString())
    }

    override suspend fun get(key: ObjectKey): StoredObject? = withContext(ioDispatcher) {
        val file = resolve(key)
        if (!file.exists()) return@withContext null
        val contentType = metadata(file).takeIf { it.exists() }?.readText()?.let(ContentType::parse)
            ?: ContentType.Application.OctetStream
        StoredObject(file.readBytes(), contentType)
    }

    private fun resolve(key: ObjectKey): Path {
        val base = root.toAbsolutePath().normalize()
        val file = base.resolve(key.value).normalize()
        check(file.startsWith(base)) { "Key escapes the storage root" }
        return file
    }

    private fun metadata(file: Path): Path = file.resolveSibling(file.fileName.toString() + META_SUFFIX)

    private companion object {
        const val META_SUFFIX = ".meta"
    }
}
