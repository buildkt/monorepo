package com.buildkt.pricetrack.data.local

import io.ktor.http.ContentType
import java.io.File
import java.util.UUID
import java.util.concurrent.TimeUnit

/**
 * Product images picked on this device that the server doesn't have yet ([ProductEntity.pendingImage]). A sync uploads
 * them, so picking one works offline too.
 *
 * @param directory only for these images, as [deleteAll] deletes it. It's created when needed.
 */
class PendingImages(private val directory: File) {

    /** Stores an image and returns its name. The name's extension is its media type, JPEG if that's unknown. */
    fun save(bytes: ByteArray, contentType: String?): String {
        val subtype = contentType?.substringAfter('/')?.lowercase()?.takeIf { it.matches(SUBTYPE) } ?: "jpeg"
        val name = "${UUID.randomUUID()}.$subtype"
        directory.mkdirs()
        File(directory, name).writeBytes(bytes)
        return name
    }

    /** The image's bytes, or `null` if it's gone. */
    fun read(name: String): ByteArray? = File(directory, name).takeIf { it.isFile }?.readBytes()

    fun contentType(name: String): ContentType = ContentType("image", name.substringAfter('.'))

    /** Where image loaders find it. */
    fun url(name: String): String = "file://${File(directory, name).toURI().rawPath}"

    /**
     * Deletes the images not in [used]. Recent ones stay for a day: their product may not be saved yet, a screen may
     * still show them, or the user may undo deleting the product.
     */
    fun deleteUnused(used: Set<String>, nowMillis: Long = System.currentTimeMillis()) {
        directory.listFiles().orEmpty()
            .filter { it.name !in used && nowMillis - it.lastModified() > KEEP_MILLIS }
            .forEach { it.delete() }
    }

    fun deleteAll() {
        directory.deleteRecursively()
    }

    private companion object {
        val SUBTYPE = Regex("[a-z0-9.+-]+")
        val KEEP_MILLIS = TimeUnit.DAYS.toMillis(1)
    }
}
