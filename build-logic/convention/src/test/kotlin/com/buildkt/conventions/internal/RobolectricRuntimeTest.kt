package com.buildkt.conventions.internal

import java.util.Properties
import kotlin.test.Test
import kotlin.test.assertEquals

class RobolectricRuntimeTest {

    @Test
    fun `coordinates and paths survive being read back as properties`() {
        val jarPaths = mapOf(
            "org.robolectric:android-all-instrumented:13-i7" to "C:/Users/José Núñez/.gradle/a=b#c!/android 13.jar",
            "org.robolectric:android-all-instrumented:15-i7" to "/home/runner/.gradle/android-15.jar",
        )

        // An InputStream, as Robolectric uses: unlike a Reader, it's always read as ISO-8859-1
        val properties = Properties().apply { load(robolectricDepsProperties(jarPaths).byteInputStream()) }

        assertEquals(jarPaths, properties.map { (key, value) -> "$key" to "$value" }.toMap())
    }
}
