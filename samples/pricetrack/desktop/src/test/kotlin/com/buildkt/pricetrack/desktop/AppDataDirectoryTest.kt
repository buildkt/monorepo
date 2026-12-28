package com.buildkt.pricetrack.desktop

import java.nio.file.Path
import kotlin.test.Test
import kotlin.test.assertEquals

class AppDataDirectoryTest {

    @Test
    fun `Windows uses APPDATA`() {
        val directory = appDataDirectory("Windows 11", "/home/ana", mapOf("APPDATA" to "/roaming")::get)

        assertEquals(Path.of("/roaming/PriceTrack"), directory)
    }

    @Test
    fun `macOS uses Application Support`() {
        val directory = appDataDirectory("Mac OS X", "/Users/ana", emptyMap<String, String>()::get)

        assertEquals(Path.of("/Users/ana/Library/Application Support/PriceTrack"), directory)
    }

    @Test
    fun `Linux uses XDG_DATA_HOME, or its default when it is unset or blank`() {
        val fallback = Path.of("/home/ana/.local/share/PriceTrack")

        assertEquals(
            Path.of("/data/PriceTrack"),
            appDataDirectory("Linux", "/home/ana", mapOf("XDG_DATA_HOME" to "/data")::get),
        )
        assertEquals(fallback, appDataDirectory("Linux", "/home/ana", emptyMap<String, String>()::get))
        assertEquals(fallback, appDataDirectory("Linux", "/home/ana", mapOf("XDG_DATA_HOME" to "")::get))
    }
}
