package com.buildkt.backend.storage

import io.ktor.http.ContentType
import java.nio.file.Files
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.runTest

class LocalDiskObjectStorageTest {

    private val storage = LocalDiskObjectStorage(Files.createTempDirectory("storage-test"), Dispatchers.Unconfined)

    @Test
    fun `stores, replaces and reads objects with their content type`() = runTest {
        val key = ObjectKey.parse("products/42.jpg")!!

        storage.put(key, byteArrayOf(1, 2), ContentType.Image.JPEG)
        storage.put(key, byteArrayOf(3), ContentType.Image.PNG)

        val stored = assertNotNull(storage.get(key))
        assertContentEquals(byteArrayOf(3), stored.bytes)
        assertEquals(ContentType.Image.PNG, stored.contentType)
    }

    @Test
    fun `a missing object is null`() = runTest {
        assertNull(storage.get(ObjectKey.parse("products/none.jpg")!!))
    }

    @Test
    fun `keys can't leave the storage`() {
        listOf("", "/abs", "a//b", "../x", "a/../../x", "a/./b", ".hidden", "a\\b", "a b").forEach { value ->
            assertNull(ObjectKey.parse(value), value)
        }
        assertNotNull(ObjectKey.parse("products/3f2a-9_b.v2.webp"))
    }
}
