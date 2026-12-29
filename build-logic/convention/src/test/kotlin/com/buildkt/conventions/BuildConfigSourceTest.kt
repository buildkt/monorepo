package com.buildkt.conventions

import kotlin.test.Test
import kotlin.test.assertEquals

class BuildConfigSourceTest {

    @Test
    fun `values can't break out of the string`() {
        val source = buildConfigSource(
            packageName = "com.example",
            stringFields = mapOf("URL" to "https://example.com/", "ODD" to "a\"b\\c\$d\ne"),
        )

        assertEquals(
            """
            package com.example

            internal object BuildConfig {
                const val ODD: String = "a\"b\\c\${'$'}d\ne"
                const val URL: String = "https://example.com/"
            }

            """.trimIndent(),
            source,
        )
    }
}
